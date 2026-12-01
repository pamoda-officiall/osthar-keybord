package com.osthar.keyboard.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentEmojiDao {
    @Query("SELECT * FROM recent_emojis ORDER BY lastUsedAt DESC LIMIT 49")
    fun observeRecent(): Flow<List<RecentEmojiEntity>>

    @Query("SELECT * FROM recent_emojis ORDER BY lastUsedAt DESC LIMIT 49")
    suspend fun getRecentOnce(): List<RecentEmojiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentEmojiEntity)

    @Query("SELECT useCount FROM recent_emojis WHERE emoji = :emoji LIMIT 1")
    suspend fun getUseCount(emoji: String): Int?
}

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_items ORDER BY isPinned DESC, createdAt DESC LIMIT 60")
    fun observeAll(): Flow<List<ClipboardItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ClipboardItemEntity)

    @Query("DELETE FROM clipboard_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM clipboard_items WHERE isPinned = 0")
    suspend fun clearUnpinned()

    @Query("SELECT EXISTS(SELECT 1 FROM clipboard_items WHERE text = :text)")
    suspend fun exists(text: String): Boolean
}

@Dao
interface FavouriteDao {
    @Query("SELECT * FROM favourite_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavouriteItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavouriteItemEntity)

    @Query("DELETE FROM favourite_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StickerDao {
    @Query("SELECT * FROM custom_stickers ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StickerEntity>>

    @Query("SELECT * FROM custom_stickers WHERE packId = :packId ORDER BY createdAt DESC")
    suspend fun getByPack(packId: String): List<StickerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sticker: StickerEntity): Long

    @Query("DELETE FROM custom_stickers WHERE id = :id")
    suspend fun deleteById(id: Long)
}
