package app.ojas.planner.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import app.ojas.planner.domain.util.IndianFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores user photos (Moments, Vision Board) as separate compressed JPEG files
 * inside app-private internal storage (`filesDir/moments/`), keeping Room SQLite
 * tiny and fast. Zero broad storage permissions required (pairs with PickVisualMedia).
 */
class LocalImageStore(private val context: Context) {
    private val momentsDir: File
        get() = File(context.filesDir, "moments").apply { if (!exists()) mkdirs() }

    suspend fun savePickedImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext null

            val maxSide = 1080
            val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height, 1))
            val targetW = maxOf(1, (bitmap.width * scale).toInt())
            val targetH = maxOf(1, (bitmap.height * scale).toInt())
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true).also { bitmap.recycle() }
            } else {
                bitmap
            }

            val fileName = "moment_${UUID.randomUUID().toString().take(12)}.jpg"
            val outFile = File(momentsDir, fileName)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            scaled.recycle()
            fileName
        }.getOrNull()
    }

    fun resolveFile(fileName: String?): File? {
        val safe = IndianFormat.sanitizeRelativeFileName(fileName) ?: return null
        val root = momentsDir.canonicalPath + File.separator
        val file = File(momentsDir, safe)
        return if (file.exists() && file.canonicalPath.startsWith(root)) file else null
    }

    fun targetFileFor(fileName: String?): File? {
        val safe = IndianFormat.sanitizeRelativeFileName(fileName) ?: return null
        val root = momentsDir.canonicalPath + File.separator
        val file = File(momentsDir, safe)
        return if (file.canonicalPath.startsWith(root)) file else null
    }

    suspend fun deleteFile(fileName: String?) = withContext(Dispatchers.IO) {
        resolveFile(fileName)?.delete()
    }
}
