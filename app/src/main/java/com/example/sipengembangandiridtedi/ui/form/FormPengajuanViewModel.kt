package com.example.sipengembangandiridtedi.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FormData(
    val profil: Profil,
    val jenisKegiatanList: List<JenisKegiatan>
)

/**
 * ViewModel khusus untuk proses pengiriman (submit) Form Pengajuan.
 * HANYA mengelola status proses pengiriman (Loading, Success, Error).
 * State isian form (jenis, nominal, deskripsi, berkas, step) tetap berada di FormPengajuanScreen.
 */
class FormPengajuanViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<FormData>>(UiState.Loading)
    val uiState: StateFlow<UiState<FormData>> = _uiState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<Pengajuan>?>(null)
    val submitState: StateFlow<UiState<Pengajuan>?> = _submitState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resJenis = repository.getJenisKegiatan()

            if (resProfil.isSuccess && resJenis.isSuccess) {
                _uiState.value = UiState.Success(
                    FormData(
                        profil = resProfil.getOrThrow(),
                        jenisKegiatanList = resJenis.getOrThrow()
                    )
                )
            } else {
                _uiState.value = UiState.Error("Gagal memuat data form")
            }
        }
    }

    fun submitForm(kategori: String, nominal: Long, deskripsi: String) {
        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val res = repository.kirimPengajuan(kategori, nominal, deskripsi)
            if (res.isSuccess) {
                _submitState.value = UiState.Success(res.getOrThrow())
            } else {
                _submitState.value = UiState.Error(res.exceptionOrNull()?.message ?: "Gagal mengirim pengajuan")
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = null
    }
}
