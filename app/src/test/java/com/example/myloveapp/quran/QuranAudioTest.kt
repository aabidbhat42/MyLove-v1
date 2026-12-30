package com.example.myloveapp.quran

import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.Deflater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranAudioTest {
    private val index = QuranAudioIndex.parse(asset("clearquran-audio-index.txt").readLines())
    private val arabic = QuranText.parse(asset("quran-uthmani.txt").readLines(), asset("quran-data.xml").readText())

    @Test
    fun everyAyahHasOneLicensedAudioSlice() {
        val keys = arabic.ayahsBySurah.values.flatten().map { it.surah to it.number }.toSet()
        assertEquals(6236, index.slices.size)
        assertEquals(keys, index.slices.keys)
        val first = index.slice(1, 1)!!
        assertEquals(431810L, first.offset)
        assertEquals(16946, first.compressedSize)
        assertEquals(419832L, index.slice(114, 6)!!.offset)
        assertFalse(index.slices.keys.any { it.second == 0 })
    }

    @Test
    fun nextAndPreviousFollowAyahAndSurahBoundaries() {
        val counts = arabic.surahs.associate { it.number to it.ayahCount }
        fun count(surah: Int) = counts[surah] ?: 0
        assertEquals(1 to 2, QuranAudioIndex.next(1, 1, ::count))
        assertEquals(2 to 1, QuranAudioIndex.next(1, 7, ::count))
        assertNull(QuranAudioIndex.next(114, 6, ::count))
        assertEquals(1 to 6, QuranAudioIndex.previous(1, 7, ::count))
        assertEquals(1 to 7, QuranAudioIndex.previous(2, 1, ::count))
        assertNull(QuranAudioIndex.previous(1, 1, ::count))
    }

    @Test
    fun deflateRoundTripKeepsAnMp3Header() {
        val original = "ID3".toByteArray() + ByteArray(32) { 1 }
        assertTrue(original.contentEquals(ZipDeflate.inflate(rawDeflate(original))))
        assertFalse(acceptRangedBytes(206, 10, 11))
        assertTrue(acceptRangedBytes(206, 11, 11))
        assertFalse(acceptRangedBytes(404, 11, 11))
    }

    private fun rawDeflate(bytes: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.DEFAULT_COMPRESSION, true)
        deflater.setInput(bytes)
        deflater.finish()
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(64)
        while (!deflater.finished()) {
            val count = deflater.deflate(buffer)
            output.write(buffer, 0, count)
        }
        deflater.end()
        return output.toByteArray()
    }

    private fun asset(name: String): File {
        val direct = File("src/main/assets/quran/$name")
        if (direct.exists()) return direct
        return File("app/src/main/assets/quran/$name")
    }
}
