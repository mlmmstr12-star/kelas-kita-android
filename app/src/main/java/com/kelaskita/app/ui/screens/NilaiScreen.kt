package com.kelaskita.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.NilaiItem
import com.kelaskita.app.data.model.Tugas
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.KelasKitaTopBar
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.StatusChip
import com.kelaskita.app.ui.theme.Blue500
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Blue900
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.ui.theme.Warning
import com.kelaskita.app.util.formatNilai
import com.kelaskita.app.util.formatTanggal
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.NilaiViewModel

/** Riwayat Tugas & Rekap Nilai Pribadi (Ujian + PR/Tugas). */
@Composable
fun NilaiScreen(
    onBack: () -> Unit,
    viewModel: NilaiViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Nilai Ujian", "Riwayat Tugas")

    Scaffold(topBar = { KelasKitaTopBar("Riwayat & Rekap Nilai", onBack = onBack) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.loading -> LoadingState()
                ui.error != null -> ErrorState(ui.error!!, onRetry = viewModel::refresh)
                else -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(Blue900, Blue700, Blue500)))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Rata-Rata Nilai", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatNilai(ui.rekap?.rataRata),
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${ui.rekap?.ujian?.size ?: 0} Ujian",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "${ui.tugas.count { it.status != "belum" }}/${ui.tugas.size} Tugas dikirim",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    TabRow(selectedTabIndex = tab, containerColor = Color.White, contentColor = Blue700) {
                        tabs.forEachIndexed { idx, label ->
                            Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label, fontWeight = FontWeight.SemiBold) })
                        }
                    }

                    if (tab == 0) {
                        val list = ui.rekap?.ujian.orEmpty()
                        if (list.isEmpty()) {
                            EmptyState("Belum ada nilai ujian")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(list) { item -> NilaiCard(item) }
                            }
                        }
                    } else {
                        if (ui.tugas.isEmpty()) {
                            EmptyState("Belum ada riwayat tugas")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(ui.tugas, key = { it.id }) { tugas -> RiwayatTugasCard(tugas) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NilaiCard(item: NilaiItem) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.judul, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(item.mapel, item.tipe?.uppercase()).joinToString(" • "),
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(formatTanggal(item.tanggal), color = TextMuted, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(12.dp))
            StatusChip(formatNilai(item.nilai), Success)
        }
    }
}

@Composable
private fun RiwayatTugasCard(tugas: Tugas) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tugas.judul, style = MaterialTheme.typography.titleMedium)
                Text(tugas.mapel ?: "Tugas", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                val info = if (!tugas.submittedAt.isNullOrBlank()) "Dikirim: ${formatTanggal(tugas.submittedAt)}" else "Batas: ${formatTanggal(tugas.deadline)}"
                Text(info, color = TextMuted, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(12.dp))
            when (tugas.status) {
                "dinilai" -> StatusChip("Nilai ${formatNilai(tugas.nilai)}", Success)
                "dikirim" -> StatusChip("Dikirim", Blue700)
                else -> StatusChip("Belum", Warning)
            }
        }
    }
}
