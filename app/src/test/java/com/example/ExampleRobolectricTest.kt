package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.Juz30Database
import com.example.data.Juz30Repository
import com.example.data.toArabicDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Juz30RobolectricTest {

    private lateinit var context: Context
    private lateinit var db: Juz30Database
    private lateinit var repo: Juz30Repository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, Juz30Database::class.java)
            .allowMainThreadQueries()
            .build()
        repo = Juz30Repository(context, db.memorizationDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appNameMatchesHafalAku() {
        assertEquals("HafalAku", context.getString(R.string.app_name))
    }

    @Test
    fun loadsAll37SurahsAnd564AyahsOffline() = runTest {
        val surahs = repo.loadSurahs()
        assertEquals(37, surahs.size)
        assertEquals(78, surahs.first().number)
        assertEquals(114, surahs.last().number)
        assertEquals(564, surahs.sumOf { it.ayahs.size })

        surahs.forEach { surah ->
            assertEquals(surah.ayahCount, surah.ayahs.size)
            surah.ayahs.forEach { ayah ->
                assertTrue("Empty Arabic in ${surah.number}:${ayah.number}", ayah.arabic.isNotBlank())
                assertTrue("Empty translation in ${surah.number}:${ayah.number}", ayah.translation.isNotBlank())
            }
        }
    }

    @Test
    fun memorizationStatusPersistsToggleAndReset() = runTest {
        val alIkhlas = repo.loadSurahs().first { it.number == 112 }

        repo.setAyahStatus(112, 1, isMemorized = true)
        repo.setAyahStatus(112, 2, isMemorized = false)

        val rows1 = repo.memorizationProgress.first()
        assertEquals(2, rows1.size)
        assertTrue(rows1.first { it.ayahNumber == 1 }.isMemorized)
        assertFalse(rows1.first { it.ayahNumber == 2 }.isMemorized)

        repo.markAllInSurah(alIkhlas, isMemorized = true)
        val rows2 = repo.memorizationProgress.first()
        assertEquals(4, rows2.count { it.isMemorized })

        repo.resetSurah(112)
        val rows3 = repo.memorizationProgress.first()
        assertTrue(rows3.isEmpty())
    }

    @Test
    fun easternArabicDigitsFormatCorrectly() {
        assertEquals("١", toArabicDigits(1))
        assertEquals("٤٠", toArabicDigits(40))
        assertEquals("١١٤", toArabicDigits(114))
    }
}
