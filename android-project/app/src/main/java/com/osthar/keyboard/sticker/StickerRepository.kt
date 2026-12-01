package com.osthar.keyboard.sticker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import com.osthar.keyboard.data.db.OstharDatabase
import com.osthar.keyboard.data.db.StickerEntity
import com.osthar.keyboard.perf.KeyboardCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class BuiltInSticker(
    val id: String,
    val packId: String,
    val title: String,
    val sinhalaCaption: String,
    val emoji: String,
    val accentHex: String
)

object StickerRepository {

    val builtInPacks = listOf(
        "osthar_sl" to "Sri Lanka Vibes",
        "osthar_fun" to "Daily Chat",
        "osthar_love" to "Love & Care"
    )

    val builtInStickers = listOf(
        BuiltInSticker("s1", "osthar_sl", "Ayubowan", "ආයුබෝවන්!", "🙏", "#16A34A"),
        BuiltInSticker("s2", "osthar_sl", "Kohomada", "කොහොමද?", "😊", "#0284C7"),
        BuiltInSticker("s3", "osthar_sl", "Patta", "පට්ටයි!", "🔥", "#EA580C"),
        BuiltInSticker("s4", "osthar_sl", "Hari Hari", "හරි හරි", "👍", "#0D9488"),
        BuiltInSticker("s5", "osthar_sl", "Suba Udasanak", "සුබ උදෑසනක්", "☀️", "#D97706"),
        BuiltInSticker("s6", "osthar_sl", "Budu Saranai", "බුදු සරණයි", "🪷", "#7C3AED"),
        BuiltInSticker("s7", "osthar_fun", "Ado", "අඩෝ...", "😂", "#E11D48"),
        BuiltInSticker("s8", "osthar_fun", "Ennako", "එන්නකෝ", "👋", "#2563EB"),
        BuiltInSticker("s9", "osthar_love", "Adarei", "ආදරෙයි ❤️", "🥰", "#DB2777"),
        BuiltInSticker("s10", "osthar_love", "Raththaran", "රත්තරන්", "💛", "#CA8A04"),
        BuiltInSticker("s11", "osthar_fun", "Bohoma Sthuthi", "බොහොම ස්තුතියි", "🌟", "#059669"),
        BuiltInSticker("s12", "osthar_sl", "Suba Rathriyak", "සුබ රාත්‍රියක්", "🌙", "#4F46E5")
    )

    /**
     * Renders a crisp 512x512 WebP sticker bitmap for built-in packs and caches it in LruCache.
     */
    fun getOrRenderStickerBitmap(context: Context, sticker: BuiltInSticker): Bitmap {
        KeyboardCache.getBitmap("sticker_${sticker.id}")?.let { return it }

        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(sticker.accentHex)
        }
        val cardRect = RectF(24f, 48f, 488f, 464f)
        canvas.drawRoundRect(cardRect, 72f, 72f, bgPaint)

        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 156f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(sticker.emoji, 256f, 250f, emojiPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(sticker.sinhalaCaption, 256f, 380f, textPaint)

        KeyboardCache.putBitmap("sticker_${sticker.id}", bmp)
        return bmp
    }

    /**
     * Converts any gallery image Uri into a WhatsApp-compliant 512x512 WebP sticker file
     * and saves it to Room DB.
     */
    suspend fun createStickerFromGallery(context: Context, sourceUri: Uri, title: String): StickerEntity? =
        withContext(Dispatchers.IO) {
            val input = context.contentResolver.openInputStream(sourceUri) ?: return@withContext null
            val decoded = BitmapFactory.decodeStream(input)
            input.close()
            if (decoded == null) return@withContext null

            val scaled = Bitmap.createScaledBitmap(decoded, 512, 512, true)
            if (scaled != decoded) decoded.recycle()

            val packDir = File(context.filesDir, "stickers/osthar_pack_1").apply { mkdirs() }
            val file = File(packDir, "custom_${System.currentTimeMillis()}.webp")

            FileOutputStream(file).use { out ->
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                scaled.compress(format, 90, out)
            }
            scaled.recycle()

            val entity = StickerEntity(
                packId = "osthar_pack_1",
                title = title.ifBlank { "My Sticker" },
                imagePath = file.absolutePath,
                isCustom = true,
                createdAt = System.currentTimeMillis()
            )
            val id = OstharDatabase.getInstance(context).stickerDao().insert(entity)
            entity.copy(id = id)
        }

    suspend fun exportBuiltInPackForWhatsApp(context: Context) = withContext(Dispatchers.IO) {
        val packDir = File(context.filesDir, "stickers/osthar_pack_1").apply { mkdirs() }
        val trayFile = File(packDir, "tray_icon.png")
        if (!trayFile.exists()) {
            val trayBmp = Bitmap.createScaledBitmap(
                getOrRenderStickerBitmap(context, builtInStickers.first()),
                96,
                96,
                true
            )
            FileOutputStream(trayFile).use { out ->
                trayBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        builtInStickers.take(6).forEach { sticker ->
            val target = File(packDir, "${sticker.id}.webp")
            if (!target.exists()) {
                val bmp = getOrRenderStickerBitmap(context, sticker)
                FileOutputStream(target).use { out ->
                    val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Bitmap.CompressFormat.WEBP_LOSSY
                    } else {
                        @Suppress("DEPRECATION")
                        Bitmap.CompressFormat.WEBP
                    }
                    bmp.compress(format, 90, out)
                }
            }
        }
    }
}
