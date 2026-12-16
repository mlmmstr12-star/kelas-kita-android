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

// Jadwal mingguan
data class JadwalUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val pelajaran: List<JadwalPelajaran> = emptyList(),
    val piket: List<JadwalPiket> = emptyList()
)

class JadwalViewModel(private val repo: KelasKitaRepository) : ViewModel() {
    private val _ui = MutableStateFlow(JadwalUiState())
    val ui: StateFlow<JadwalUiState> = _ui.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            repo.jadwal("week")
                .onSuccess { d -> _ui.value = JadwalUiState(false, null, d.pelajaran.orEmpty(), d.piket.orEmpty()) }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }
}

