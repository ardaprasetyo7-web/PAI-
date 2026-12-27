package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Ayah
import com.example.data.AyahStatus
import com.example.data.Surah
import com.example.data.toArabicDigits
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorizedBg
import com.example.ui.theme.MemorizedBorder
import com.example.ui.theme.MemorizedGreen
import com.example.ui.theme.NotMemorizedAmber
import com.example.ui.theme.NotMemorizedBg
import com.example.ui.theme.NotMemorizedBorder

private enum class AyahFilter(val label: String) {
    ALL("Semua"),
    MEMORIZED("Hafal"),
    NOT_MEMORIZED("Belum Hafal")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surah: Surah,
    state: Juz30UiState,
    hasPrev: Boolean,
    hasNext: Boolean,
    onBack: () -> Unit,
    onMarkMemorized: (Int) -> Unit,
    onMarkNotMemorized: (Int) -> Unit,
    onMarkAllMemorized: () -> Unit,
    onResetSurah: () -> Unit,
    onToggleTranslation: () -> Unit,
    onCycleFontSize: () -> Unit,
    onNavigatePrev: () -> Unit,
    onNavigateNext: () -> Unit
) {
    var ayahFilter by remember { mutableStateOf(AyahFilter.ALL) }
    var showMenu by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val memorizedCount = state.memorizedCountForSurah(surah)
    val notMemorizedCount = state.notMemorizedCountForSurah(surah)
    val progress = if (surah.ayahCount > 0) memorizedCount.toFloat() / surah.ayahCount.toFloat() else 0f

    val filteredAyahs = remember(surah, state.statusMap, ayahFilter) {
        surah.ayahs.filter { ayah ->
            val status = state.getStatus(surah.number, ayah.number)
            when (ayahFilter) {
                AyahFilter.ALL -> true
                AyahFilter.MEMORIZED -> status == AyahStatus.MEMORIZED
                AyahFilter.NOT_MEMORIZED -> status != AyahStatus.MEMORIZED
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = surah.nameLatin,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${surah.meaning} • ${surah.ayahCount} ayat",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleTranslation,
                        modifier = Modifier.testTag("toggle_translation_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = stringResource(R.string.cd_toggle_translation),
                            tint = if (state.showTranslation) Color(0xFFF6D98B) else Color.White.copy(alpha = 0.55f)
                        )
                    }
                    IconButton(
                        onClick = onCycleFontSize,
                        modifier = Modifier.testTag("cycle_font_size_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = stringResource(R.string.cd_font_size)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu lainnya")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tandai Semua Hafal") },
                                leadingIcon = { Icon(Icons.Default.DoneAll, contentDescription = null, tint = MemorizedGreen) },
                                onClick = {
                                    showMenu = false
                                    onMarkAllMemorized()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Reset Hafalan Surah") },
                                leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null, tint = NotMemorizedAmber) },
                                onClick = {
                                    showMenu = false
                                    showResetConfirm = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onNavigatePrev,
                        enabled = hasPrev
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sebelumnya")
                    }
                    Text(
                        text = "$memorizedCount / ${surah.ayahCount} Hafal",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (memorizedCount == surah.ayahCount) MemorizedGreen else EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onNavigateNext,
                        enabled = hasNext
                    ) {
                        Text("Berikutnya")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Surah Header + Progress Bar + Filter Chips
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = surah.nameArabic,
                            fontFamily = AmiriArabic,
                            fontSize = 26.sp,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = GoldBorder, thickness = 1.dp)
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriArabic,
                            fontSize = 24.sp,
                            color = EmeraldDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (memorizedCount == surah.ayahCount) MemorizedGreen else EmeraldPrimary,
                            trackColor = GoldSoft,
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hafal: $memorizedCount ayat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MemorizedGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Ditandai belum: $notMemorizedCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = NotMemorizedAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Ayah Filter Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AyahFilter.entries.forEach { f ->
                        val label = when (f) {
                            AyahFilter.ALL -> "Semua (${surah.ayahCount})"
                            AyahFilter.MEMORIZED -> "Hafal ($memorizedCount)"
                            AyahFilter.NOT_MEMORIZED -> "Belum (${surah.ayahCount - memorizedCount})"
                        }
                        FilterChip(
                            selected = ayahFilter == f,
                            onClick = { ayahFilter = f },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (f) {
                                    AyahFilter.MEMORIZED -> MemorizedGreen
                                    AyahFilter.NOT_MEMORIZED -> NotMemorizedAmber
                                    AyahFilter.ALL -> EmeraldPrimary
                                },
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filteredAyahs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (ayahFilter == AyahFilter.MEMORIZED) {
                                "Belum ada ayat yang ditandai hafal di surah ini."
                            } else {
                                "MasyaAllah! Seluruh ayat surah ini sudah hafal."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredAyahs, key = { it.number }) { ayah ->
                    val status = state.getStatus(surah.number, ayah.number)
                    AyahMemorizationCard(
                        ayah = ayah,
                        status = status,
                        showTranslation = state.showTranslation,
                        arabicFontSizeSp = state.arabicFontSizeSp,
                        onMarkMemorized = { onMarkMemorized(ayah.number) },
                        onMarkNotMemorized = { onMarkNotMemorized(ayah.number) },
                        modifier = Modifier.testTag("ayah_card_${surah.number}_${ayah.number}")
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Hafalan Surah?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua tanda hafal pada Surah ${surah.nameLatin} akan dihapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetSurah()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NotMemorizedAmber)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun AyahMemorizationCard(
    ayah: Ayah,
    status: AyahStatus,
    showTranslation: Boolean,
    arabicFontSizeSp: Int,
    onMarkMemorized: () -> Unit,
    onMarkNotMemorized: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (status) {
        AyahStatus.MEMORIZED -> MemorizedBg
        AyahStatus.NOT_MEMORIZED -> NotMemorizedBg
        AyahStatus.UNMARKED -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when (status) {
        AyahStatus.MEMORIZED -> MemorizedBorder
        AyahStatus.NOT_MEMORIZED -> NotMemorizedBorder
        AyahStatus.UNMARKED -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (status == AyahStatus.UNMARKED) 1.dp else 1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Ayah number badge + Status indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = when (status) {
                        AyahStatus.MEMORIZED -> MemorizedGreen
                        AyahStatus.NOT_MEMORIZED -> NotMemorizedAmber
                        AyahStatus.UNMARKED -> GoldSoft
                    },
                    border = BorderStroke(1.dp, if (status == AyahStatus.UNMARKED) GoldBorder else Color.Transparent)
                ) {
                    Text(
                        text = "${ayah.number}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (status == AyahStatus.UNMARKED) EmeraldDark else Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                val statusLabel = when (status) {
                    AyahStatus.MEMORIZED -> "Hafal"
                    AyahStatus.NOT_MEMORIZED -> "Belum Hafal"
                    AyahStatus.UNMARKED -> "Belum Ditandai"
                }
                val statusColor = when (status) {
                    AyahStatus.MEMORIZED -> MemorizedGreen
                    AyahStatus.NOT_MEMORIZED -> NotMemorizedAmber
                    AyahStatus.UNMARKED -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Arabic RTL Verse with authentic Eastern Arabic ayah marker
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "${ayah.arabic}  ﴿${toArabicDigits(ayah.number)}﴾",
                    fontFamily = AmiriArabic,
                    fontSize = arabicFontSizeSp.sp,
                    lineHeight = (arabicFontSizeSp * 1.9f).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Indonesian Translation (toggleable for memorization testing)
            AnimatedVisibility(
                visible = showTranslation,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(
                        color = borderColor.copy(alpha = 0.65f),
                        thickness = 0.8.dp
                    )
                    Text(
                        text = ayah.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Dedicated 2-button toggle: Hafal / Tidak Hafal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusToggleButton(
                    label = "Hafal",
                    icon = Icons.Default.Check,
                    selected = status == AyahStatus.MEMORIZED,
                    activeColor = MemorizedGreen,
                    inactiveTint = MemorizedGreen,
                    inactiveBorder = MemorizedBorder,
                    onClick = onMarkMemorized,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_hafal_${ayah.number}")
                )
                StatusToggleButton(
                    label = "Tidak Hafal",
                    icon = if (status == AyahStatus.NOT_MEMORIZED) Icons.Default.Close else Icons.Default.BookmarkBorder,
                    selected = status == AyahStatus.NOT_MEMORIZED,
                    activeColor = NotMemorizedAmber,
                    inactiveTint = NotMemorizedAmber,
                    inactiveBorder = NotMemorizedBorder,
                    onClick = onMarkNotMemorized,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_tidak_hafal_${ayah.number}")
                )
            }
        }
    }
}

@Composable
private fun StatusToggleButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    inactiveTint: Color,
    inactiveBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeColor else Color.White,
        border = BorderStroke(1.dp, if (selected) activeColor else inactiveBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else inactiveTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else inactiveTint,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
