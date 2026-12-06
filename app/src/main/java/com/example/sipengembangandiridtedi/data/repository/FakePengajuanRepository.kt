package com.example.sipengembangandiridtedi.data.repository

import com.example.sipengembangandiridtedi.data.DanaInfo
import com.example.sipengembangandiridtedi.data.DetailPengajuan
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.FaqItem
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.StatusPengajuan
import kotlinx.coroutines.delay

/**
 * Singleton repository dummy.
 * Menggunakan `object` (singleton) agar state in-memory (seperti status dibaca pada notifikasi)
 * tetap sinkron dan konsisten di seluruh layar dan ViewModel.
 */
object FakePengajuanRepository : PengajuanRepository {

    // Mutable list in-memory untuk notifikasi
    // TODO API: belum ada endpoint notifikasi di backend
    private val notifikasiList = FakeData.notifikasi.toMutableList()

    override suspend fun getProfil(): Result<Profil> {
        delay(300)
        return Result.success(FakeData.profil)
    }

    override suspend fun getDanaInfo(): Result<DanaInfo> {
        delay(300)
        return Result.success(FakeData.dana)
    }

    override suspend fun getRiwayat(): Result<List<Pengajuan>> {
        delay(400)
        return Result.success(FakeData.riwayat)
    }

    override suspend fun getDraf(): Result<List<Pengajuan>> {
        // TODO API: belum ada endpoint draf di backend
        delay(300)
        return Result.success(FakeData.draf)
    }

    override suspend fun getDetail(id: Int): Result<DetailPengajuan> {
        delay(400)
        val detail = FakeData.detail(id)
        return if (detail != null) {
            Result.success(detail)
        } else {
            Result.failure(NoSuchElementException("Pengajuan tidak ditemukan"))
        }
    }

    override suspend fun getJenisKegiatan(): Result<List<JenisKegiatan>> {
        delay(300)
        return Result.success(FakeData.jenisKegiatan)
    }

    override suspend fun getFaq(): Result<List<FaqItem>> {
        // TODO API: belum ada endpoint FAQ di backend
        delay(300)
        return Result.success(FakeData.faq)
    }

    override suspend fun getNotifikasi(): Result<List<Notifikasi>> {
        // TODO API: belum ada endpoint notifikasi di backend
        delay(300)
        return Result.success(notifikasiList.toList())
    }

    override suspend fun tandaiNotifikasiDibaca(id: Int?): Result<Unit> {
        delay(150)
        if (id == null) {
            notifikasiList.indices.forEach { i ->
                notifikasiList[i] = notifikasiList[i].copy(dibaca = true)
            }
        } else {
            val idx = notifikasiList.indexOfFirst { it.id == id }
            if (idx >= 0) {
                notifikasiList[idx] = notifikasiList[idx].copy(dibaca = true)
            }
        }
        return Result.success(Unit)
    }

    override suspend fun kirimPengajuan(
        kategori: String,
        nominal: Long,
        deskripsi: String
    ): Result<Pengajuan> {
        delay(500)
        val baru = Pengajuan(
            id = (System.currentTimeMillis() % 10000).toInt(),
            judul = kategori,
            kategori = kategori,
            tanggal = "Hari Ini",
            nominalDiajukan = nominal,
            nominalDisetujui = null,
            deskripsi = deskripsi,
            status = StatusPengajuan.DIPERIKSA
        )
        return Result.success(baru)
    }
}
