package com.osthar.keyboard.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecentEmojiEntity::class,
        ClipboardItemEntity::class,
        FavouriteItemEntity::class,
        StickerEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class OstharDatabase : RoomDatabase() {
    abstract fun recentEmojiDao(): RecentEmojiDao
    abstract fun clipboardDao(): ClipboardDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun stickerDao(): StickerDao

    companion object {
        @Volatile
        private var INSTANCE: OstharDatabase? = null

        fun getInstance(context: Context): OstharDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OstharDatabase::class.java,
                    "osthar_keyboard.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
