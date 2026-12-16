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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.JadwalPelajaran
import com.kelaskita.app.data.model.JadwalPiket
import com.kelaskita.app.data.model.User
import com.kelaskita.app.ui.components.ComingSoonDialog
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.JadwalRow
import com.kelaskita.app.ui.components.MenuCard
import com.kelaskita.app.ui.components.SectionTitle
import com.kelaskita.app.ui.components.UserAvatar
import com.kelaskita.app.ui.theme.Blue500
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Blue900
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.Pink
import com.kelaskita.app.ui.theme.Purple
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.Teal
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.ui.theme.Warning
import com.kelaskita.app.util.todayIndonesian
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.HomeViewModel

private data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val comingSoon: Boolean = false,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenJadwal: () -> Unit,
    onOpenModul: () -> Unit,
    onOpenUjianHarian: () -> Unit,
    onOpenTugas: () -> Unit,
    onOpenCbt: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val user by viewModel.user.collectAsState()
    val ui by viewModel.ui.collectAsState()
    var comingSoon by remember { mutableStateOf<String?>(null) }

    val menus = listOf(
        MenuItem("Ebook / Modul", Icons.AutoMirrored.Filled.MenuBook, Blue700, onClick = onOpenModul),
        MenuItem("Ujian Harian", Icons.Filled.Quiz, Teal, onClick = onOpenUjianHarian),
        MenuItem("PR / Tugas", Icons.AutoMirrored.Filled.Assignment, Warning, onClick = onOpenTugas),
        MenuItem("Portal CBT (UTS/UAS)", Icons.Filled.Lock, Danger, onClick = onOpenCbt),
        MenuItem("Game Kuis", Icons.Filled.SportsEsports, Purple, comingSoon = true) { comingSoon = "Game Kuis" },
        MenuItem("Pembayaran Sekolah", Icons.Filled.Payments, Success, comingSoon = true) { comingSoon = "Pembayaran Sekolah" },
        MenuItem("Absensi", Icons.Filled.HowToReg, Pink, comingSoon = true) { comingSoon = "Absensi" }
    )

    PullToRefreshBox(
        isRefreshing = ui.loading,
        onRefresh = viewModel::refresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { HomeHeader(user) }

            item {
                SectionTitle(
                    title = "Jadwal Pelajaran Hari Ini" + (ui.hari?.let { " • $it" } ?: ""),
                    action = "Mingguan",
                    onAction = onOpenJadwal
                )
            }
            item {
                HomeCard {
                    when {
                        ui.error != null && ui.pelajaran.isEmpty() -> ErrorInline(ui.error!!, viewModel::refresh)
                        ui.loading && ui.pelajaran.isEmpty() -> Text("Memuat jadwal…", color = TextMuted, modifier = Modifier.padding(8.dp))
                        else -> JadwalToday(ui.pelajaran)
                    }
                }
            }

            item { SectionTitle(title = "Jadwal Piket Hari Ini", action = "Lihat Semua", onAction = onOpenJadwal) }
            item { HomeCard { PiketToday(ui.piket, ui.loading) } }

            item { SectionTitle(title = "Menu Utama") }
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    menus.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { m ->
                                MenuCard(
                                    title = m.title,
                                    icon = m.icon,
                                    tint = m.color,
                                    comingSoon = m.comingSoon,
                                    onClick = m.onClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }

    comingSoon?.let { ComingSoonDialog(featureName = it) { comingSoon = null } }
}

@Composable
private fun HomeHeader(user: User?) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.linearGradient(listOf(Blue900, Blue700, Blue500)))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column {
            Text(todayIndonesian(), color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Welcome to aplikasi Kelas Kita",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(
                    photoUrl = user?.photoUrl,
                    name = user?.name,
                    size = 56.dp,
                    modifier = Modifier.background(Color.White, CircleShape).padding(2.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        user?.name ?: "Siswa",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Kelas ${user?.kelas ?: "-"}  •  NIS ${user?.nis ?: "-"}",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    user?.tagline?.takeIf { it.isNotBlank() }?.let {
                        Text("\"$it\"", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) { content() }
    }
}

@Composable
private fun JadwalToday(items: List<JadwalPelajaran>) {
    if (items.isEmpty()) {
        EmptyState("Tidak ada jadwal pelajaran hari ini 🎉", icon = Icons.Filled.EventBusy)
        return
    }
    items.forEachIndexed { i, item ->
        JadwalRow(item)
        if (i < items.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    }
}

@Composable
private fun PiketToday(items: List<JadwalPiket>, loading: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Teal.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.CleaningServices, null, tint = Teal) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Petugas Piket", style = MaterialTheme.typography.titleMedium)
            Text(
                when {
                    loading && items.isEmpty() -> "Memuat…"
                    items.isEmpty() -> "Tidak ada jadwal piket hari ini"
                    else -> items.joinToString(", ") { it.namaSiswa }
                },
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ErrorInline(message: String, onRetry: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        TextButton(onClick = onRetry) { Text("Coba lagi") }
    }
}
