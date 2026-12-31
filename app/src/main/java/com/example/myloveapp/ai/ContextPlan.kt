package com.example.myloveapp.ai

import com.example.myloveapp.cycle.CyclePrediction
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.sleep.SleepRules
import java.time.LocalDateTime

object ContextPlan {
    fun categories(text: String): Set<PersonalDataKind> {
        val value = text.lowercase()
        val found = linkedSetOf<PersonalDataKind>()
        if (listOf("my cycle", "my period", "next period", "fertile", "cycle status", "cycle day").any { value.contains(it) }) {
            found += PersonalDataKind.CYCLE
        }
        if (listOf("my sleep", "sleep last", "how long did i sleep", "hours did i sleep", "my bedtime").any { value.contains(it) }) {
            found += PersonalDataKind.SLEEP
        }
        if (listOf("my mood", "mood log", "feeling low", "i feel low", "i feel anxious").any { value.contains(it) }) {
            found += PersonalDataKind.MOOD
        }
        if (listOf("my memory", "my memories", "saved memory", "photo journal", "my caption").any { value.contains(it) }) {
            found += PersonalDataKind.MEMORY
        }
        return found
    }

    fun wantsMemoryCaption(text: String): Boolean {
        val value = text.lowercase()
        return listOf("caption", "what did i write", "what i wrote").any { value.contains(it) }
    }
}

object ContextFacts {
    fun sleep(entries: List<SleepEntry>, now: LocalDateTime): String {
        val visible = entries.filter { !it.bedtime.isAfter(now) }
        val completed = visible.filter { it.wakeTime != null }.sortedByDescending { it.bedtime }.take(3)
        if (completed.isEmpty() && visible.none { it.wakeTime == null }) return "No sleep records are saved."
        return buildString {
            append("Recorded sleep, newest first. Notes are not included. ")
            visible.firstOrNull { it.wakeTime == null }?.let {
                append("One session is still open from ${it.bedtime}. ")
            }
            if (completed.isEmpty()) return@buildString
            completed.forEach { entry ->
                val minutes = SleepRules.durationMinutes(entry.bedtime, entry.wakeTime)
                append("Bed ${entry.bedtime}, wake ${entry.wakeTime}")
                if (minutes != null) append(", duration ${SleepRules.formatDuration(minutes)}")
                entry.quality?.let { append(", quality $it of 5") }
                append(". ")
            }
            append("Durations are calculated in the app, not by the model.")
        }
    }

    fun mood(entries: List<MoodEntry>): String {
        val recent = entries.sortedByDescending { it.date }.take(3)
        if (recent.isEmpty()) return "No mood records are saved."
        return recent.joinToString(prefix = "Recent mood records, without notes: ") {
            "${it.date} ${it.moods}" + (it.intensity?.let { score -> " intensity $score" } ?: "")
        }
    }

    fun memory(entries: List<Memory>, includeCaption: Boolean): String {
        val recent = entries.sortedByDescending { it.memoryDate }.take(3)
        if (recent.isEmpty()) return "No memories are saved."
        return recent.joinToString(prefix = "Recent memories. Photos are not included. ") { memory ->
            val title = memory.title.ifBlank { "Untitled" }
            val caption = if (includeCaption) memory.caption?.let { " caption: $it" }.orEmpty() else ""
            "$title on ${memory.memoryDate}$caption"
        }
    }

    fun cycle(prediction: CyclePrediction, hasEntries: Boolean): String {
        if (!hasEntries) return "No period records are saved."
        return "Cycle day ${prediction.currentCycleDay ?: "unknown"}. " +
            (if (prediction.isOnPeriod) "On a period. " else "Not on a period. ") +
            "Average cycle ${prediction.averageCycleLength ?: "unknown"} days. " +
            "Next expected ${prediction.nextPeriodStart ?: "unknown"}. " +
            (prediction.confidenceLabel.takeIf { it.isNotBlank() }?.let { "Confidence: $it. " } ?: "") +
            "This is an estimate from the cycle engine, not a medical result."
    }
}
