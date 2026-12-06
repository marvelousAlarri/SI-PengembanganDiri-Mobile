package com.example.sipengembangandiridtedi.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.DanaInfo
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BerandaData(
    val profil: Profil,
    val dana: DanaInfo,
    val pengajuanAktif: Int,
    val riwayatSingkat: List<Pengajuan>
)

class BerandaViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<BerandaData>>(UiState.Loading)
    val uiState: StateFlow<UiState<BerandaData>> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resDana = repository.getDanaInfo()
            val resRiwayat = repository.getRiwayat()

            if (resProfil.isSuccess && resDana.isSuccess && resRiwayat.isSuccess) {
                val profil = resProfil.getOrThrow()
                val dana = resDana.getOrThrow()
                val riwayat = resRiwayat.getOrThrow()
                val data = BerandaData(
                    profil = profil,
                    dana = dana,
                    pengajuanAktif = riwayat.count { it.status.label == "Diperiksa" || it.status.label == "Diajukan" },
                    riwayatSingkat = riwayat.take(3)
                )
                _uiState.value = UiState.Success(data)
            } else {
                val errorMsg = resProfil.exceptionOrNull()?.message
                    ?: resDana.exceptionOrNull()?.message
                    ?: resRiwayat.exceptionOrNull()?.message
                    ?: "Gagal memuat data beranda"
                _uiState.value = UiState.Error(errorMsg)
            }
        }
    }
}
