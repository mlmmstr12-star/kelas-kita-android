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

// Profil
data class ProfileUiState(val busy: Boolean = false, val message: String? = null)

class ProfileViewModel(private val repo: KelasKitaRepository) : ViewModel() {
    val user: StateFlow<User?> = repo.userFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _config = MutableStateFlow<AppConfig?>(null)
    val config: StateFlow<AppConfig?> = _config.asStateFlow()

    private val _ui = MutableStateFlow(ProfileUiState())
    val ui: StateFlow<ProfileUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { repo.config().onSuccess { _config.value = it } }
        viewModelScope.launch { repo.profile() }
    }

    fun updatePhoto(uri: Uri) = saveProfile(user.value?.tagline.orEmpty(), uri, "Foto profil berhasil diperbarui")

    fun updateTagline(tagline: String) = saveProfile(tagline.trim(), null, "Tagline berhasil diperbarui")

    private fun saveProfile(tagline: String, photo: Uri?, successMessage: String) {
        viewModelScope.launch {
            _ui.value = ProfileUiState(busy = true)
            repo.updateProfile(tagline, photo)
                .onSuccess { _ui.value = ProfileUiState(message = successMessage) }
                .onFailure { _ui.value = ProfileUiState(message = it.message) }
        }
    }

    fun changePassword(old: String, new: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _ui.value = ProfileUiState(busy = true)
            repo.changePassword(old, new)
                .onSuccess { msg -> _ui.value = ProfileUiState(message = msg); onSuccess() }
                .onFailure { _ui.value = ProfileUiState(message = it.message) }
        }
    }

    fun consumeMessage() = _ui.update { it.copy(message = null) }
}

