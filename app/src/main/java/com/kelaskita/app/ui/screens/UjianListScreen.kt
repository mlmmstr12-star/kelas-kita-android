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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.Ujian
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.KelasKitaTopBar
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.StatusChip
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.Teal
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.util.formatNilai
import com.kelaskita.app.util.formatTanggal
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.UjianListViewModel

/** Daftar Ujian Harian atau Portal CBT (UTS/UAS), tergantung argumen navigasi `tipe`. */
@Composable
fun UjianListScreen(
    onBack: () -> Unit,
    onStart: (id: Int, cbt: Boolean) -> Unit,
    viewModel: UjianListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    val isCbt = viewModel.isCbt
    var confirm by remember { mutableStateOf<Ujian?>(null) }

    // Muat ulang setiap kali layar tampil (misal setelah selesai ujian)
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Scaffold(topBar = { KelasKitaTopBar(if (isCbt) "Portal CBT (UTS / UAS)" else "Ujian Harian", onBack = onBack) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.loading && ui.items.isEmpty() -> LoadingState()
                ui.error != null && ui.items.isEmpty() -> ErrorState(ui.error!!, onRetry = viewModel::refresh)
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isCbt) item { CbtInfoBanner() }
                    if (ui.items.isEmpty()) {
                        item { EmptyState("Belum ada ujian yang tersedia", icon = Icons.Filled.Quiz) }
                    }
                    items(ui.items, key = { it.id }) { ujian ->
                        UjianCard(ujian, isCbt) { if (isCbt) confirm = ujian else onStart(ujian.id, false) }
                    }
                }
            }
        }
    }

    confirm?.let { ujian ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            icon = { Icon(Icons.Filled.Lock, null, tint = Danger) },
            title = { Text("Mulai ${ujian.judul}?") },
            text = {
                Text(
                    "Mode ujian terkunci akan aktif:\n" +
                        "• Layar akan disematkan (Screen Pinning) – tekan \"Mengerti/OK\" bila diminta.\n" +
                        "• Tombol kembali & tangkapan layar diblokir.\n" +
                        "• Waktu ${ujian.durasiMenit} menit, jawaban otomatis dikumpulkan saat waktu habis.\n" +
                        "• Ujian hanya dapat dikerjakan satu kali."
                )
            },
            confirmButton = {
                Button(onClick = { confirm = null; onStart(ujian.id, true) }) { Text("Mulai Ujian") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun CbtInfoBanner() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Danger.copy(alpha = 0.08f)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Security, null, tint = Danger)
        Spacer(Modifier.width(12.dp))
        Text(
            "Portal CBT menggunakan mode ujian aman: layar disematkan, tombol kembali dan screenshot diblokir selama ujian berlangsung.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun UjianCard(ujian: Ujian, isCbt: Boolean, onStart: () -> Unit) {
    val accent = if (isCbt) Danger else Teal
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) { Icon(if (isCbt) Icons.Filled.Lock else Icons.Filled.Quiz, null, tint = accent) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(ujian.judul, style = MaterialTheme.typography.titleMedium)
                    Text(ujian.mapel ?: "-", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                }
                if (ujian.sudahDikerjakan) StatusChip("Nilai ${formatNilai(ujian.nilai)}", Success)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Timer, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${ujian.durasiMenit} menit  •  ${ujian.jumlahSoal} soal", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            if (!ujian.selesai.isNullOrBlank()) {
                Text("Ditutup: ${formatTanggal(ujian.selesai)}", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onStart,
                enabled = !ujian.sudahDikerjakan && ujian.jumlahSoal > 0,
                colors = ButtonDefaults.buttonColors(containerColor = if (isCbt) Danger else Blue700),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (ujian.sudahDikerjakan) "Sudah Dikerjakan" else "Mulai Ujian")
            }
        }
    }
}
