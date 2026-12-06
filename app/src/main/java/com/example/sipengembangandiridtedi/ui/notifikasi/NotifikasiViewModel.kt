package com.example.sipengembangandiridtedi.ui.notifikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.repository.FakePengajuanRepository
import com.example.sipengembangandiridtedi.data.repository.PengajuanRepository
import com.example.sipengembangandiridtedi.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotifikasiData(
    val profil: Profil,
    val list: List<Notifikasi>
)

class NotifikasiViewModel(
    private val repository: PengajuanRepository = FakePengajuanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<NotifikasiData>>(UiState.Loading)
    val uiState: StateFlow<UiState<NotifikasiData>> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val resProfil = repository.getProfil()
            val resNotif = repository.getNotifikasi()

            if (resProfil.isSuccess && resNotif.isSuccess) {
                _uiState.value = UiState.Success(
                    NotifikasiData(
                        profil = resProfil.getOrThrow(),
                        list = resNotif.getOrThrow()
                    )
                )
            } else {
                _uiState.value = UiState.Error("Gagal memuat notifikasi")
            }
        }
    }

    fun tandaiDibaca(id: Int? = null) {
        viewModelScope.launch {
            repository.tandaiNotifikasiDibaca(id)
            val resNotif = repository.getNotifikasi()
            if (resNotif.isSuccess) {
                val current = (_uiState.value as? UiState.Success)?.data
                if (current != null) {
                    _uiState.value = UiState.Success(current.copy(list = resNotif.getOrThrow()))
                }
            }
        }
    }
}
