package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject

class Juz30Repository(
    private val context: Context,
    private val dao: MemorizationDao
) {
    val memorizationProgress: Flow<List<MemorizationEntity>> = dao.observeAll()

    @Volatile
    private var cachedSurahs: List<Surah>? = null

    suspend fun loadSurahs(): List<Surah> {
        cachedSurahs?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open("juz30.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(raw)
            val arr = root.getJSONArray("surahs")
            val list = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val sObj = arr.getJSONObject(i)
                    val ayahArr = sObj.getJSONArray("ayahs")
                    val ayahs = buildList(ayahArr.length()) {
                        for (j in 0 until ayahArr.length()) {
                            val aObj = ayahArr.getJSONObject(j)
                            add(
                                Ayah(
                                    number = aObj.getInt("number"),
                                    arabic = aObj.getString("arabic"),
                                    translation = aObj.getString("translation")
                                )
                            )
                        }
                    }
                    add(
                        Surah(
                            number = sObj.getInt("number"),
                            nameLatin = sObj.getString("nameLatin"),
                            nameArabic = sObj.getString("nameArabic"),
                            meaning = sObj.getString("meaning"),
                            revelation = sObj.getString("revelation"),
                            ayahCount = sObj.getInt("ayahCount"),
                            ayahs = ayahs
                        )
                    )
                }
            }
            cachedSurahs = list
            list
        }
    }

    suspend fun setAyahStatus(surahNumber: Int, ayahNumber: Int, isMemorized: Boolean) {
        dao.upsert(
            MemorizationEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                isMemorized = isMemorized,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearAyahStatus(surahNumber: Int, ayahNumber: Int) {
        dao.deleteOne(surahNumber, ayahNumber)
    }

    suspend fun markAllInSurah(surah: Surah, isMemorized: Boolean) {
        val now = System.currentTimeMillis()
        val entries = surah.ayahs.map { ayah ->
            MemorizationEntity(
                surahNumber = surah.number,
                ayahNumber = ayah.number,
                isMemorized = isMemorized,
                updatedAt = now
            )
        }
        dao.upsertAll(entries)
    }

    suspend fun resetSurah(surahNumber: Int) {
        dao.clearSurah(surahNumber)
    }
}
