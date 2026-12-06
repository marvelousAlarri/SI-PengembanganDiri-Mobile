package com.example.sipengembangandiridtedi.ui.common

/**
 * Representasi Tiga Keadaan UI: Memuat (Loading), Berhasil (Success), dan Gagal (Error).
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
