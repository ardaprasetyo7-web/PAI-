package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Surah
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorizedBg
import com.example.ui.theme.MemorizedGreen
import com.example.ui.theme.NotMemorizedAmber
import com.example.ui.theme.NotMemorizedBg

private enum class SurahFilter(val label: String) {
    ALL("Semua"),
    COMPLETED("Hafal Penuh"),
    IN_PROGRESS("Belum Selesai")
}

@Composable
fun SurahListScreen(
    state: Juz30UiState,
    onSurahClick: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SurahFilter.ALL) }

    val filteredSurahs = remember(state.surahs, state.statusMap, query, filter) {
        state.surahs.filter { s ->
            val memCount = state.memorizedCountForSurah(s)
            val isComplete = s.ayahCount > 0 && memCount == s.ayahCount
            val matchFilter = when (filter) {
                SurahFilter.ALL -> true
                SurahFilter.COMPLETED -> isComplete
                SurahFilter.IN_PROGRESS -> !isComplete
            }
            val matchQuery = query.isBlank() ||
                s.nameLatin.contains(query, ignoreCase = true) ||
                s.meaning.contains(query, ignoreCase = true) ||
                s.number.toString() == query.trim()
            matchFilter && matchQuery
        }
    }

    val overallProgress = if (state.totalAyahs > 0) {
        state.totalMemorized.toFloat() / state.totalAyahs.toFloat()
    } else 0f

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_juz30_banner)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = EmeraldPrimary
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Hero Emerald & Gold Arabesque Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_juz30_banner,
                            contentDescription = stringResource(R.string.cd_banner),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            EmeraldDark.copy(alpha = 0.72f),
                                            EmeraldPrimary.copy(alpha = 0.65f),
                                            EmeraldDark.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GoldAccent.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MenuBook,
                                            contentDescription = null,
                                            tint = Color(0xFFF6D98B),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "HafalAku",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Juz 30 • 37 Surah • ${state.totalAyahs} Ayat • Offline",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Text(
                                    text = "جُزْءُ عَمَّ",
                                    fontFamily = AmiriArabic,
                                    fontSize = 24.sp,
                                    color = Color(0xFFF6D98B),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Overall Progress Card overlaid inside hero
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color(0xFFF6D98B).copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Progres Hafalan",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = "${(overallProgress * 100).toInt()}%",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFFF6D98B),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { overallProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = Color(0xFFF6D98B),
                                        trackColor = Color.White.copy(alpha = 0.22f),
                                        strokeCap = StrokeCap.Round
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Hafal: ${state.totalMemorized}/${state.totalAyahs} ayat",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = "Surah selesai: ${state.completedSurahs}/37",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Search & Filter Controls
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_surah_input"),
                            placeholder = { Text("Cari surah (contoh: Al-Ikhlas, An-Naba')...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = stringResource(R.string.cd_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = stringResource(R.string.cd_clear_search)
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SurahFilter.entries.forEach { itemFilter ->
                                val selected = filter == itemFilter
                                FilterChip(
                                    selected = selected,
                                    onClick = { filter = itemFilter },
                                    label = {
                                        Text(
                                            when (itemFilter) {
                                                SurahFilter.ALL -> "${itemFilter.label} (${state.surahs.size})"
                                                SurahFilter.COMPLETED -> "${itemFilter.label} (${state.completedSurahs})"
                                                SurahFilter.IN_PROGRESS -> itemFilter.label
                                            },
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                if (filteredSurahs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (filter == SurahFilter.COMPLETED) {
                                    "Belum ada surah yang hafal penuh.\nKetuk surah untuk mulai menandai ayat."
                                } else {
                                    "Surah \"$query\" tidak ditemukan di Juz 30."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        SurahCard(
                            surah = surah,
                            memorizedCount = state.memorizedCountForSurah(surah),
                            notMemorizedCount = state.notMemorizedCountForSurah(surah),
                            onClick = { onSurahClick(surah.number) },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .testTag("surah_card_${surah.number}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahCard(
    surah: Surah,
    memorizedCount: Int,
    notMemorizedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isComplete = surah.ayahCount > 0 && memorizedCount == surah.ayahCount
    val progress = if (surah.ayahCount > 0) memorizedCount.toFloat() / surah.ayahCount.toFloat() else 0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isComplete) MemorizedBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isComplete) MemorizedGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Rub-el-hizb inspired rotated square badge
                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .rotate(45f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isComplete) MemorizedGreen else GoldSoft)
                            .padding(1.dp)
                    )
                    Text(
                        text = "${surah.number}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isComplete) Color.White else EmeraldDark,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = surah.nameLatin,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isComplete) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Hafal penuh",
                                tint = MemorizedGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = "${surah.meaning} • ${surah.ayahCount} ayat • ${surah.revelation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = surah.nameArabic.removePrefix("سُورَةُ ").trim(),
                    fontFamily = AmiriArabic,
                    fontSize = 22.sp,
                    color = if (isComplete) MemorizedGreen else EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Progress bar + status summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (isComplete) MemorizedGreen else EmeraldPrimary,
                    trackColor = GoldSoft,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "$memorizedCount/${surah.ayahCount} hafal",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isComplete) MemorizedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                if (notMemorizedCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NotMemorizedBg
                    ) {
                        Text(
                            text = "$notMemorizedCount belum",
                            style = MaterialTheme.typography.labelSmall,
                            color = NotMemorizedAmber,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
