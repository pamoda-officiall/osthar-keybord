package com.osthar.keyboard.sticker

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.UriMatcher
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File

/**
 * Exports custom & built-in Osthar sticker packs to WhatsApp via WhatsApp's official Third-Party Sticker API.
 */
class WhatsAppStickerContentProvider : ContentProvider() {

    private val matcher = UriMatcher(UriMatcher.NO_MATCH)

    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        val authority = "${ctx.packageName}.stickercontentprovider"
        matcher.addURI(authority, "metadata", CODE_METADATA)
        matcher.addURI(authority, "metadata/*", CODE_METADATA_SINGLE)
        matcher.addURI(authority, "stickers/*", CODE_STICKERS)
        matcher.addURI(authority, "stickers_asset/*/*", CODE_STICKER_ASSET)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: return null
        return when (matcher.match(uri)) {
            CODE_METADATA, CODE_METADATA_SINGLE -> buildMetadataCursor(ctx)
            CODE_STICKERS -> buildStickersCursor(ctx, uri.lastPathSegment ?: "osthar_pack_1")
            else -> null
        }
    }

    private fun buildMetadataCursor(ctx: Context): Cursor {
        val cols = arrayOf(
            "sticker_pack_identifier",
            "sticker_pack_name",
            "sticker_pack_publisher",
            "sticker_pack_icon",
            "android_play_store_link",
            "ios_app_download_link",
            "sticker_pack_publisher_email",
            "sticker_pack_publisher_website",
            "sticker_pack_privacy_policy_website",
            "sticker_pack_license_agreement_website",
            "image_data_version",
            "avoid_cache",
            "animated_sticker_pack"
        )
        val cursor = MatrixCursor(cols)
        cursor.addRow(
            arrayOf<Any>(
                "osthar_pack_1",
                "Osthar Sri Lanka Pack",
                "Osthar Keyboard",
                "tray_icon.png",
                "https://play.google.com/store/apps/details?id=${ctx.packageName}",
                "",
                "support@osthar.lk",
                "https://osthar.lk",
                "https://osthar.lk/privacy",
                "https://osthar.lk/terms",
                "1",
                0,
                0
            )
        )
        return cursor
    }

    private fun buildStickersCursor(ctx: Context, packId: String): Cursor {
        val cols = arrayOf("sticker_file_name", "sticker_emoji")
        val cursor = MatrixCursor(cols)
        val dir = File(ctx.filesDir, "stickers/$packId")
        val files = dir.listFiles()?.filter { it.extension.equals("webp", true) } ?: emptyList()
        for (file in files) {
            cursor.addRow(arrayOf<Any>(file.name, "🇱🇰,😊"))
        }
        return cursor
    }

    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor? {
        val ctx = context ?: return null
        val segments = uri.pathSegments
        if (segments.size >= 3 && segments[0] == "stickers_asset") {
            val packId = segments[1]
            val fileName = segments[2]
            val target = File(ctx.filesDir, "stickers/$packId/$fileName")
            if (target.exists()) {
                val pfd = ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY)
                return AssetFileDescriptor(pfd, 0, AssetFileDescriptor.UNKNOWN_LENGTH)
            }
        }
        return null
    }

    override fun getType(uri: Uri): String {
        val ctx = context ?: return "application/octet-stream"
        val authority = "${ctx.packageName}.stickercontentprovider"
        return when (matcher.match(uri)) {
            CODE_METADATA -> "vnd.android.cursor.dir/vnd.$authority.metadata"
            CODE_METADATA_SINGLE -> "vnd.android.cursor.item/vnd.$authority.metadata"
            CODE_STICKERS -> "vnd.android.cursor.dir/vnd.$authority.stickers"
            CODE_STICKER_ASSET -> "image/webp"
            else -> "application/octet-stream"
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        private const val CODE_METADATA = 1
        private const val CODE_METADATA_SINGLE = 2
        private const val CODE_STICKERS = 3
        private const val CODE_STICKER_ASSET = 4

        fun createAddToWhatsAppIntent(
            context: Context,
            packId: String = "osthar_pack_1",
            packName: String = "Osthar Sri Lanka Pack"
        ): Intent {
            return Intent("com.whatsapp.intent.action.ENABLE_STICKER_PACK").apply {
                putExtra("sticker_pack_id", packId)
                putExtra("sticker_pack_authority", "${context.packageName}.stickercontentprovider")
                putExtra("sticker_pack_name", packName)
            }
        }
    }
}
