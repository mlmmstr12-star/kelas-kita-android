package com.kelaskita.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.JadwalRow
import com.kelaskita.app.ui.components.KelasKitaTopBar
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.SectionTitle
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Teal
import com.kelaskita.app.util.DAYS_ID
import com.kelaskita.app.util.todayIndex
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.JadwalViewModel

/** Jadwal Pelajaran & Piket mingguan (Senin – Sabtu). */
@Composable
fun JadwalScreen(
    onBack: () -> Unit,
    viewModel: JadwalViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    var selected by rememberSaveable { mutableIntStateOf(todayIndex()) }

    Scaffold(topBar = { KelasKitaTopBar("Jadwal Mingguan", onBack = onBack) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selected,
                edgePadding = 12.dp,
                containerColor = Color.White,
                contentColor = Blue700
            ) {
                DAYS_ID.forEachIndexed { i, day ->
                    Tab(selected = i == selected, onClick = { selected = i }, text = { Text(day, fontWeight = FontWeight.SemiBold) })
                }
            }
            when {
                ui.loading -> LoadingState()
                ui.error != null -> ErrorState(ui.error!!, onRetry = viewModel::refresh)
                else -> {
                    val day = DAYS_ID[selected]
                    val pelajaran = ui.pelajaran.filter { it.hari.equals(day, ignoreCase = true) }
                    val piket = ui.piket.filter { it.hari.equals(day, ignoreCase = true) }
                    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                        item { SectionTitle("Pelajaran Hari $day") }
                        if (pelajaran.isEmpty()) {
                            item { EmptyState("Tidak ada pelajaran", icon = Icons.Filled.EventBusy) }
                        } else {
                            items(pelajaran, key = { it.id }) { jp ->
                                Card(
                                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) { JadwalRow(jp, Modifier.padding(horizontal = 12.dp)) }
                            }
                        }
                        item { SectionTitle("Petugas Piket Hari $day") }
                        if (piket.isEmpty()) {
                            item { EmptyState("Belum ada petugas piket") }
                        } else {
                            items(piket, key = { "p${it.id}" }) { p ->
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(Modifier.size(8.dp).clip(CircleShape).background(Teal))
                                    Spacer(Modifier.width(12.dp))
                                    Text(p.namaSiswa, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
