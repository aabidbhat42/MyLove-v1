package com.example.myloveapp.cycle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleCatalogTest {
    @Test
    fun libraryHasAtLeastSeventyDistinctSymptoms() {
        val keys = CycleCatalog.symptoms.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.size >= 70)
        assertTrue(CycleCatalog.picker().size >= 70)
        SymptomGroup.entries.filter { it != SymptomGroup.LIFESTYLE }.forEach { group ->
            assertTrue(group.name, CycleCatalog.symptoms.any { it.group == group && it.inPicker })
        }
    }

    @Test
    fun olderSavedKeysStillHaveLabels() {
        assertEquals("Abdominal cramps", CycleCatalog.label("cramps"))
        assertEquals("Egg-white-like", CycleCatalog.label("discharge_eggwhite"))
        assertEquals("Low energy", CycleCatalog.label("energy_low"))
    }

    @Test
    fun customKeyRejectsBlankAndCatalogCollisions() {
        assertNull(CycleCatalog.customKey(" "))
        assertNull(CycleCatalog.customKey("a"))
        assertEquals("custom_night_cramps", CycleCatalog.customKey("Night cramps"))
    }
}
