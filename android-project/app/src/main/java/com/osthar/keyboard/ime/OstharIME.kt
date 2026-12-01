package com.osthar.keyboard.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.osthar.keyboard.R
import com.osthar.keyboard.data.db.ClipboardItemEntity
import com.osthar.keyboard.data.db.OstharDatabase
import com.osthar.keyboard.data.db.RecentEmojiEntity
import com.osthar.keyboard.databinding.ImeContainerBinding
import com.osthar.keyboard.databinding.ItemClipboardBinding
import com.osthar.keyboard.databinding.ItemStickerBinding
import com.osthar.keyboard.databinding.PopupEmojiPreviewBinding
import com.osthar.keyboard.emoji.EmojiAdapter
import com.osthar.keyboard.emoji.EmojiCatalog
import com.osthar.keyboard.emoji.EmojiCategory
import com.osthar.keyboard.emoji.EmojiEntry
import com.osthar.keyboard.emoji.EmojiPagingSource
import com.osthar.keyboard.engine.GlideTypingEngine
import com.osthar.keyboard.engine.SinglishTransliterator
import com.osthar.keyboard.engine.WijesekaraLayout
import com.osthar.keyboard.perf.KeyObjectPool
import com.osthar.keyboard.perf.KeyboardCache.KeySpec
import com.osthar.keyboard.prefs.OstharPrefs
import com.osthar.keyboard.prefs.OstharPrefs.TypingMode
import com.osthar.keyboard.sticker.BuiltInSticker
import com.osthar.keyboard.sticker.StickerRepository
import com.osthar.keyboard.theme.KeyboardThemes
import com.osthar.keyboard.ui.SettingsActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class OstharIME : InputMethodService(), OstharKeyboardView.KeyboardListener {

    private lateinit var binding: ImeContainerBinding
    private lateinit var db: OstharDatabase
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var isSymbolsMode = false
    private var isShifted = false
    private val composingBuffer = StringBuilder()

    private var suggestionJob: Job? = null
    private var emojiPagerJob: Job? = null
    private var activeEmojiCategory = EmojiCategory.SMILEYS_PEOPLE
    private var emojiSearchQuery = ""

    private lateinit var emojiAdapter: EmojiAdapter
    private val sharedEmojiPool = RecyclerView.RecycledViewPool().apply {
        setMaxRecycledViews(0, 60)
    }

    private var emojiPreviewPopup: PopupWindow? = null
    private var vibrator: Vibrator? = null
    private var audioManager: AudioManager? = null
    private lateinit var clipboardManager: ClipboardManager

    private val prefListener: () -> Unit = {
        if (::binding.isInitialized) {
            refreshThemeAndLayout(animate = true)
        }
    }

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (!OstharPrefs.clipboardEnabled) return@OnPrimaryClipChangedListener
        val text = clipboardManager.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (!text.isNullOrEmpty()) {
            serviceScope.launch(Dispatchers.IO) {
                val dao = db.clipboardDao()
                if (!dao.exists(text)) {
                    dao.insert(ClipboardItemEntity(text = text, createdAt = System.currentTimeMillis()))
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        db = OstharDatabase.getInstance(this)
        OstharPrefs.registerListener(prefListener)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardManager.addPrimaryClipChangedListener(clipListener)
    }

    override fun onCreateInputView(): View {
        binding = ImeContainerBinding.inflate(LayoutInflater.from(this))
        binding.keyboardView.listener = this
        binding.keyboardView.setFixedKeyboardHeightDp(236)

        setupToolbar()
        setupSuggestionBar()
        setupEmojiPanel()
        setupStickerPanel()
        setupClipboardPanel()
        refreshThemeAndLayout(animate = false)
        loadKeyboardRows()

        return binding.root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composingBuffer.clear()
        refreshThemeAndLayout(animate = false)
        loadKeyboardRows()
        showKeyboardPane()

        if (!OstharPrefs.reduceAnimation) {
            binding.root.translationY = 120f
            binding.root.alpha = 0.85f
            binding.root.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(180L)
                .setInterpolator(DecelerateInterpolator(1.6f))
                .start()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        commitComposingBuffer()
        if (!OstharPrefs.reduceAnimation && ::binding.isInitialized) {
            binding.root.animate()
                .translationY(80f)
                .setDuration(150L)
                .start()
        }
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        OstharPrefs.unregisterListener(prefListener)
        clipboardManager.removePrimaryClipChangedListener(clipListener)
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun setupToolbar() {
        binding.btnToolbarEmoji.isVisible = OstharPrefs.showEmojiButton
        binding.btnToolbarEmoji.setOnClickListener {
            if (binding.panelEmoji.isVisible) showKeyboardPane() else showEmojiPane()
        }
        binding.btnToolbarSticker.setOnClickListener {
            if (binding.panelStickers.isVisible) showKeyboardPane() else showStickerPane()
        }
        binding.btnToolbarClipboard.setOnClickListener {
            if (binding.panelClipboard.isVisible) showKeyboardPane() else showClipboardPane()
        }
        binding.btnToolbarMic.setOnClickListener {
            launchVoiceInput()
        }
        binding.btnToolbarSettings.setOnClickListener {
            startActivity(
                Intent(this, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        binding.btnToolbarKeyboard.setOnClickListener {
            cycleTypingModeWithAnimation()
        }
    }

    private fun setupSuggestionBar() {
        val chips = listOf(binding.tvSug1, binding.tvSug2, binding.tvSug3)
        chips.forEach { tv ->
            tv.setOnClickListener {
                val word = tv.text.toString()
                if (word.isNotEmpty()) {
                    currentInputConnection?.commitText("$word ", 1)
                    composingBuffer.clear()
                    updateSuggestions()
                }
            }
        }
        updateSuggestions()
    }

    private fun setupEmojiPanel() {
        emojiAdapter = EmojiAdapter(
            onEmojiClick = { entry ->
                currentInputConnection?.commitText(entry.emoji, 1)
                serviceScope.launch(Dispatchers.IO) {
                    val dao = db.recentEmojiDao()
                    val prevCount = dao.getUseCount(entry.emoji) ?: 0
                    dao.upsert(RecentEmojiEntity(entry.emoji, System.currentTimeMillis(), prevCount + 1))
                }
            },
            onEmojiLongPress = { anchor, entry ->
                showEmojiBigOrSkinTonePopup(anchor, entry)
            }
        )

        binding.rvEmojis.apply {
            layoutManager = GridLayoutManager(this@OstharIME, 7)
            adapter = emojiAdapter
            setRecycledViewPool(sharedEmojiPool)
            setHasFixedSize(true)
            setItemViewCacheSize(49)
        }

        // Category tabs on top
        val categories = EmojiCategory.entries
        binding.emojiCategoryTabs.removeAllViews()
        categories.forEach { cat ->
            val tab = TextView(this).apply {
                text = cat.icon
                textSize = 18f
                gravity = Gravity.CENTER
                val size = (40 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(size, ViewGroup.LayoutParams.MATCH_PARENT)
                setOnClickListener {
                    activeEmojiCategory = cat
                    emojiAdapter.animateOpenStagger = false
                    loadEmojiPage()
                }
            }
            binding.emojiCategoryTabs.addView(tab)
        }

        binding.etEmojiSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                emojiSearchQuery = s?.toString() ?: ""
                loadEmojiPage()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnEmojiBackToKeys.setOnClickListener { showKeyboardPane() }
        binding.btnEmojiBackspace.setOnClickListener { handleBackspace() }
    }

    private fun loadEmojiPage() {
        emojiPagerJob?.cancel()
        emojiPagerJob = serviceScope.launch {
            Pager(
                config = PagingConfig(
                    pageSize = 49,
                    prefetchDistance = 50,
                    initialLoadSize = 98,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    EmojiPagingSource(activeEmojiCategory, emojiSearchQuery, db.recentEmojiDao())
                }
            ).flow.collectLatest { pagingData: PagingData<EmojiEntry> ->
                emojiAdapter.submitData(pagingData)
            }
        }
    }

    private fun showEmojiBigOrSkinTonePopup(anchor: View, entry: EmojiEntry) {
        emojiPreviewPopup?.dismiss()
        val variants = EmojiCatalog.getSkinToneVariants(entry.emoji)
        if (variants.isNotEmpty()) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundResource(R.drawable.bg_popup_variants)
                val p = (6 * resources.displayMetrics.density).toInt()
                setPadding(p, p, p, p)
            }
            variants.forEach { variant ->
                val tv = TextView(this).apply {
                    text = variant
                    textSize = 24f
                    gravity = Gravity.CENTER
                    val size = (42 * resources.displayMetrics.density).toInt()
                    layoutParams = LinearLayout.LayoutParams(size, size)
                    setOnClickListener {
                        currentInputConnection?.commitText(variant, 1)
                        emojiPreviewPopup?.dismiss()
                    }
                }
                row.addView(tv)
            }
            emojiPreviewPopup = PopupWindow(row, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)
        } else {
            val previewBinding = PopupEmojiPreviewBinding.inflate(LayoutInflater.from(this))
            previewBinding.tvBigEmoji.text = entry.emoji
            emojiPreviewPopup = PopupWindow(previewBinding.root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)
        }
        emojiPreviewPopup?.showAsDropDown(anchor, 0, -anchor.height * 2)
    }

    private fun setupStickerPanel() {
        val stickers = StickerRepository.builtInStickers
        binding.rvStickers.layoutManager = GridLayoutManager(this, 4)
        binding.rvStickers.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            inner class Holder(val b: ItemStickerBinding) : RecyclerView.ViewHolder(b.root)

            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                return Holder(ItemStickerBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            override fun getItemCount(): Int = stickers.size

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item: BuiltInSticker = stickers[position]
                val b = (holder as Holder).b
                b.ivSticker.setImageBitmap(StickerRepository.getOrRenderStickerBitmap(this@OstharIME, item))
                b.tvStickerTitle.text = item.title
                b.root.setOnClickListener {
                    sendStickerToApp(item)
                }
            }
        }
    }

    private fun sendStickerToApp(sticker: BuiltInSticker) {
        if (!OstharPrefs.reduceAnimation) {
            binding.lottieStickerSend.isVisible = true
            binding.lottieStickerSend.playAnimation()
            binding.lottieStickerSend.postDelayed({ binding.lottieStickerSend.isVisible = false }, 700L)
        }
        // Fallback commit caption + share WebP if editor supports content commit
        serviceScope.launch(Dispatchers.IO) {
            StickerRepository.exportBuiltInPackForWhatsApp(this@OstharIME)
            val file = File(filesDir, "stickers/osthar_pack_1/${sticker.id}.webp")
            if (file.exists()) {
                val uri = FileProvider.getUriForFile(
                    this@OstharIME,
                    "$packageName.fileprovider",
                    file
                )
                serviceScope.launch {
                    val info = currentInputEditorInfo
                    if (info != null && currentInputConnection != null) {
                        val contentInfo = androidx.core.view.inputmethod.InputContentInfoCompat(
                            uri,
                            android.content.ClipDescription(sticker.title, arrayOf("image/webp")),
                            null
                        )
                        val flags = androidx.core.view.inputmethod.InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
                        val accepted = androidx.core.view.inputmethod.InputConnectionCompat.commitContent(
                            currentInputConnection,
                            info,
                            contentInfo,
                            flags,
                            null
                        )
                        if (!accepted) {
                            currentInputConnection?.commitText("${sticker.sinhalaCaption} ${sticker.emoji} ", 1)
                        }
                    }
                }
            }
        }
    }

    private fun setupClipboardPanel() {
        binding.rvClipboard.layoutManager = LinearLayoutManager(this)
        serviceScope.launch {
            db.clipboardDao().observeAll().collectLatest { items ->
                binding.rvClipboard.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    inner class Holder(val b: ItemClipboardBinding) : RecyclerView.ViewHolder(b.root)

                    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                        return Holder(ItemClipboardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
                    }

                    override fun getItemCount(): Int = items.size

                    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                        val clip = items[position]
                        val b = (holder as Holder).b
                        b.tvClipText.text = clip.text
                        b.root.setOnClickListener {
                            currentInputConnection?.commitText(clip.text, 1)
                        }
                        b.btnDeleteClip.setOnClickListener {
                            serviceScope.launch(Dispatchers.IO) { db.clipboardDao().deleteById(clip.id) }
                        }
                    }
                }
            }
        }
    }

    private fun showKeyboardPane() {
        binding.keyboardView.isVisible = true
        binding.panelEmoji.isVisible = false
        binding.panelStickers.isVisible = false
        binding.panelClipboard.isVisible = false
    }

    private fun showEmojiPane() {
        binding.keyboardView.isVisible = false
        binding.panelStickers.isVisible = false
        binding.panelClipboard.isVisible = false
        binding.panelEmoji.isVisible = true

        emojiAdapter.animateOpenStagger = true
        loadEmojiPage()

        if (!OstharPrefs.reduceAnimation) {
            binding.lottieEmojiOpen.playAnimation()
            binding.panelEmoji.alpha = 0f
            binding.panelEmoji.translationY = 48f
            binding.panelEmoji.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200L)
                .start()
        }
    }

    private fun showStickerPane() {
        binding.keyboardView.isVisible = false
        binding.panelEmoji.isVisible = false
        binding.panelClipboard.isVisible = false
        binding.panelStickers.isVisible = true
    }

    private fun showClipboardPane() {
        binding.keyboardView.isVisible = false
        binding.panelEmoji.isVisible = false
        binding.panelStickers.isVisible = false
        binding.panelClipboard.isVisible = true
    }

    private fun cycleTypingModeWithAnimation() {
        commitComposingBuffer()
        val next = when (OstharPrefs.typingMode) {
            TypingMode.SINGLISH -> TypingMode.WIJESEKARA
            TypingMode.WIJESEKARA -> TypingMode.ENGLISH
            TypingMode.ENGLISH -> TypingMode.SINGLISH
        }
        OstharPrefs.setTypingMode(next)
        if (!OstharPrefs.reduceAnimation) {
            binding.keyboardView.alpha = 0.2f
            binding.keyboardView.translationX = 30f
            loadKeyboardRows()
            binding.keyboardView.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(150L)
                .start()
        } else {
            loadKeyboardRows()
        }
    }

    private fun refreshThemeAndLayout(animate: Boolean) {
        val palette = KeyboardThemes.resolve(OstharPrefs.activeLayoutId, OstharPrefs.activeThemeId)
        binding.keyboardView.applyTheme(palette, animate)
        binding.toolbarRow.setBackgroundColor(palette.toolbarBgColor)
        binding.suggestionBar.setBackgroundColor(palette.suggestionBgColor)
        binding.suggestionBar.isVisible = OstharPrefs.suggestionsEnabled
        binding.btnToolbarEmoji.isVisible = OstharPrefs.showEmojiButton
    }

    private fun loadKeyboardRows() {
        val rows = when {
            isSymbolsMode -> buildNumberSymbolRows()
            OstharPrefs.typingMode == TypingMode.WIJESEKARA -> {
                WijesekaraLayout.getRows(isShifted, OstharPrefs.showNumberRow)
            }
            else -> buildQwertyRows(OstharPrefs.typingMode == TypingMode.SINGLISH)
        }
        binding.keyboardView.setKeyRows(rows)
    }

    private fun buildQwertyRows(isSinglish: Boolean): List<List<KeySpec>> {
        val rows = ArrayList<List<KeySpec>>(5)
        if (OstharPrefs.showNumberRow) {
            rows.add(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
                    KeySpec(it[0].code, it)
                }
            )
        }
        val r1 = listOf(
            KeySpec('q'.code, if (isShifted) "Q" else "q", if (isSinglish) "අ" else "", arrayOf("1", "අ", "ආ")),
            KeySpec('w'.code, if (isShifted) "W" else "w", if (isSinglish) "ව" else "", arrayOf("2", "ව", "ව්")),
            KeySpec('e'.code, if (isShifted) "E" else "e", if (isSinglish) "එ" else "", arrayOf("3", "එ", "ඒ", "ඓ")),
            KeySpec('r'.code, if (isShifted) "R" else "r", if (isSinglish) "ර" else "", arrayOf("4", "ර", "ඍ", "්‍ර")),
            KeySpec('t'.code, if (isShifted) "T" else "t", if (isSinglish) "ත" else "", arrayOf("5", "ත", "ට", "ථ")),
            KeySpec('y'.code, if (isShifted) "Y" else "y", if (isSinglish) "ය" else "", arrayOf("6", "ය", "්‍ය")),
            KeySpec('u'.code, if (isShifted) "U" else "u", if (isSinglish) "උ" else "", arrayOf("7", "උ", "ඌ")),
            KeySpec('i'.code, if (isShifted) "I" else "i", if (isSinglish) "ඉ" else "", arrayOf("8", "ඉ", "ඊ")),
            KeySpec('o'.code, if (isShifted) "O" else "o", if (isSinglish) "ඔ" else "", arrayOf("9", "ඔ", "ඕ", "ඖ")),
            KeySpec('p'.code, if (isShifted) "P" else "p", if (isSinglish) "ප" else "", arrayOf("0", "ප", "ඵ"))
        )
        val r2 = listOf(
            KeySpec('a'.code, if (isShifted) "A" else "a", if (isSinglish) "අ" else "", arrayOf("අ", "ආ", "ඇ", "ඈ")),
            KeySpec('s'.code, if (isShifted) "S" else "s", if (isSinglish) "ස" else "", arrayOf("ස", "ශ", "ෂ")),
            KeySpec('d'.code, if (isShifted) "D" else "d", if (isSinglish) "ද" else "", arrayOf("ද", "ඩ", "ධ", "ඳ")),
            KeySpec('f'.code, if (isShifted) "F" else "f", if (isSinglish) "ෆ" else "", arrayOf("ෆ")),
            KeySpec('g'.code, if (isShifted) "G" else "g", if (isSinglish) "ග" else "", arrayOf("ග", "ඝ", "ඟ")),
            KeySpec('h'.code, if (isShifted) "H" else "h", if (isSinglish) "හ" else "", arrayOf("හ", "ං", "ඃ")),
            KeySpec('j'.code, if (isShifted) "J" else "j", if (isSinglish) "ජ" else "", arrayOf("ජ", "ඣ", "ඦ")),
            KeySpec('k'.code, if (isShifted) "K" else "k", if (isSinglish) "ක" else "", arrayOf("ක", "ඛ")),
            KeySpec('l'.code, if (isShifted) "L" else "l", if (isSinglish) "ල" else "", arrayOf("ල", "ළ"))
        )
        val r3 = listOf(
            KeySpec(WijesekaraLayout.CODE_SHIFT, "⇧", weight = 1.4f, isSpecial = true, isShift = true),
            KeySpec('z'.code, if (isShifted) "Z" else "z", "", arrayOf("ස", "ඳ")),
            KeySpec('x'.code, if (isShifted) "X" else "x", "", arrayOf("ක්ෂ")),
            KeySpec('c'.code, if (isShifted) "C" else "c", if (isSinglish) "ච" else "", arrayOf("ච", "ඡ")),
            KeySpec('v'.code, if (isShifted) "V" else "v", if (isSinglish) "ව" else "", arrayOf("ව")),
            KeySpec('b'.code, if (isShifted) "B" else "b", if (isSinglish) "බ" else "", arrayOf("බ", "භ", "ඹ")),
            KeySpec('n'.code, if (isShifted) "N" else "n", if (isSinglish) "න" else "", arrayOf("න", "ණ", "ඤ")),
            KeySpec('m'.code, if (isShifted) "M" else "m", if (isSinglish) "ම" else "", arrayOf("ම", "ඹ")),
            KeySpec(WijesekaraLayout.CODE_BACKSPACE, "⌫", weight = 1.4f, isSpecial = true, isBackspace = true)
        )
        val r4 = listOf(
            KeySpec(WijesekaraLayout.CODE_SYMBOLS, "123", weight = 1.4f, isSpecial = true),
            KeySpec(WijesekaraLayout.CODE_LANG_SWITCH, if (isSinglish) "සිං" else "EN", weight = 1.2f, isSpecial = true),
            KeySpec(WijesekaraLayout.CODE_SPACE, "Osthar Keyboard", weight = 4.6f, isSpace = true),
            KeySpec('.'.code, ".", ",", arrayOf(",", "?", "!", "@", "#"), weight = 1.0f),
            KeySpec(WijesekaraLayout.CODE_ENTER, "➔", weight = 1.8f, isSpecial = true, isEnter = true)
        )
        rows.add(r1)
        rows.add(r2)
        rows.add(r3)
        rows.add(r4)
        return rows
    }

    private fun buildNumberSymbolRows(): List<List<KeySpec>> {
        return listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it[0].code, it) },
            listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it[0].code, it) },
            listOf(
                KeySpec(WijesekaraLayout.CODE_SYMBOLS, "ABC", weight = 1.4f, isSpecial = true),
                KeySpec('*'.code, "*"),
                KeySpec('"'.code, "\""),
                KeySpec('\''.code, "'"),
                KeySpec(':'.code, ":"),
                KeySpec(';'.code, ";"),
                KeySpec('!'.code, "!"),
                KeySpec('?'.code, "?"),
                KeySpec(WijesekaraLayout.CODE_BACKSPACE, "⌫", weight = 1.4f, isSpecial = true, isBackspace = true)
            ),
            listOf(
                KeySpec(WijesekaraLayout.CODE_SYMBOLS, "ABC", weight = 1.5f, isSpecial = true),
                KeySpec(','.code, ","),
                KeySpec(WijesekaraLayout.CODE_SPACE, "Osthar Keyboard", weight = 4.7f, isSpace = true),
                KeySpec('.'.code, "."),
                KeySpec(WijesekaraLayout.CODE_ENTER, "➔", weight = 1.8f, isSpecial = true, isEnter = true)
            )
        )
    }

    override fun onKeyFeedback() {
        if (OstharPrefs.vibrationEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(10L)
            }
        }
        if (OstharPrefs.soundEnabled) {
            audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f)
        }
    }

    override fun onKeyTap(node: KeyObjectPool.KeyRenderNode) {
        val ic = currentInputConnection ?: return

        when (node.code) {
            WijesekaraLayout.CODE_SHIFT -> {
                isShifted = !isShifted
                loadKeyboardRows()
            }
            WijesekaraLayout.CODE_SYMBOLS -> {
                isSymbolsMode = !isSymbolsMode
                loadKeyboardRows()
            }
            WijesekaraLayout.CODE_LANG_SWITCH -> {
                cycleTypingModeWithAnimation()
            }
            WijesekaraLayout.CODE_BACKSPACE -> handleBackspace()
            WijesekaraLayout.CODE_SPACE -> {
                commitComposingBuffer()
                ic.commitText(" ", 1)
                updateSuggestions()
            }
            WijesekaraLayout.CODE_ENTER -> {
                commitComposingBuffer()
                ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER))
                updateSuggestions()
            }
            else -> {
                val ch = node.code.toChar()
                if (OstharPrefs.typingMode == TypingMode.SINGLISH && !isSymbolsMode && ch.isLetter()) {
                    composingBuffer.append(if (isShifted) ch.uppercaseChar() else ch.lowercaseChar())
                    val converted = SinglishTransliterator.transliterateWord(composingBuffer.toString())
                    ic.setComposingText(converted, 1)
                    updateSuggestions()
                } else {
                    commitComposingBuffer()
                    val text = if (isShifted && ch.isLetter()) ch.uppercaseChar().toString() else node.label
                    ic.commitText(text, 1)
                    if (isShifted && OstharPrefs.autoCapitalize) {
                        isShifted = false
                        loadKeyboardRows()
                    }
                }
            }
        }
    }

    override fun onVariantSelected(text: String) {
        commitComposingBuffer()
        currentInputConnection?.commitText(text, 1)
    }

    override fun onGlideCompleted(samples: List<KeyObjectPool.TouchSample>) {
        val isSinhala = OstharPrefs.typingMode == TypingMode.SINGLISH
        serviceScope.launch {
            val candidates = GlideTypingEngine.decodeSwipe(samples, emptyList(), isSinhala)
            val best = candidates.firstOrNull()
            if (!best.isNullOrEmpty()) {
                commitComposingBuffer()
                currentInputConnection?.commitText("$best ", 1)
                showSuggestionList(candidates)
            }
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            composingBuffer.deleteCharAt(composingBuffer.length - 1)
            if (composingBuffer.isEmpty()) {
                ic.setComposingText("", 1)
            } else {
                ic.setComposingText(SinglishTransliterator.transliterateWord(composingBuffer.toString()), 1)
            }
            updateSuggestions()
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun commitComposingBuffer() {
        if (composingBuffer.isNotEmpty()) {
            currentInputConnection?.finishComposingText()
            composingBuffer.clear()
        }
    }

    private fun updateSuggestions() {
        if (!OstharPrefs.suggestionsEnabled) return
        suggestionJob?.cancel()
        val token = composingBuffer.toString()
        suggestionJob = serviceScope.launch {
            val list = SinglishTransliterator.getSuggestionsAsync(token)
            showSuggestionList(list)
        }
    }

    private fun showSuggestionList(list: List<String>) {
        val views = listOf(binding.tvSug1, binding.tvSug2, binding.tvSug3)
        views.forEachIndexed { idx, tv ->
            val word = list.getOrNull(idx).orEmpty()
            tv.text = word
            if (!OstharPrefs.reduceAnimation && word.isNotEmpty()) {
                tv.translationX = 18f
                tv.alpha = 0.5f
                tv.animate().translationX(0f).alpha(1f).setDuration(120L).start()
            }
        }
    }

    private fun launchVoiceInput() {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (OstharPrefs.typingMode == TypingMode.ENGLISH) "en-US" else "si-LK")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }
    }
}
