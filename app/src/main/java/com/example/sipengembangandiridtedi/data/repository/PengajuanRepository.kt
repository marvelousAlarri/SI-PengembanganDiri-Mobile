package com.example.sipengembangandiridtedi.data.repository

import com.example.sipengembangandiridtedi.data.DanaInfo
import com.example.sipengembangandiridtedi.data.DetailPengajuan
import com.example.sipengembangandiridtedi.data.FaqItem
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil

/**
 * Interface Repository untuk pengajuan dana pengembangan diri.
 * Lapisan ini mengisolasi UI dari sumber data (FakeData / REST API Retrofit).
 */
interface PengajuanRepository {
    suspend fun getProfil(): Result<Profil>
    suspend fun getDanaInfo(): Result<DanaInfo>
    suspend fun getRiwayat(): Result<List<Pengajuan>>
    suspend fun getDraf(): Result<List<Pengajuan>>
    suspend fun getDetail(id: Int): Result<DetailPengajuan>
    suspend fun getJenisKegiatan(): Result<List<JenisKegiatan>>
    suspend fun getFaq(): Result<List<FaqItem>>
    suspend fun getNotifikasi(): Result<List<Notifikasi>>
    suspend fun tandaiNotifikasiDibaca(id: Int? = null): Result<Unit>
    suspend fun kirimPengajuan(kategori: String, nominal: Long, deskripsi: String): Result<Pengajuan>
}
