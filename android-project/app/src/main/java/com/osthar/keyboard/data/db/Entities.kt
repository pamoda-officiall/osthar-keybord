package com.osthar.keyboard.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_emojis")
data class RecentEmojiEntity(
    @PrimaryKey val emoji: String,
    val lastUsedAt: Long,
    val useCount: Int = 1
)

@Entity(tableName = "clipboard_items")
data class ClipboardItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val createdAt: Long,
    val isPinned: Boolean = false
)

@Entity(tableName = "favourite_items")
data class FavouriteItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val type: String, // "WORD" or "STICKER"
    val label: String = "",
    val createdAt: Long
)

@Entity(tableName = "custom_stickers")
data class StickerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packId: String,
    val title: String,
    val imagePath: String,
    val isCustom: Boolean = false,
    val createdAt: Long
)
