package com.example.gjcookbook.data.image

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class RecipeImageStore(context: Context) {

    private val imagesDir = File(context.filesDir, "recipe_images").also { it.mkdirs() }

    suspend fun copyFromUri(uri: Uri, contentResolver: android.content.ContentResolver): String =
        withContext(Dispatchers.IO) {
            val dest = File(imagesDir, "${UUID.randomUUID()}.jpg")
            contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to open image: $uri")
            dest.absolutePath
        }

    suspend fun copyFromUris(
        uris: List<Uri>,
        contentResolver: android.content.ContentResolver,
    ): List<String> = uris.map { copyFromUri(it, contentResolver) }

    suspend fun deleteFiles(paths: List<String>) = withContext(Dispatchers.IO) {
        paths.forEach { path ->
            if (!path.startsWith("res:")) {
                File(path).takeIf { it.exists() }?.delete()
            }
        }
    }

    suspend fun readBytes(path: String): ByteArray? = withContext(Dispatchers.IO) {
        if (path.startsWith("res:")) return@withContext null
        val file = File(path)
        if (!file.exists() || !file.isFile) null else file.readBytes()
    }

    suspend fun writeImportedImage(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        val dest = File(imagesDir, "${UUID.randomUUID()}.jpg")
        dest.writeBytes(bytes)
        dest.absolutePath
    }
}
