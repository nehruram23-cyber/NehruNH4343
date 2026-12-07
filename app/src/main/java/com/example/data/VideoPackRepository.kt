package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.VideoPackDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class VideoPackRepository(
    private val dao: VideoPackDao,
    private val context: Context
) {
    val savedPacks: Flow<List<YouTubePack>> = dao.getAllPacks().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun savePack(pack: YouTubePack): Long = withContext(Dispatchers.IO) {
        dao.insertPack(pack.toEntity())
    }

    suspend fun deletePack(id: Long, thumbnailPath: String?) = withContext(Dispatchers.IO) {
        dao.deletePackById(id)
        if (!thumbnailPath.isNullOrBlank()) {
            runCatching { File(thumbnailPath).delete() }
        }
    }

    suspend fun saveThumbnailForPack(packId: Long, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
        val file = File(dir, "thumb_${packId}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        dao.updateThumbnailPath(packId, file.absolutePath)
        file.absolutePath
    }

    suspend fun loadBitmapFromPath(path: String): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext null
        BitmapFactory.decodeFile(file.absolutePath)
    }

    suspend fun exportThumbnailToGallery(bitmap: Bitmap, titleSlug: String): Boolean =
        withContext(Dispatchers.IO) {
            val safeName = titleSlug.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(28).ifBlank { "thumbnail" }
            val filename = "TubeSathi_${safeName}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/TubeSathi")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: return@withContext false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                true
            } catch (_: Exception) {
                resolver.delete(uri, null, null)
                false
            }
        }

    suspend fun createShareableThumbnailUri(bitmap: Bitmap): Uri = withContext(Dispatchers.IO) {
        val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(shareDir, "tubesathi_share_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
