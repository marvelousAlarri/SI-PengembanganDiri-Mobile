package com.example.sipengembangandiridtedi.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.DetailPengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailData(
    val profil: Profil,
    val detail: DetailPengajuan
)

class DetailPengajuanViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DetailData>>(UiState.Loading)
    val uiState: StateFlow<UiState<DetailData>> = _uiState.asStateFlow()

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resDetail = repository.getDetail(id)

            if (resProfil.isSuccess && resDetail.isSuccess) {
                _uiState.value = UiState.Success(
                    DetailData(
                        profil = resProfil.getOrThrow(),
                        detail = resDetail.getOrThrow()
                    )
                )
            } else {
                val errorMsg = resDetail.exceptionOrNull()?.message ?: "Gagal memuat detail pengajuan"
                _uiState.value = UiState.Error(errorMsg)
            }
        }
    }
}
