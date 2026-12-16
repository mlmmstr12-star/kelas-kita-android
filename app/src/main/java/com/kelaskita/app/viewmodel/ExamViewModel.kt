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

// Pengerjaan Ujian
data class ExamUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val detail: UjianDetail? = null,
    val currentIndex: Int = 0,
    val answers: Map<Int, String> = emptyMap(),
    val remainingSeconds: Int = 0,
    val submitting: Boolean = false,
    val result: HasilUjian? = null
)

class ExamViewModel(private val repo: KelasKitaRepository, savedState: SavedStateHandle) : ViewModel() {
    val ujianId: Int = checkNotNull(savedState.get<Int>("id"))
    val isCbt: Boolean = savedState.get<Boolean>("cbt") ?: false

    private val _ui = MutableStateFlow(ExamUiState())
    val ui: StateFlow<ExamUiState> = _ui.asStateFlow()
    private var timerJob: Job? = null

    init { load() }

    fun load() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            repo.ujianDetail(ujianId)
                .onSuccess { d ->
                    _ui.value = ExamUiState(loading = false, detail = d, remainingSeconds = d.ujian.durasiMenit * 60)
                    startTimer()
                }
                .onFailure { e -> _ui.update { it.copy(loading = false, error = e.message) } }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_ui.value.remainingSeconds > 0) {
                delay(1000)
                _ui.update { it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0)) }
            }
            submit() // waktu habis -> kumpulkan otomatis
        }
    }

    fun selectAnswer(soalId: Int, key: String) {
        if (_ui.value.result != null) return
        _ui.update { it.copy(answers = it.answers + (soalId to key)) }
    }

    fun goTo(index: Int) {
        val total = _ui.value.detail?.soal?.size ?: 0
        if (index in 0 until total) _ui.update { it.copy(currentIndex = index) }
    }

    fun submit() {
        val s = _ui.value
        if (s.submitting || s.result != null || s.detail == null) return
        viewModelScope.launch {
            _ui.update { it.copy(submitting = true, error = null) }
            repo.submitUjian(ujianId, s.answers)
                .onSuccess { r ->
                    timerJob?.cancel()
                    _ui.update { it.copy(submitting = false, result = r) }
                }
                .onFailure { e -> _ui.update { it.copy(submitting = false, error = e.message) } }
        }
    }
}

