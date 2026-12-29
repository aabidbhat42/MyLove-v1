package com.example.myloveapp.islam

import com.example.myloveapp.data.entity.TasbihDhikrEntity
import com.example.myloveapp.data.entity.TasbihSessionEntity
import java.time.Instant
import java.time.ZoneId

data class TasbihDhikr(
    val id: Long,
    val label: String,
    val arabic: String?,
    val transliteration: String?,
    val meaning: String?,
    val targetCount: Int,
    val presetKey: String?
)

data class TasbihSessionState(
    val id: Long,
    val dhikrId: Long,
    val count: Int,
    val targetCount: Int,
    val startedAt: Long,
    val targetReachedAt: Long?,
    val endedAt: Long?,
    val updatedAt: Long,
    val lastIncrementAt: Long?
)

data class TasbihPreset(
    val key: String,
    val label: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val targetCount: Int,
    val sortOrder: Int
)

object TasbihPresets {
    val all: List<TasbihPreset> = listOf(
        TasbihPreset(
            key = "subhanallah",
            label = "SubhanAllah",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "Subhanallah",
            meaning = "Glory be to Allah",
            targetCount = 33,
            sortOrder = 0
        ),
        TasbihPreset(
            key = "alhamdulillah",
            label = "Alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            meaning = "All praise is for Allah",
            targetCount = 33,
            sortOrder = 1
        ),
        TasbihPreset(
            key = "allahu_akbar",
            label = "Allahu Akbar",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            meaning = "Allah is the Greatest",
            targetCount = 33,
            sortOrder = 2
        ),
        TasbihPreset(
            key = "astaghfirullah",
            label = "Astaghfirullah",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            meaning = "I seek Allah's forgiveness",
            targetCount = 100,
            sortOrder = 3
        ),
        TasbihPreset(
            key = "la_ilaha_illallah",
            label = "La ilaha illallah",
            arabic = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            meaning = "There is no god except Allah",
            targetCount = 100,
            sortOrder = 4
        ),
        TasbihPreset(
            key = "salawat",
            label = "Salawat upon the Prophet ﷺ",
            arabic = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ",
            transliteration = "Allahumma salli ala Muhammad",
            meaning = "O Allah, send blessings upon Muhammad",
            targetCount = 10,
            sortOrder = 5
        )
    )
}

object TasbihRules {
    const val MIN_TARGET = 1
    const val MAX_TARGET = 10000

    fun validTarget(value: Int): Boolean = value in MIN_TARGET..MAX_TARGET

    fun dayKey(epochMillis: Long, zone: ZoneId): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate().toString()
    }

    fun increment(session: TasbihSessionState, now: Long): TasbihSessionState {
        check(session.endedAt == null) { "A closed session cannot be counted." }
        val count = session.count + 1
        val reached = session.targetReachedAt ?: if (count >= session.targetCount) now else null
        return session.copy(
            count = count,
            targetReachedAt = reached,
            updatedAt = now,
            lastIncrementAt = now
        )
    }

    data class Undo(val session: TasbihSessionState, val undoneAt: Long?)

    fun undo(session: TasbihSessionState, now: Long): Undo {
        val marked = session.lastIncrementAt
        if (marked == null || session.count <= 0 || session.endedAt != null) {
            return Undo(session, null)
        }
        val count = session.count - 1
        val reached = if (count < session.targetCount) null else session.targetReachedAt
        return Undo(
            session = session.copy(
                count = count,
                targetReachedAt = reached,
                updatedAt = now,
                lastIncrementAt = null
            ),
            undoneAt = marked
        )
    }

    data class Reset(val closed: TasbihSessionState?, val opened: TasbihSessionState)

    fun reset(session: TasbihSessionState, now: Long): Reset {
        if (session.count == 0 && session.targetReachedAt == null) {
            return Reset(closed = null, opened = session)
        }
        val closed = session.copy(
            endedAt = now,
            updatedAt = now,
            lastIncrementAt = null
        )
        val opened = TasbihSessionState(
            id = 0,
            dhikrId = session.dhikrId,
            count = 0,
            targetCount = session.targetCount,
            startedAt = now,
            targetReachedAt = null,
            endedAt = null,
            updatedAt = now,
            lastIncrementAt = null
        )
        return Reset(closed, opened)
    }

    fun changeTarget(session: TasbihSessionState, target: Int, now: Long): TasbihSessionState {
        require(validTarget(target)) { "Target must be from $MIN_TARGET to $MAX_TARGET." }
        val reached = when {
            session.count >= target && session.targetReachedAt == null -> now
            session.count < target -> null
            else -> session.targetReachedAt
        }
        return session.copy(targetCount = target, targetReachedAt = reached, updatedAt = now)
    }
}

internal fun TasbihDhikrEntity.toModel() = TasbihDhikr(
    id = id,
    label = label,
    arabic = arabic,
    transliteration = transliteration,
    meaning = meaning,
    targetCount = targetCount,
    presetKey = presetKey
)

internal fun TasbihSessionEntity.toState() = TasbihSessionState(
    id = id,
    dhikrId = dhikrId,
    count = count,
    targetCount = targetCount,
    startedAt = startedAt,
    targetReachedAt = targetReachedAt,
    endedAt = endedAt,
    updatedAt = updatedAt,
    lastIncrementAt = lastIncrementAt
)

internal fun TasbihSessionState.toEntity() = TasbihSessionEntity(
    id = id,
    dhikrId = dhikrId,
    count = count,
    targetCount = targetCount,
    startedAt = startedAt,
    targetReachedAt = targetReachedAt,
    endedAt = endedAt,
    updatedAt = updatedAt,
    lastIncrementAt = lastIncrementAt
)

internal fun TasbihPreset.toEntity(createdAt: Long) = TasbihDhikrEntity(
    label = label,
    arabic = arabic,
    transliteration = transliteration,
    meaning = meaning,
    targetCount = targetCount,
    presetKey = key,
    createdAt = createdAt,
    sortOrder = sortOrder
)
