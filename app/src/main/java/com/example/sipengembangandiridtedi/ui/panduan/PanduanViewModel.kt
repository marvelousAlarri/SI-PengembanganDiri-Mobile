package com.example.sipengembangandiridtedi.ui.panduan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.FaqItem
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PanduanData(
    val profil: Profil,
    val jenisKegiatan: List<JenisKegiatan>,
    val faq: List<FaqItem>
)

class PanduanViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PanduanData>>(UiState.Loading)
    val uiState: StateFlow<UiState<PanduanData>> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resJenis = repository.getJenisKegiatan()
            val resFaq = repository.getFaq()

            if (resProfil.isSuccess && resJenis.isSuccess && resFaq.isSuccess) {
                _uiState.value = UiState.Success(
                    PanduanData(
                        profil = resProfil.getOrThrow(),
                        jenisKegiatan = resJenis.getOrThrow(),
                        faq = resFaq.getOrThrow()
                    )
                )
            } else {
                _uiState.value = UiState.Error("Gagal memuat panduan dan FAQ")
            }
        }
    }
}
