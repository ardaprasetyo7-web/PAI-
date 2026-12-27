package com.example.data

import androidx.room.Entity

data class Ayah(
    val number: Int,
    val arabic: String,
    val translation: String
)

data class Surah(
    val number: Int,
    val nameLatin: String,
    val nameArabic: String,
    val meaning: String,
    val revelation: String,
    val ayahCount: Int,
    val ayahs: List<Ayah>
)

/**
 * Status hafalan per ayat:
 * - true  = Hafal
 * - false = Belum / Tidak Hafal
 * (Jika baris belum ada di database, status default belum ditandai / belum hafal.)
 */
@Entity(
    tableName = "ayah_memorization",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class MemorizationEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val isMemorized: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class AyahStatus {
    UNMARKED,
    MEMORIZED,
    NOT_MEMORIZED
}

fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}
