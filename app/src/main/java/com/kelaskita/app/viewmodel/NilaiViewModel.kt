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

// Riwayat Tugas & Rekap Nilai
data class NilaiUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val rekap: RekapNilai? = null,
    val tugas: List<Tugas> = emptyList()
)

class NilaiViewModel(private val repo: KelasKitaRepository) : ViewModel() {
    private val _ui = MutableStateFlow(NilaiUiState())
    val ui: StateFlow<NilaiUiState> = _ui.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            val rekap = repo.rekapNilai()
            val tugas = repo.tugas()
            val error = rekap.exceptionOrNull() ?: tugas.exceptionOrNull()
            _ui.value = NilaiUiState(
                loading = false,
                error = if (rekap.isFailure && tugas.isFailure) error?.message else null,
                rekap = rekap.getOrNull(),
                tugas = tugas.getOrDefault(emptyList())
            )
        }
    }
}
