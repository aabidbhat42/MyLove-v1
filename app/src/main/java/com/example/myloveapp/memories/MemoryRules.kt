package com.example.myloveapp.memories

import com.example.myloveapp.data.entity.Album
import com.example.myloveapp.data.entity.Memory
import java.time.LocalDate

data class MemoryFilter(
    val text: String = "",
    val albumId: Long? = null,
    val uncategorised: Boolean = false,
    val favourites: Boolean = false,
    val from: LocalDate? = null,
    val to: LocalDate? = null
)

data class MemoryMonth(val year: Int, val month: Int, val memories: List<Memory>)

object MemoryText {
    fun tags(raw: String): List<String> {
        val kept = linkedSetOf<String>()
        raw.split(',').forEach { part ->
            val clean = part.trim()
            if (clean.isNotEmpty() && kept.none { it.equals(clean, ignoreCase = true) }) kept += clean
        }
        return kept.toList()
    }

    fun joinTags(raw: String): String = tags(raw).joinToString(", ")
}

object MemoryRules {
    fun sorted(memories: List<Memory>): List<Memory> {
        return memories.sortedWith(compareByDescending<Memory> { it.memoryDate }.thenByDescending { it.id })
    }

    fun filter(memories: List<Memory>, albums: List<Album>, query: MemoryFilter): List<Memory> {
        val text = query.text.trim()
        val albumNames = albums.associate { it.id to it.name }
        return sorted(memories).filter { memory ->
            if (query.favourites && !memory.favourite) return@filter false
            if (query.uncategorised && memory.albumId != null) return@filter false
            if (query.albumId != null && memory.albumId != query.albumId) return@filter false
            if (query.from != null && memory.memoryDate.isBefore(query.from)) return@filter false
            if (query.to != null && memory.memoryDate.isAfter(query.to)) return@filter false
            if (text.isEmpty()) return@filter true
            val album = memory.albumId?.let { albumNames[it] }.orEmpty()
            memory.title.contains(text, ignoreCase = true) ||
                memory.caption.orEmpty().contains(text, ignoreCase = true) ||
                memory.tags.contains(text, ignoreCase = true) ||
                album.contains(text, ignoreCase = true)
        }
    }

    fun months(memories: List<Memory>): List<MemoryMonth> {
        return sorted(memories)
            .groupBy { it.memoryDate.year to it.memoryDate.monthValue }
            .map { (key, rows) -> MemoryMonth(key.first, key.second, rows) }
    }

    fun albumNameTaken(albums: List<Album>, name: String, ignoringId: Long? = null): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return true
        return albums.any { it.id != ignoringId && it.name.trim().equals(clean, ignoreCase = true) }
    }

    fun withoutAlbum(memories: List<Memory>, albumId: Long): List<Memory> {
        return memories.map { if (it.albumId == albumId) it.copy(albumId = null) else it }
    }
}

object MemoryPaths {
    private val stored = Regex("memories/[0-9a-fA-F-]{36}\\.(jpg|jpeg|png|webp)")
    private val temporary = Regex("memories/\\.tmp/[0-9a-fA-F-]{36}\\.(jpg|jpeg|png|webp)")

    fun extension(mime: String?): String? = when (mime?.lowercase()) {
        "image/jpeg" -> "jpg"
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> null
    }

    fun rejection(mime: String?): String = when (mime?.lowercase()) {
        "image/heic", "image/heif" -> "HEIC and HEIF photos are not supported. Choose a JPEG, PNG, or WebP photo."
        else -> "Use a JPEG, PNG, or WebP photo."
    }

    fun storedPath(id: String, extension: String): String {
        require(extension in setOf("jpg", "jpeg", "png", "webp"))
        return "memories/$id.$extension"
    }

    fun tempPath(id: String, extension: String): String {
        require(extension in setOf("jpg", "jpeg", "png", "webp"))
        return "memories/.tmp/$id.$extension"
    }

    fun isStored(path: String): Boolean = stored.matches(path) && !path.contains("..")

    fun isTemp(path: String): Boolean = temporary.matches(path) && !path.contains("..")

    fun isSafe(path: String): Boolean = isStored(path) || isTemp(path)
}
