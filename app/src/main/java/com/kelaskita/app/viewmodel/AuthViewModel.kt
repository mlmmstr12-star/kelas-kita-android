package com.kelaskita.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.net.Uri
import com.kelaskita.app.KelasKitaApp
import com.kelaskita.app.data.model.AppConfig
import com.kelaskita.app.data.model.HasilUjian
import com.kelaskita.app.data.model.JadwalPelajaran
import com.kelaskita.app.data.model.JadwalPiket
import com.kelaskita.app.data.model.Modul
import com.kelaskita.app.data.model.RekapNilai
import com.kelaskita.app.data.model.Tugas
import com.kelaskita.app.data.model.Ujian
import com.kelaskita.app.data.model.UjianDetail
import com.kelaskita.app.data.model.User
import com.kelaskita.app.data.repository.KelasKitaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Auth / Login
data class LoginUiState(val loading: Boolean = false, val error: String? = null)

class AuthViewModel(private val repo: KelasKitaRepository) : ViewModel() {

    /** null = sedang memeriksa sesi, true = sudah login, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = repo.tokenFlow
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _config = MutableStateFlow<AppConfig?>(null)
    val config: StateFlow<AppConfig?> = _config.asStateFlow()

    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui.asStateFlow()

    init { loadConfig() }

    /** Mengambil gambar background login (dapat diganti Admin) & info sekolah. */
    fun loadConfig() {
        viewModelScope.launch { repo.config().onSuccess { _config.value = it } }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _ui.value = LoginUiState(error = "NIS/Username dan Password wajib diisi")
            return
        }
        viewModelScope.launch {
            _ui.value = LoginUiState(loading = true)
            repo.login(username, password)
                .onSuccess { _ui.value = LoginUiState() }
                .onFailure { _ui.value = LoginUiState(error = it.message) }
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}

