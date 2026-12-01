package com.osthar.keyboard.ui

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.osthar.keyboard.data.db.FavouriteItemEntity
import com.osthar.keyboard.data.db.OstharDatabase
import com.osthar.keyboard.data.db.StickerEntity
import com.osthar.keyboard.databinding.FragmentStickersBinding
import com.osthar.keyboard.databinding.ItemStickerBinding
import com.osthar.keyboard.sticker.StickerRepository
import com.osthar.keyboard.sticker.WhatsAppStickerContentProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Sticker Packs, My Stickers, Create from Gallery, Favourites, and Import to WhatsApp.
 */
class StickersFragment : Fragment() {

    private var _binding: FragmentStickersBinding? = null
    private val binding get() = _binding!!

    private val galleryPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                val created = StickerRepository.createStickerFromGallery(
                    requireContext(),
                    uri,
                    "Custom Sticker"
                )
                if (created != null) {
                    Toast.makeText(requireContext(), "Sticker created & saved!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStickersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = OstharDatabase.getInstance(requireContext())

        // Built-in pack grid
        val builtIn = StickerRepository.builtInStickers
        binding.rvBuiltInStickers.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.rvBuiltInStickers.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            inner class Holder(val b: ItemStickerBinding) : RecyclerView.ViewHolder(b.root)
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                Holder(ItemStickerBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            override fun getItemCount() = builtIn.size
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = builtIn[position]
                val b = (holder as Holder).b
                b.ivSticker.setImageBitmap(StickerRepository.getOrRenderStickerBitmap(requireContext(), item))
                b.tvStickerTitle.text = item.title
                b.root.setOnClickListener {
                    viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                        db.favouriteDao().insert(
                            FavouriteItemEntity(
                                content = item.sinhalaCaption,
                                type = "STICKER",
                                label = item.title,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                    }
                    Toast.makeText(requireContext(), "Added ${item.title} to Favourites", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Custom "My Stickers" from Room DB
        binding.rvCustomStickers.layoutManager = GridLayoutManager(requireContext(), 3)
        viewLifecycleOwner.lifecycleScope.launch {
            db.stickerDao().observeAll().collectLatest { list: List<StickerEntity> ->
                binding.rvCustomStickers.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    inner class Holder(val b: ItemStickerBinding) : RecyclerView.ViewHolder(b.root)
                    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                        Holder(ItemStickerBinding.inflate(LayoutInflater.from(parent.context), parent, false))
                    override fun getItemCount() = list.size
                    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                        val s = list[position]
                        val b = (holder as Holder).b
                        b.ivSticker.setImageBitmap(BitmapFactory.decodeFile(s.imagePath))
                        b.tvStickerTitle.text = s.title
                    }
                }
            }
        }

        binding.btnCreateFromGallery.setOnClickListener {
            galleryPicker.launch("image/*")
        }

        binding.btnImportToWhatsApp.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                StickerRepository.exportBuiltInPackForWhatsApp(requireContext())
                val intent = WhatsAppStickerContentProvider.createAddToWhatsAppIntent(requireContext())
                runCatching { startActivity(intent) }
                    .onFailure {
                        Toast.makeText(requireContext(), "WhatsApp is not installed on this device.", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
