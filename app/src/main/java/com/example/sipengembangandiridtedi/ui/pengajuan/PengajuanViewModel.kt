package com.example.sipengembangandiridtedi.ui.pengajuan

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

data class PengajuanData(
    val profil: Profil,
    val dana: DanaInfo,
    val drafList: List<Pengajuan>
)

class PengajuanViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PengajuanData>>(UiState.Loading)
    val uiState: StateFlow<UiState<PengajuanData>> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resDana = repository.getDanaInfo()
            val resDraf = repository.getDraf()

            if (resProfil.isSuccess && resDana.isSuccess && resDraf.isSuccess) {
                _uiState.value = UiState.Success(
                    PengajuanData(
                        profil = resProfil.getOrThrow(),
                        dana = resDana.getOrThrow(),
                        drafList = resDraf.getOrThrow()
                    )
                )
            } else {
                _uiState.value = UiState.Error("Gagal memuat data pengajuan")
            }
        }
    }
}
