package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.Juz30ViewModel
import com.example.ui.SurahDetailScreen
import com.example.ui.SurahListScreen
import com.example.ui.theme.Juz30Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: Juz30ViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val navController = rememberNavController()

            Juz30Theme {
                NavHost(
                    navController = navController,
                    startDestination = "surah_list"
                ) {
                    composable("surah_list") {
                        SurahListScreen(
                            state = uiState,
                            onSurahClick = { surahNumber ->
                                navController.navigate("surah/$surahNumber")
                            }
                        )
                    }
                    composable(
                        route = "surah/{surahNumber}",
                        arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val number = backStackEntry.arguments?.getInt("surahNumber") ?: 78
                        val index = uiState.surahs.indexOfFirst { it.number == number }
                        val surah = uiState.surahs.getOrNull(index)
                        if (surah != null) {
                            SurahDetailScreen(
                                surah = surah,
                                state = uiState,
                                hasPrev = index > 0,
                                hasNext = index < uiState.surahs.lastIndex,
                                onBack = { navController.popBackStack() },
                                onMarkMemorized = { ayahNum ->
                                    viewModel.markAyahMemorized(surah.number, ayahNum)
                                },
                                onMarkNotMemorized = { ayahNum ->
                                    viewModel.markAyahNotMemorized(surah.number, ayahNum)
                                },
                                onMarkAllMemorized = {
                                    viewModel.markAllSurah(surah, isMemorized = true)
                                },
                                onResetSurah = {
                                    viewModel.resetSurah(surah.number)
                                },
                                onToggleTranslation = { viewModel.toggleTranslation() },
                                onCycleFontSize = { viewModel.cycleArabicFontSize() },
                                onNavigatePrev = {
                                    val prev = uiState.surahs.getOrNull(index - 1) ?: return@SurahDetailScreen
                                    navController.navigate("surah/${prev.number}") {
                                        popUpTo("surah_list")
                                    }
                                },
                                onNavigateNext = {
                                    val next = uiState.surahs.getOrNull(index + 1) ?: return@SurahDetailScreen
                                    navController.navigate("surah/${next.number}") {
                                        popUpTo("surah_list")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
