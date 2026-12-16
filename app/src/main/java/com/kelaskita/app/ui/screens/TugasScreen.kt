package com.kelaskita.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kelaskita.app.data.model.Tugas
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.KelasKitaTopBar
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.StatusChip
import com.kelaskita.app.ui.theme.Blue50
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.ui.theme.Warning
import com.kelaskita.app.util.createImageUri
import com.kelaskita.app.util.formatNilai
import com.kelaskita.app.util.formatTanggal
import com.kelaskita.app.util.openUrl
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.TugasViewModel

/** PR / Tugas: daftar tugas + kirim foto pekerjaan (kamera / galeri). */
@Composable
fun TugasScreen(
    onBack: () -> Unit,
    viewModel: TugasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var selected by remember { mutableStateOf<Tugas?>(null) }

    LaunchedEffect(ui.message) {
        ui.message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = { KelasKitaTopBar("PR / Tugas", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.loading && ui.items.isEmpty() -> LoadingState()
                ui.error != null && ui.items.isEmpty() -> ErrorState(ui.error!!, onRetry = viewModel::refresh)
                ui.items.isEmpty() -> EmptyState("Belum ada tugas. Selamat beristirahat!", icon = Icons.AutoMirrored.Filled.Assignment)
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ui.items, key = { it.id }) { tugas ->
                        TugasCard(tugas, onSubmit = { selected = tugas })
                    }
                }
            }
        }
    }

    selected?.let { tugas ->
        SubmitTugasSheet(
            tugas = tugas,
            uploading = ui.uploading,
            onDismiss = { if (!ui.uploading) selected = null },
            onUpload = { uri, catatan -> viewModel.upload(tugas.id, uri, catatan) { selected = null } }
        )
    }
}

@Composable
private fun TugasCard(tugas: Tugas, onSubmit: () -> Unit) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(tugas.mapel ?: "Tugas", color = Blue700, style = MaterialTheme.typography.labelLarge)
                    Text(tugas.judul, style = MaterialTheme.typography.titleMedium)
                }
                when (tugas.status) {
                    "dinilai" -> StatusChip("Nilai ${formatNilai(tugas.nilai)}", Success)
                    "dikirim" -> StatusChip("Menunggu dinilai", Blue700)
                    else -> StatusChip("Belum dikirim", Warning)
                }
            }
            tugas.deskripsi?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Batas: ${formatTanggal(tugas.deadline)}", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                if (tugas.terlambat == true) {
                    Spacer(Modifier.width(8.dp)); StatusChip("Terlambat", Danger)
                }
            }
            tugas.komentar?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    "💬 Guru: $it",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Blue50).padding(10.dp)
                )
            }
            if (tugas.status != "dinilai") {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!tugas.submissionUrl.isNullOrBlank()) {
                        OutlinedButton(onClick = { context.openUrl(tugas.submissionUrl) }, modifier = Modifier.weight(1f)) {
                            Text("Lihat Kiriman")
                        }
                    }
                    Button(onClick = onSubmit, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.CloudUpload, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (tugas.status == "dikirim") "Kirim Ulang" else "Kirim Tugas")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitTugasSheet(
    tugas: Tugas,
    uploading: Boolean,
    onDismiss: () -> Unit,
    onUpload: (Uri, String) -> Unit
) {
    val context = LocalContext.current
    var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var catatan by rememberSaveable { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) imageUri = pendingCameraUri
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text("Kirim Tugas", style = MaterialTheme.typography.titleLarge)
            Text(tugas.judul, color = TextMuted)
            Spacer(Modifier.height(16.dp))

            Box(
                Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)).background(Blue50),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Foto tugas",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.AddAPhoto, null, tint = Blue700, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Ambil foto atau pilih dari galeri", color = TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val uri = context.createImageUri()
                        pendingCameraUri = uri
                        cameraLauncher.launch(uri)
                    },
                    enabled = !uploading,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CameraAlt, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Kamera")
                }
                OutlinedButton(
                    onClick = { galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !uploading,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Galeri")
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan untuk guru (opsional)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { imageUri?.let { onUpload(it, catatan) } },
                enabled = imageUri != null && !uploading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uploading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp)); Text("Mengunggah…")
                } else {
                    Text("Unggah ke Server", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
