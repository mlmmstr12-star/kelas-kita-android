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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.Modul
import com.kelaskita.app.ui.components.EmptyState
import com.kelaskita.app.ui.components.ErrorState
import com.kelaskita.app.ui.components.KelasKitaTopBar
import com.kelaskita.app.ui.components.LoadingState
import com.kelaskita.app.ui.components.StatusChip
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.ui.theme.Warning
import com.kelaskita.app.util.downloadFile
import com.kelaskita.app.util.openUrl
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.ModulViewModel

/** Ebook / Modul: daftar materi PDF/PPT dari server – bisa dibuka atau diunduh. */
@Composable
fun ModulScreen(
    onBack: () -> Unit,
    viewModel: ModulViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val ui by viewModel.ui.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(topBar = { KelasKitaTopBar("Ebook / Modul", onBack = onBack) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari judul atau mata pelajaran") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            when {
                ui.loading -> LoadingState()
                ui.error != null -> ErrorState(ui.error!!, onRetry = viewModel::refresh)
                else -> {
                    val list = ui.items.filter {
                        query.isBlank() || it.judul.contains(query, true) || it.mapel.orEmpty().contains(query, true)
                    }
                    if (list.isEmpty()) {
                        EmptyState("Belum ada materi", icon = Icons.AutoMirrored.Filled.MenuBook)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(list, key = { it.id }) { modul ->
                                ModulCard(
                                    modul = modul,
                                    onOpen = { context.openUrl(modul.fileUrl) },
                                    onDownload = { context.downloadFile(modul.fileUrl, modul.judul) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModulCard(modul: Modul, onOpen: () -> Unit, onDownload: () -> Unit) {
    val type = modul.fileType.orEmpty().lowercase()
    val (icon, color) = when {
        type == "pdf" -> Icons.Filled.PictureAsPdf to Danger
        type.startsWith("ppt") -> Icons.Filled.Slideshow to Warning
        else -> Icons.Filled.Description to Blue700
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, null, tint = color) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(modul.judul, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(modul.mapel ?: "Umum", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                }
                StatusChip(type.uppercase().ifEmpty { "FILE" }, color)
            }
            modul.deskripsi?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = TextMuted, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpen, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp)); Text("Buka")
                }
                Button(onClick = onDownload, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp)); Text("Unduh")
                }
            }
        }
    }
}
