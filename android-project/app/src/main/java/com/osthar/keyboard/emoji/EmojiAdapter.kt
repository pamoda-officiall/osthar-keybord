package com.osthar.keyboard.emoji

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.osthar.keyboard.databinding.ItemEmojiBinding
import com.osthar.keyboard.prefs.OstharPrefs

class EmojiAdapter(
    private val onEmojiClick: (EmojiEntry) -> Unit,
    private val onEmojiLongPress: (View, EmojiEntry) -> Unit
) : PagingDataAdapter<EmojiEntry, EmojiAdapter.EmojiViewHolder>(DIFF) {

    var animateOpenStagger: Boolean = false

    inner class EmojiViewHolder(
        private val binding: ItemEmojiBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: EmojiEntry?, position: Int) {
            if (entry == null) {
                binding.tvEmoji.text = ""
                return
            }
            binding.tvEmoji.text = entry.emoji

            if (animateOpenStagger && !OstharPrefs.reduceAnimation && position < 28) {
                binding.root.alpha = 0f
                binding.root.scaleX = 0.85f
                binding.root.scaleY = 0.85f
                binding.root.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay((position * 20L).coerceAtMost(240L))
                    .setDuration(140L)
                    .start()
            } else {
                binding.root.alpha = 1f
                binding.root.scaleX = 1f
                binding.root.scaleY = 1f
            }

            binding.root.setOnClickListener { view ->
                if (!OstharPrefs.reduceAnimation) {
                    view.animate().scaleX(1.18f).scaleY(1.18f).setDuration(60L)
                        .withEndAction {
                            view.animate().scaleX(1f).scaleY(1f).setDuration(70L).start()
                        }.start()
                }
                onEmojiClick(entry)
            }

            binding.root.setOnLongClickListener { view ->
                onEmojiLongPress(view, entry)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmojiViewHolder {
        val binding = ItemEmojiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EmojiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EmojiViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EmojiEntry>() {
            override fun areItemsTheSame(oldItem: EmojiEntry, newItem: EmojiEntry): Boolean {
                return oldItem.emoji == newItem.emoji && oldItem.category == newItem.category
            }

            override fun areContentsTheSame(oldItem: EmojiEntry, newItem: EmojiEntry): Boolean {
                return oldItem == newItem
            }
        }
    }
}
