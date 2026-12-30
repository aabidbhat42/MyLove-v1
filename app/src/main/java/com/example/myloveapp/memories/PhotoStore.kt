package com.example.myloveapp.memories

import android.content.Context
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

sealed class PhotoImport {
    data class Staged(val tempPath: String, val hash: String) : PhotoImport()
    data class Rejected(val reason: String) : PhotoImport()
}

@Singleton
class PhotoStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val root = context.filesDir

    fun import(source: InputStream, extension: String): PhotoImport {
        if (extension !in setOf("jpg", "jpeg", "png", "webp")) {
            return PhotoImport.Rejected("Use a JPEG, PNG, or WebP photo.")
        }
        val relative = MemoryPaths.tempPath(UUID.randomUUID().toString(), extension)
        val file = File(root, relative)
        file.parentFile?.mkdirs()
        try {
            file.outputStream().use { output ->
                val copied = source.copyTo(output)
                if (copied <= 0L) {
                    file.delete()
                    return PhotoImport.Rejected("The selected photo was empty.")
                }
            }
        } catch (failed: Exception) {
            file.delete()
            return PhotoImport.Rejected("The photo could not be saved. Check the free space and try again.")
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            file.delete()
            return PhotoImport.Rejected("That file is not a readable photo.")
        }
        return PhotoImport.Staged(relative, hash(file))
    }

    fun promote(tempPath: String): String {
        val temp = file(tempPath) ?: throw IllegalStateException("The selected photo is no longer available.")
        val extension = temp.extension.lowercase()
        val relative = MemoryPaths.storedPath(UUID.randomUUID().toString(), extension)
        val destination = File(root, relative)
        destination.parentFile?.mkdirs()
        if (!temp.renameTo(destination)) {
            temp.copyTo(destination, overwrite = true)
            temp.delete()
        }
        return relative
    }

    fun discard(relative: String) {
        if (MemoryPaths.isTemp(relative)) file(relative)?.delete()
    }

    fun deleteStored(relative: String) {
        if (MemoryPaths.isStored(relative)) file(relative)?.delete()
    }

    fun file(relative: String): File? {
        if (!MemoryPaths.isSafe(relative)) return null
        val file = File(root, relative)
        val rootPath = root.canonicalFile
        val candidate = file.canonicalFile
        if (!candidate.path.startsWith(rootPath.path + File.separator)) return null
        return candidate
    }

    fun cleanupTemps() {
        val folder = File(root, "memories/.tmp")
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        folder.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) file.delete()
        }
    }

    private fun hash(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
