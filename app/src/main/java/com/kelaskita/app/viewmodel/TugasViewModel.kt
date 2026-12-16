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

// PR / Tugas
data class TugasUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val items: List<Tugas> = emptyList(),
    val uploading: Boolean = false,
    val message: String? = null
)

class TugasViewModel(private val repo: KelasKitaRepository) : ViewModel() {
    private val _ui = MutableStateFlow(TugasUiState())
    val ui: StateFlow<TugasUiState> = _ui.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            repo.tugas()
                .onSuccess { list -> _ui.update { it.copy(loading = false, items = list) } }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    /** Unggah foto pekerjaan (multipart/form-data) ke server. */
    fun upload(tugasId: Int, imageUri: Uri, catatan: String, onSuccess: () -> Unit) {
        if (_ui.value.uploading) return
        viewModelScope.launch {
            _ui.update { it.copy(uploading = true) }
            repo.uploadTugas(tugasId, imageUri, catatan)
                .onSuccess { msg ->
                    _ui.update { it.copy(uploading = false, message = msg) }
                    onSuccess()
                    refresh()
                }
                .onFailure { e -> _ui.update { it.copy(uploading = false, message = e.message) } }
        }
    }

    fun consumeMessage() = _ui.update { it.copy(message = null) }
}

