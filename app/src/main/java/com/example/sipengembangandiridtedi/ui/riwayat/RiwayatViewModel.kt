package com.example.sipengembangandiridtedi.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RiwayatData(
    val profil: Profil,
    val riwayatList: List<Pengajuan>
)

class RiwayatViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<RiwayatData>>(UiState.Loading)
    val uiState: StateFlow<UiState<RiwayatData>> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resRiwayat = repository.getRiwayat()

            if (resProfil.isSuccess && resRiwayat.isSuccess) {
                _uiState.value = UiState.Success(
                    RiwayatData(
                        profil = resProfil.getOrThrow(),
                        riwayatList = resRiwayat.getOrThrow()
                    )
                )
            } else {
                _uiState.value = UiState.Error("Gagal memuat riwayat pengajuan")
            }
        }
    }
}
