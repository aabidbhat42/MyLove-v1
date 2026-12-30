package com.example.myloveapp.quran

import java.util.zip.DataFormatException
import java.util.zip.Inflater

data class QuranAudioSlice(
    val surah: Int,
    val ayah: Int,
    val offset: Long,
    val compressedSize: Int
)

data class QuranAudioCatalog(val slices: Map<Pair<Int, Int>, QuranAudioSlice>) {
    fun slice(surah: Int, ayah: Int): QuranAudioSlice? = slices[surah to ayah]
}

object QuranAudioIndex {
    const val SOURCE_URL =
        "https://d.clearquran.com/quran-in-english-clearquran-mp3-verse-by-verse-edtion-allah.zip"

    fun parse(lines: List<String>): QuranAudioCatalog {
        val slices = linkedMapOf<Pair<Int, Int>, QuranAudioSlice>()
        lines.forEach { line ->
            if (line.isBlank()) return@forEach
            val parts = line.split("|")
            require(parts.size == 4) { "An audio index line is not surah|ayah|offset|size." }
            val surah = parts[0].toInt()
            val ayah = parts[1].toInt()
            val key = surah to ayah
            require(key !in slices) { "Duplicate audio for $surah:$ayah." }
            slices[key] = QuranAudioSlice(
                surah = surah,
                ayah = ayah,
                offset = parts[2].toLong(),
                compressedSize = parts[3].toInt()
            )
        }
        return QuranAudioCatalog(slices)
    }

    fun next(surah: Int, ayah: Int, ayahsInSurah: (Int) -> Int): Pair<Int, Int>? {
        val count = ayahsInSurah(surah)
        if (count <= 0) return null
        if (ayah < count) return surah to (ayah + 1)
        if (surah >= 114) return null
        return (surah + 1) to 1
    }

    fun previous(surah: Int, ayah: Int, ayahsInSurah: (Int) -> Int): Pair<Int, Int>? {
        if (ayah > 1) return surah to (ayah - 1)
        if (surah <= 1) return null
        val previousSurah = surah - 1
        val count = ayahsInSurah(previousSurah)
        if (count <= 0) return null
        return previousSurah to count
    }
}

object ZipDeflate {
    fun inflate(compressed: ByteArray): ByteArray {
        val inflater = Inflater(true)
        inflater.setInput(compressed)
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        try {
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count == 0) {
                    if (inflater.finished() || inflater.needsInput()) break
                    throw IllegalArgumentException("The audio could not be decoded.")
                }
                output.write(buffer, 0, count)
            }
        } catch (failed: DataFormatException) {
            throw IllegalArgumentException("The audio could not be decoded.", failed)
        } finally {
            inflater.end()
        }
        val bytes = output.toByteArray()
        require(bytes.size >= 3 && bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) {
            "The decoded audio is not an MP3 file."
        }
        return bytes
    }
}

fun acceptRangedBytes(status: Int, receivedLength: Int, expectedLength: Int): Boolean {
    return (status == 206 || status == 200) && receivedLength == expectedLength && expectedLength > 0
}
