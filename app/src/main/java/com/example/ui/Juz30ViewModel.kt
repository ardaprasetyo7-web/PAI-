package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.Juz30App
import com.example.data.AyahStatus
import com.example.data.Surah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Juz30UiState(
    val isLoading: Boolean = true,
    val surahs: List<Surah> = emptyList(),
    // Key: "surahNumber:ayahNumber" -> Boolean (true=Hafal, false=Belum/Tidak Hafal)
    val statusMap: Map<String, Boolean> = emptyMap(),
    val showTranslation: Boolean = true,
    val arabicFontSizeSp: Int = 28
) {
    val totalAyahs: Int get() = surahs.sumOf { it.ayahCount }

    val totalMemorized: Int get() = statusMap.values.count { it }

    val totalNotMemorized: Int get() = statusMap.values.count { !it }

    val completedSurahs: Int
        get() = surahs.count { s ->
            s.ayahs.isNotEmpty() && s.ayahs.all { statusMap[keyOf(s.number, it.number)] == true }
        }

    fun getStatus(surahNumber: Int, ayahNumber: Int): AyahStatus {
        return when (statusMap[keyOf(surahNumber, ayahNumber)]) {
            true -> AyahStatus.MEMORIZED
            false -> AyahStatus.NOT_MEMORIZED
            null -> AyahStatus.UNMARKED
        }
    }

    fun memorizedCountForSurah(surah: Surah): Int =
        surah.ayahs.count { statusMap[keyOf(surah.number, it.number)] == true }

    fun notMemorizedCountForSurah(surah: Surah): Int =
        surah.ayahs.count { statusMap[keyOf(surah.number, it.number)] == false }

    companion object {
        fun keyOf(surahNumber: Int, ayahNumber: Int): String = "$surahNumber:$ayahNumber"
    }
}

class Juz30ViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as Juz30App).repository

    private val _uiState = MutableStateFlow(Juz30UiState())
    val uiState: StateFlow<Juz30UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val surahs = repo.loadSurahs()
            _uiState.update { it.copy(surahs = surahs, isLoading = false) }
        }
        viewModelScope.launch {
            repo.memorizationProgress.collect { entities ->
                val map = entities.associate {
                    Juz30UiState.keyOf(it.surahNumber, it.ayahNumber) to it.isMemorized
                }
                _uiState.update { it.copy(statusMap = map) }
            }
        }
    }

    fun markAyahMemorized(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repo.setAyahStatus(surahNumber, ayahNumber, isMemorized = true)
        }
    }

    fun markAyahNotMemorized(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repo.setAyahStatus(surahNumber, ayahNumber, isMemorized = false)
        }
    }

    fun markAllSurah(surah: Surah, isMemorized: Boolean) {
        viewModelScope.launch {
            repo.markAllInSurah(surah, isMemorized)
        }
    }

    fun resetSurah(surahNumber: Int) {
        viewModelScope.launch {
            repo.resetSurah(surahNumber)
        }
    }

    fun toggleTranslation() {
        _uiState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun cycleArabicFontSize() {
        _uiState.update { state ->
            val next = when (state.arabicFontSizeSp) {
                24 -> 28
                28 -> 32
                32 -> 36
                else -> 24
            }
            state.copy(arabicFontSizeSp = next)
        }
    }
}
