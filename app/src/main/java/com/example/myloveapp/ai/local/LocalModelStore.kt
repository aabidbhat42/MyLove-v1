package com.example.myloveapp.ai.local

import java.io.File

class LocalModelStore(
    directory: File,
    val spec: PinnedModel = LocalModelSpec.pinned
) {
    val directory: File = directory.apply { mkdirs() }
    val modelFile: File = File(this.directory, spec.fileName)
    val partialFile: File = File(this.directory, spec.fileName + ".partial")
    private val marker: File = File(this.directory, spec.fileName + ".sha256")

    fun isReady(): Boolean {
        if (!modelFile.isFile || modelFile.length() != spec.sizeBytes) return false
        if (marker.isFile && marker.readText().trim().equals(spec.sha256, ignoreCase = true)) return true
        val matches = ModelChecksum.sha256(modelFile).equals(spec.sha256, ignoreCase = true)
        if (matches) markVerified() else marker.delete()
        return matches
    }

    fun markVerified() {
        marker.writeText(spec.sha256)
    }

    fun hasPartial(): Boolean = partialFile.isFile && partialFile.length() > 0L

    fun deleteAll() {
        modelFile.delete()
        partialFile.delete()
        marker.delete()
    }
}
