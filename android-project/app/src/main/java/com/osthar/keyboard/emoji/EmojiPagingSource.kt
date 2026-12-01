package com.osthar.keyboard.emoji

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.osthar.keyboard.data.db.RecentEmojiDao

/**
 * Paging 3 PagingSource for Emoji grid.
 * Loads only visible page (49 items = 7x7) and preloads next 50 lazily.
 */
class EmojiPagingSource(
    private val category: EmojiCategory,
    private val query: String,
    private val recentEmojiDao: RecentEmojiDao
) : PagingSource<Int, EmojiEntry>() {

    override fun getRefreshKey(state: PagingState<Int, EmojiEntry>): Int? {
        return state.anchorPosition?.let { pos ->
            val page = state.closestPageToPosition(pos)
            page?.prevKey?.plus(state.config.pageSize) ?: page?.nextKey?.minus(state.config.pageSize)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, EmojiEntry> {
        val offset = params.key ?: 0
        val limit = params.loadSize

        val items = when {
            query.isNotBlank() -> EmojiCatalog.search(query, offset, limit)
            category == EmojiCategory.RECENT -> {
                if (offset > 0) emptyList()
                else recentEmojiDao.getRecentOnce().map {
                    EmojiEntry(emoji = it.emoji, category = EmojiCategory.RECENT, keywords = it.emoji)
                }
            }
            else -> EmojiCatalog.getCategorySlice(category, offset, limit)
        }

        val nextKey = if (items.size < limit || (category == EmojiCategory.RECENT && query.isBlank())) {
            null
        } else {
            offset + items.size
        }

        return LoadResult.Page(
            data = items,
            prevKey = if (offset == 0) null else (offset - limit).coerceAtLeast(0),
            nextKey = nextKey
        )
    }
}
