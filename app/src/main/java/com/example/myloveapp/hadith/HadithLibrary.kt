package com.example.myloveapp.hadith

data class HadithCategory(val id: Int, val title: String, val parentId: Int)

data class EnglishHadithRow(
    val id: Int,
    val title: String,
    val english: String,
    val arabic: String,
    val explanation: String,
    val hints: String,
    val grade: String,
    val attribution: String,
    val version: Int
)

data class ArabicHadithRow(
    val id: Int,
    val title: String,
    val arabic: String,
    val explanation: String,
    val hints: String,
    val grade: String,
    val attribution: String,
    val reference: String,
    val version: Int
)

data class HadithRecord(
    val id: Int,
    val title: String,
    val arabic: String,
    val english: String?,
    val explanation: String,
    val hints: String,
    val grade: String,
    val attribution: String,
    val reference: String,
    val version: Int,
    val englishEdition: Boolean,
    val arabicEditionDiffers: Boolean,
    val categoryIds: List<Int>
)

data class HadithLibrary(
    val records: List<HadithRecord>,
    val categories: List<HadithCategory>
) {
    private val byId = records.associateBy { it.id }
    private val children = categories.groupBy { it.parentId }

    fun record(id: Int): HadithRecord? = byId[id]

    fun topCategories(): List<HadithCategory> = categories.filter { it.parentId == 0 }.sortedBy { it.id }

    fun childCategories(id: Int): List<HadithCategory> = children[id].orEmpty().sortedBy { it.title }

    fun inCategory(id: Int): List<HadithRecord> {
        val ids = descendantIds(id)
        return records.filter { record -> record.categoryIds.any { it in ids } }.sortedBy { it.id }
    }

    fun search(query: String): List<HadithRecord> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val asId = trimmed.toIntOrNull()
        return records.asSequence().filter { record ->
            (asId != null && record.id == asId) ||
                record.title.contains(trimmed, ignoreCase = true) ||
                record.english?.contains(trimmed, ignoreCase = true) == true ||
                record.arabic.contains(trimmed) ||
                record.attribution.contains(trimmed, ignoreCase = true)
        }.take(40).toList()
    }

    private fun descendantIds(id: Int): Set<Int> {
        val found = linkedSetOf(id)
        val pending = ArrayDeque<Int>()
        pending.add(id)
        while (pending.isNotEmpty()) {
            val next = pending.removeFirst()
            children[next].orEmpty().forEach { child ->
                if (found.add(child.id)) pending.add(child.id)
            }
        }
        return found
    }
}

object HadithMerge {
    fun library(
        englishRows: List<EnglishHadithRow>,
        arabicRows: List<ArabicHadithRow>,
        englishCategories: List<HadithCategory>,
        arabicCategories: List<HadithCategory>,
        links: List<Pair<Int, Int>>
    ): HadithLibrary {
        val arabicById = arabicRows.associateBy { it.id }
        val categories = linkedMapOf<Int, HadithCategory>()
        englishCategories.forEach { categories[it.id] = it }
        arabicCategories.forEach { row -> if (row.id !in categories) categories[row.id] = row }
        val grouped = links.groupBy({ it.second }, { it.first })
        val records = mutableListOf<HadithRecord>()
        val seen = mutableSetOf<Int>()
        englishRows.forEach { row ->
            seen += row.id
            val arabicEdition = arabicById[row.id]
            records += HadithRecord(
                id = row.id,
                title = row.title,
                arabic = row.arabic,
                english = row.english,
                explanation = row.explanation,
                hints = row.hints,
                grade = row.grade,
                attribution = row.attribution,
                reference = arabicEdition?.reference.orEmpty(),
                version = row.version,
                englishEdition = true,
                arabicEditionDiffers = arabicEdition != null && arabicEdition.arabic != row.arabic,
                categoryIds = grouped[row.id].orEmpty().distinct()
            )
        }
        arabicRows.forEach { row ->
            if (row.id in seen) return@forEach
            records += HadithRecord(
                id = row.id,
                title = row.title,
                arabic = row.arabic,
                english = null,
                explanation = row.explanation,
                hints = row.hints,
                grade = row.grade,
                attribution = row.attribution,
                reference = row.reference,
                version = row.version,
                englishEdition = false,
                arabicEditionDiffers = false,
                categoryIds = grouped[row.id].orEmpty().distinct()
            )
        }
        return HadithLibrary(records, categories.values.toList())
    }
}
