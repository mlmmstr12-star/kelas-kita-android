package com.kelaskita.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelaskita.app.data.model.SchoolProfile
import com.kelaskita.app.ui.components.UserAvatar
import com.kelaskita.app.ui.theme.Blue50
import com.kelaskita.app.ui.theme.Blue500
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Blue900
import com.kelaskita.app.ui.theme.Danger
import com.kelaskita.app.ui.theme.Success
import com.kelaskita.app.ui.theme.Teal
import com.kelaskita.app.ui.theme.TextMuted
import com.kelaskita.app.util.openWhatsApp
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.ProfileViewModel

/**
 * Halaman Profil Siswa:
 * - Ubah Foto Profil & Tagline
 * - Riwayat Tugas & Rekap Nilai Pribadi
 * - Profil Sekolah SMK Wijaya
 * - Ganti Password
 * - Chat Admin (WhatsApp)
 * - Keluar (Logout)
 */
@Composable
fun ProfileScreen(
    onOpenNilai: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val user by viewModel.user.collectAsState()
    val config by viewModel.config.collectAsState()
    val ui by viewModel.ui.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    var showTaglineDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showSchoolDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.updatePhoto(uri)
    }

    LaunchedEffect(ui.message) {
        ui.message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(Brush.linearGradient(listOf(Blue900, Blue700, Blue500)))
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            UserAvatar(
                                photoUrl = user?.photoUrl,
                                name = user?.name,
                                size = 96.dp,
                                modifier = Modifier
                                    .background(Color.White, CircleShape)
                                    .padding(3.dp)
                                    .clickable(enabled = !ui.busy) {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                            )
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable(enabled = !ui.busy) {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (ui.busy) {
                                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.CameraAlt, "Ubah Foto", tint = Blue700, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(user?.name ?: "Siswa", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Kelas ${user?.kelas ?: "-"}  •  NIS ${user?.nis ?: "-"}",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable { showTaglineDialog = true }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                user?.tagline?.takeIf { it.isNotBlank() } ?: "Tambah tagline / moto belajar…",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.Edit, "Ubah Tagline", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(18.dp)) }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Filled.Assessment,
                            tint = Blue700,
                            title = "Riwayat Tugas & Rekap Nilai",
                            subtitle = "Lihat nilai PR, Ujian Harian, dan CBT",
                            onClick = onOpenNilai
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ProfileMenuRow(
                            icon = Icons.Filled.Edit,
                            tint = Teal,
                            title = "Ubah Tagline Profil",
                            subtitle = "Perbarui moto atau status singkat Anda",
                            onClick = { showTaglineDialog = true }
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ProfileMenuRow(
                            icon = Icons.Filled.School,
                            tint = Blue500,
                            title = "Profil Sekolah SMK Wijaya",
                            subtitle = "Informasi, alamat, dan kontak sekolah",
                            onClick = { showSchoolDialog = true }
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ProfileMenuRow(
                            icon = Icons.Filled.LockReset,
                            tint = Color(0xFFF57C00),
                            title = "Ganti Password",
                            subtitle = "Amankan akun Kelas Kita Anda",
                            onClick = { showPasswordDialog = true }
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            tint = Success,
                            title = "Chat Admin (WhatsApp)",
                            subtitle = "Hubungi admin sekolah untuk bantuan",
                            onClick = {
                                val msg = "Halo Admin Kelas Kita SMK Wijaya, saya ${user?.name ?: ""} (NIS: ${user?.nis ?: ""}, Kelas: ${user?.kelas ?: ""}) ingin bertanya."
                                context.openWhatsApp(config?.adminWhatsapp, msg)
                            }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar dari Akun", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showTaglineDialog) {
        var text by rememberSaveable { mutableStateOf(user?.tagline.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showTaglineDialog = false },
            title = { Text("Ubah Tagline") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 120) text = it },
                    label = { Text("Tagline / Moto Belajar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { showTaglineDialog = false; viewModel.updateTagline(text) }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showTaglineDialog = false }) { Text("Batal") } }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            busy = ui.busy,
            onDismiss = { showPasswordDialog = false },
            onSubmit = { old, new -> viewModel.changePassword(old, new) { showPasswordDialog = false } }
        )
    }

    if (showSchoolDialog) {
        SchoolProfileDialog(school = config?.school) { showSchoolDialog = false }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Kelas Kita?") },
            text = { Text("Anda harus masuk kembali menggunakan NIS/Username dan Password.") },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Danger)
                ) { Text("Keluar") }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = tint) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextMuted)
    }
}

@Composable
private fun ChangePasswordDialog(
    busy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (old: String, new: String) -> Unit
) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Ganti Password") },
        text = {
            Column {
                OutlinedTextField(
                    value = oldPass,
                    onValueChange = { oldPass = it; error = null },
                    label = { Text("Password Lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it; error = null },
                    label = { Text("Password Baru (min. 6 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it; error = null },
                    label = { Text("Konfirmasi Password Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Danger, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    when {
                        oldPass.isBlank() || newPass.isBlank() -> error = "Semua kolom wajib diisi"
                        newPass.length < 6 -> error = "Password baru minimal 6 karakter"
                        newPass != confirmPass -> error = "Konfirmasi password tidak cocok"
                        else -> onSubmit(oldPass, newPass)
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun SchoolProfileDialog(school: SchoolProfile?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.School, null, tint = Blue700) },
        title = { Text(school?.name ?: "SMK Wijaya") },
        text = {
            Column {
                Text(
                    school?.about?.takeIf { it.isNotBlank() }
                        ?: "SMK Wijaya menyelenggarakan pembelajaran digital terpadu melalui platform e-Learning Kelas Kita.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Blue50).padding(12.dp)
                ) {
                    Text("Alamat: ${school?.address ?: "Jl. Pendidikan No. 1"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Telepon: ${school?.phone ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Email: ${school?.email ?: "info@smkwijaya.sch.id"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Website: ${school?.website ?: "https://elearning.smkwijaya.sch.id"}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}
