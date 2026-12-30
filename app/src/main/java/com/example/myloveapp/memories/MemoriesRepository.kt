package com.example.myloveapp.memories

import android.content.Context
import android.net.Uri
import com.example.myloveapp.data.dao.AlbumDao
import com.example.myloveapp.data.dao.MemoryDao
import com.example.myloveapp.data.dao.SpecialDateDao
import com.example.myloveapp.data.entity.Album
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.SpecialDate
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

data class MemoryLibrary(
    val memories: List<Memory>,
    val albums: List<Album>,
    val dates: List<SpecialDate>
)

@Singleton
class MemoriesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val memories: MemoryDao,
    private val albums: AlbumDao,
    private val dates: SpecialDateDao,
    private val photos: PhotoStore
) {
    fun library(): Flow<MemoryLibrary> = combine(memories.observe(), albums.observe(), dates.observe()) { rows, books, events ->
        MemoryLibrary(rows, books, events)
    }

    suspend fun stage(uri: Uri): PhotoImport = withContext(Dispatchers.IO) {
        photos.cleanupTemps()
        val mime = context.contentResolver.getType(uri)
        val extension = MemoryPaths.extension(mime)
            ?: return@withContext PhotoImport.Rejected(MemoryPaths.rejection(mime))
        val staged = context.contentResolver.openInputStream(uri)?.use { photos.import(it, extension) }
            ?: return@withContext PhotoImport.Rejected("The photo could not be read.")
        if (staged is PhotoImport.Staged && memories.idForHash(staged.hash) != null) {
            photos.discard(staged.tempPath)
            return@withContext PhotoImport.Rejected("This photo is already saved.")
        }
        staged
    }

    fun discard(tempPath: String) = photos.discard(tempPath)

    fun photoFile(path: String) = photos.file(path)?.takeIf { it.isFile }

    suspend fun saveMemory(draft: Memory, stagedPath: String?): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            if (draft.id == 0L) {
                val temp = stagedPath ?: error("Choose a photo first.")
                val path = photos.promote(temp)
                try {
                    memories.insert(draft.copy(id = 0, photoPath = path))
                } catch (failed: Exception) {
                    photos.deleteStored(path)
                    throw failed
                }
            } else {
                memories.update(draft)
                draft.id
            }
        }
    }

    suspend fun deleteMemory(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val memory = memories.get(id) ?: return@runCatching
            memories.delete(id)
            albums.clearCover(id)
            dates.unlinkMemory(id)
            photos.deleteStored(memory.photoPath)
        }
    }

    suspend fun createAlbum(name: String, description: String): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = name.trim()
            if (clean.isEmpty() || MemoryRules.albumNameTaken(albums.all(), clean)) {
                error("Choose a different album name.")
            }
            albums.insert(Album(name = clean, description = description.trim(), createdAt = System.currentTimeMillis()))
        }
    }

    suspend fun renameAlbum(id: Long, name: String, description: String, coverMemoryId: Long?): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val album = albums.get(id) ?: error("That album is no longer available.")
            val clean = name.trim()
            if (MemoryRules.albumNameTaken(albums.all(), clean, ignoringId = id)) error("Choose a different album name.")
            albums.update(album.copy(name = clean, description = description.trim(), coverMemoryId = coverMemoryId))
        }
    }

    suspend fun deleteAlbum(id: Long, deleteMemories: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (deleteMemories) {
                val rows = memories.inAlbum(id)
                memories.deleteInAlbum(id)
                rows.forEach { memory ->
                    albums.clearCover(memory.id)
                    dates.unlinkMemory(memory.id)
                    photos.deleteStored(memory.photoPath)
                }
            } else {
                memories.clearAlbum(id)
            }
            dates.unlinkAlbum(id)
            albums.delete(id)
        }
    }

    suspend fun saveDate(date: SpecialDate): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val id = if (date.id == 0L) dates.insert(date) else {
                dates.update(date)
                date.id
            }
            val stored = dates.get(id) ?: date.copy(id = id)
            syncReminder(stored)
            id
        }
    }

    suspend fun deleteDate(id: Long) = withContext(Dispatchers.IO) {
        dates.delete(id)
        ReminderWork.cancel(context, id)
    }

    suspend fun refreshReminders() = withContext(Dispatchers.IO) {
        dates.all().forEach { syncReminder(it) }
    }

    private fun syncReminder(date: SpecialDate) {
        if (!date.reminderEnabled) {
            ReminderWork.cancel(context, date.id)
            return
        }
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), now.toLocalDate())
        val at = next?.let { SpecialDateRules.reminderAt(it, date.reminderDaysBefore, zone, now) }
        if (next == null || at == null) {
            ReminderWork.cancel(context, date.id)
            return
        }
        ReminderWork.enqueue(
            context,
            ReminderPlan(
                id = date.id,
                title = date.title,
                dateLabel = next.toString(),
                month = date.date.monthValue,
                day = date.date.dayOfMonth,
                annual = SpecialDateRules.isAnnual(date.recurrence),
                daysBefore = date.reminderDaysBefore,
                triggerAtMillis = at.toInstant().toEpochMilli()
            )
        )
    }
}
