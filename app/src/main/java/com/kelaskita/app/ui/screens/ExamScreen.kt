package com.kelaskita.app.ui.screens

import android.app.ActivityManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.HasilUjian
import com.kelaskita.app.data.model.Soal
import com.kelaskita.app.ui.components.CbtLockEffect
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.isScreenPinned
import com.kelaskita.app.ui.theme.Blue50
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.Outline
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.util.findActivity
import com.kelaskita.app.util.formatNilai
import com.kelaskita.app.util.toast
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.ExamViewModel
import kotlinx.coroutines.delay

/**
 * Layar pengerjaan ujian pilihan ganda (native Compose).
 * - Ujian Harian : mode biasa (konfirmasi saat keluar).
 * - Portal CBT   : mode terkunci (Screen Pinning + FLAG_SECURE + tombol kembali diblokir).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(
    onFinish: () -> Unit,
    viewModel: ExamViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    val context = LocalContext.current
    val isCbt = viewModel.isCbt
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    val examRunning = ui.detail != null && ui.result == null

    // ---- Mode ujian terkunci (CBT) ----
    if (isCbt) CbtLockEffect(active = examRunning)

    var pinned by remember { mutableStateOf(true) }
    if (isCbt && examRunning) {
        LaunchedEffect(Unit) {
            val am = context.getSystemService(ActivityManager::class.java)
            while (true) {
                delay(1500)
                pinned = isScreenPinned(am)
            }
        }
    }

    BackHandler(enabled = examRunning) {
        if (isCbt) context.toast("Mode CBT aktif: tombol kembali dinonaktifkan selama ujian")
        else showExitConfirm = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        ui.detail?.ujian?.judul ?: if (isCbt) "Portal CBT" else "Ujian Harian",
                        maxLines = 1, fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    if (!isCbt && ui.result == null) {
                        IconButton(onClick = { if (examRunning) showExitConfirm = true else onFinish() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                        }
                    } else if (isCbt) {
                        Icon(Icons.Filled.Lock, null, modifier = Modifier.padding(start = 16.dp))
                    }
                },
                actions = { if (examRunning) TimerChip(ui.remainingSeconds) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isCbt) Color(0xFF0D2A57) else MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val detail = ui.detail
            val result = ui.result
            when {
                ui.loading -> LoadingState()
                detail == null -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ErrorState(ui.error ?: "Soal tidak dapat dimuat", Modifier.weight(1f), onRetry = viewModel::load)
                    TextButton(onClick = onFinish, modifier = Modifier.padding(16.dp)) { Text("Kembali") }
                }
                result != null -> ResultView(result, onFinish)
                else -> {
                    val soalList = detail.soal.orEmpty()
                    Column(Modifier.fillMaxSize()) {
                        if (isCbt && !pinned) {
                            PinWarning { context.findActivity()?.let { runCatching { it.startLockTask() } } }
                        }
                        if (soalList.isEmpty()) {
                            ErrorState("Ujian ini belum memiliki soal.")
                        } else {
                            QuestionView(
                                soalList = soalList,
                                index = ui.currentIndex.coerceIn(0, soalList.lastIndex),
                                answers = ui.answers,
                                submitting = ui.submitting,
                                error = ui.error,
                                onSelect = viewModel::selectAnswer,
                                onGoTo = viewModel::goTo,
                                onSubmit = { showSubmitConfirm = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSubmitConfirm) {
        val total = ui.detail?.soal?.size ?: 0
        val unanswered = total - ui.answers.size
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Kumpulkan Jawaban?") },
            text = {
                Text(
                    if (unanswered > 0) "Masih ada $unanswered soal yang belum dijawab. Yakin ingin mengumpulkan sekarang?"
                    else "Semua soal sudah dijawab. Kumpulkan jawaban sekarang?"
                )
            },
            confirmButton = { Button(onClick = { showSubmitConfirm = false; viewModel.submit() }) { Text("Kumpulkan") } },
            dismissButton = { TextButton(onClick = { showSubmitConfirm = false }) { Text("Periksa Lagi") } }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Keluar dari ujian?") },
            text = { Text("Jawaban yang belum dikumpulkan akan hilang.") },
            confirmButton = { TextButton(onClick = { showExitConfirm = false; onFinish() }) { Text("Keluar", color = Danger) } },
            dismissButton = { Button(onClick = { showExitConfirm = false }) { Text("Lanjutkan Ujian") } }
        )
    }
}

@Composable
private fun TimerChip(seconds: Int) {
    val critical = seconds <= 60
    Row(
        Modifier
            .padding(end = 12.dp)
            .clip(RoundedCornerShape(50))
            .background(if (critical) Danger else Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Timer, null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("%02d:%02d".format(seconds / 60, seconds % 60), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PinWarning(onRepin: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Danger).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Warning, null, tint = Color.White)
        Spacer(Modifier.width(10.dp))
        Text(
            "Layar belum disematkan. Aktifkan Sematkan Layar agar ujian aman.",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRepin) { Text("Sematkan", color = Color.White, fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionView(
    soalList: List<Soal>,
    index: Int,
    answers: Map<Int, String>,
    submitting: Boolean,
    error: String?,
    onSelect: (Int, String) -> Unit,
    onGoTo: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    val soal = soalList[index]
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        LinearProgressIndicator(
            progress = { answers.size.toFloat() / soalList.size },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            trackColor = Blue50
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Soal ${index + 1} dari ${soalList.size}  •  Terjawab ${answers.size}",
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(soal.pertanyaan, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
        }
        Spacer(Modifier.height(12.dp))

        soal.opsi.orEmpty().forEach { opsi ->
            val selected = answers[soal.id] == opsi.key
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) Blue50 else Color.White)
                    .border(BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Blue700 else Outline), RoundedCornerShape(14.dp))
                    .clickable { onSelect(soal.id, opsi.key) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(if (selected) Blue700 else Blue50),
                    contentAlignment = Alignment.Center
                ) {
                    Text(opsi.key, color = if (selected) Color.White else Blue700, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(opsi.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Danger, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onGoTo(index - 1) }, enabled = index > 0, modifier = Modifier.weight(1f)) {
                Text("Sebelumnya")
            }
            if (index < soalList.lastIndex) {
                Button(onClick = { onGoTo(index + 1) }, modifier = Modifier.weight(1f)) { Text("Selanjutnya") }
            } else {
                Button(onClick = onSubmit, enabled = !submitting, modifier = Modifier.weight(1f)) {
                    if (submitting) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Kumpulkan")
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Navigasi Soal", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            soalList.forEachIndexed { i, s ->
                val answered = answers.containsKey(s.id)
                val current = i == index
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (answered) Blue700 else Color.White)
                        .border(if (current) 2.dp else 1.dp, if (current) Danger else Outline, RoundedCornerShape(10.dp))
                        .clickable { onGoTo(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${i + 1}", color = if (answered) Color.White else Blue700, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onSubmit, enabled = !submitting, modifier = Modifier.fillMaxWidth()) {
            Text("Selesai & Kumpulkan")
        }
    }
}

@Composable
private fun ResultView(result: HasilUjian, onFinish: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = Success, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Ujian Selesai!", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.size(150.dp).clip(CircleShape).background(Blue50),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatNilai(result.nilai), fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Blue700)
                Text("Nilai", color = TextMuted)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Benar ${result.benar} dari ${result.total} soal",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Selesai") }
    }
}
