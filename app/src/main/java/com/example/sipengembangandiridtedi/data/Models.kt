package com.example.sipengembangandiridtedi.data

enum class StatusPengajuan(val label: String) {
    DIPERIKSA("Diperiksa"),
    REVISI("Revisi"),
    DISETUJUI("Disetujui"),
    DIAJUKAN("Diajukan"),
    SELESAI("Selesai"),
    DITOLAK("Ditolak");

    companion object {
        /** Mapper status dari API backend. */
        fun fromApi(v: String?): StatusPengajuan = when (v) {
            "ditinjau_sekretaris", "ditinjau_kepala_departemen" -> DIPERIKSA
            "revisi" -> REVISI
            "disetujui" -> DISETUJUI
            "diajukan_ke_fakultas" -> DIAJUKAN
            "selesai" -> SELESAI
            "ditolak" -> DITOLAK
            else -> DIPERIKSA
        }
    }
}

data class Profil(val nama: String, val prodi: String, val role: String)

data class DanaInfo(val total: Long, val terpakai: Long) {
    val sisa: Long get() = total - terpakai
    val persenTerpakai: Int get() = if (total == 0L) 0 else ((terpakai * 100) / total).toInt()
    val persenSisa: Int get() = 100 - persenTerpakai
}

data class Pengajuan(
    val id: Int,
    val judul: String,
    val kategori: String,
    val tanggal: String,            // contoh: "12 September 2026"
    val nominalDiajukan: Long,
    val nominalDisetujui: Long?,
    val deskripsi: String,
    val status: StatusPengajuan
) {
    /** "12 September 2026" -> "12 Sep 2026" */
    val tanggalSingkat: String
        get() {
            val p = tanggal.split(" ")
            return if (p.size == 3) "${p[0]} ${p[1].take(3)} ${p[2]}" else tanggal
        }
}

data class JenisKegiatan(
    val nama: String,
    val deskripsi: String,
    val dokumen: List<String>
)

data class FaqItem(val tanya: String, val jawab: String)

/* ------------------------- Notifikasi ------------------------- */

enum class NotifTipe { DIPERIKSA, DISETUJUI, REVISI }

data class Notifikasi(
    val id: Int,
    val judul: String,
    val pesan: String,
    val waktu: String,              // contoh: "10 Sep 2026, 09:24"
    val kelompok: String,           // "Hari Ini" / "Kemarin"
    val tipe: NotifTipe,
    val dibaca: Boolean,
    val pengajuanId: Int? = null    // untuk membuka Detail Pengajuan saat kartu ditekan
)

/* ------------------------ Detail Pengajuan ------------------------ */

/** Kondisi satu tahap pada timeline "Tahapan Pengajuan". */
enum class TahapStatus {
    SELESAI,    // centang hijau
    PROSES,     // jam kuning (sedang diperiksa)
    REVISI,     // segitiga oranye
    DITOLAK,    // lingkaran seru merah
    TERKUNCI,   // gembok abu-abu, "Belum diproses"
    DIAJUKAN    // ikon unggah biru (pencairan dana diajukan ke Sekolah Vokasi)
}

data class Tahap(
    val judul: String,
    val waktu: String?,             // "12 Sep 2026 10:24"; null bila belum diproses
    val oleh: String?,              // nama pelaksana; null bila tidak ada
    val status: TahapStatus
)

enum class BannerTipe { INFO, PERINGATAN, GAGAL }

data class BannerInfo(val teks: String, val tipe: BannerTipe)

data class DetailPengajuan(
    val pengajuan: Pengajuan,
    val status: StatusPengajuan,
    val labelStatus: String,        // teks chip, mis. "Diperiksa oleh Sekretaris"
    val tahapan: List<Tahap>,
    val banner: BannerInfo
)

/** 7 varian tampilan Detail Pengajuan sesuai mockup. */
enum class DetailVarian(val labelStatus: String, val status: StatusPengajuan) {
    SEKRETARIS("Diperiksa oleh Sekretaris", StatusPengajuan.DIPERIKSA),
    REVISI("Revisi", StatusPengajuan.REVISI),
    KADEP("Diperiksa oleh Kadep", StatusPengajuan.DIPERIKSA),
    DISETUJUI("Disetujui", StatusPengajuan.DISETUJUI),
    DIAJUKAN("Diajukan", StatusPengajuan.DIAJUKAN),
    DITOLAK("Ditolak", StatusPengajuan.DITOLAK),
    SELESAI("Selesai", StatusPengajuan.SELESAI)
}

/** Data dummy sesuai mockup. TODO API: ganti dengan repository yang memanggil REST API. */
object FakeData {
    val profil = Profil(nama = "Ahmad Subakti", prodi = "Teknologi Rekayasa Perangkat Lunak", role = "Dosen")
    val dana = DanaInfo(total = 10_000_000, terpakai = 4_000_000)
    const val pengajuanAktif = 4
    val notifBelumDibaca: Int get() = notifikasi.count { !it.dibaca }

    /** TODO API: belum ada endpoint notifikasi di backend. */
    val notifikasi = listOf(
        Notifikasi(1, "Pengajuan sedang diperiksa", "Pengajuan Program Sertifikasi Kompetensi Anda sedang diperiksa oleh Sekretaris DTEDI.", "10 Sep 2026, 09:24", "Hari Ini", NotifTipe.DIPERIKSA, dibaca = false, pengajuanId = 1),
        Notifikasi(2, "Pengajuan disetujui Ketua Departemen", "Pengajuan Program Sertifikasi Kompetensi Anda sedang ditinjau oleh Sekretaris DTEDI.", "10 Sep 2026, 09:24", "Hari Ini", NotifTipe.DISETUJUI, dibaca = true, pengajuanId = 2),
        Notifikasi(3, "Pengajuan perlu diperbaiki", "Pengajuan Program Sertifikasi Kompetensi membutuhkan perbaikan pada bagian dokumen pendukung.", "10 Sep 2026, 09:24", "Hari Ini", NotifTipe.REVISI, dibaca = true, pengajuanId = 3),
        Notifikasi(4, "Pengajuan disetujui Ketua Departemen", "Pengajuan Program Sertifikasi Kompetensi Anda sudah disetujui oleh Ketua Departemen.", "10 Sep 2026, 09:24", "Kemarin", NotifTipe.DISETUJUI, dibaca = false, pengajuanId = 2),
        Notifikasi(5, "Pengajuan sedang diperiksa", "Pengajuan Program Sertifikasi Kompetensi Anda sedang diperiksa oleh Sekretaris DTEDI.", "10 Sep 2026, 09:24", "Kemarin", NotifTipe.DIPERIKSA, dibaca = true, pengajuanId = 1)
    )

    /** Daftar dokumen bukti. TODO API: seharusnya tergantung jenis pengembangan yang dipilih. */
    val dokumenBukti = listOf("Surat/undangan kegiatan", "Bukti Pendaftaran", "Rincian biaya/estimasi biaya")

    private val dokumenUmum = listOf(
        "Surat Tugas",
        "Brosur / informasi biaya yang dipublikasikan oleh penyelenggaraan kegiatan",
        "Kwitansi dari penyelenggara"
    )
    private const val deskUmum = "Program sertifikasi kompetensi yang sesuai dengan bidang keahlian pengusul."

    val jenisKegiatan = listOf(
        "Program sertifikasi profesi keinsinyuran",
        "Program sertifikasi kompetensi",
        "Keanggotaan organisasi profesi",
        "Tes kemampuan bahasa Inggris TOEFL iBT/IELTS/TOEIC",
        "Pembelian perangkat lunak atau tools sesuai bidang",
        "Program pembelajaran daring jarak jauh atau MOOC",
        "Pembelian buku elektronik sesuai bidang",
        "Program kunjungan ke mitra/industri",
        "Program keikutsertaan kegiatan konferensi/seminar"
    ).map { JenisKegiatan(it, deskUmum, dokumenUmum) }

    val riwayat = listOf(
        Pengajuan(1, "Program Sertifikasi Kompetensi", "Program sertifikasi kompetensi", "12 September 2026", 2_500_000, null, "Program Sertifikasi Kompetensi adalah ajang yang...", StatusPengajuan.DIPERIKSA),
        Pengajuan(2, "Program pembelajaran jarak jauh atau MOOC", "Program pembelajaran daring jarak jauh atau MOOC", "12 September 2026", 2_500_000, 2_000_000, "Pembelajaran daring jarak jauh...", StatusPengajuan.DISETUJUI),
        Pengajuan(3, "Program Sertifikasi Kompetensi", "Program sertifikasi kompetensi", "12 September 2026", 2_500_000, null, "Program Sertifikasi Kompetensi adalah ajang yang...", StatusPengajuan.DIAJUKAN),
        Pengajuan(4, "Program pembelajaran jarak jauh atau MOOC", "Program pembelajaran daring jarak jauh atau MOOC", "12 September 2026", 2_500_000, null, "Pembelajaran daring jarak jauh...", StatusPengajuan.DITOLAK)
    )

    val draf = List(4) {
        Pengajuan(100 + it, "Program Sertifikasi Kompetensi", "Program sertifikasi kompetensi", "12 September 2026", 2_500_000, null, "Program Sertifikasi Kompetensi adalah ajang yang...", StatusPengajuan.DIPERIKSA)
    }

    val faq = List(8) {
        FaqItem(
            "Siapa yang dapat mengajukan dana bantuan pengembangan diri?",
            "Bantuan diberikan kepada dosen Departemen Teknik Elektro dan Informatika, Sekolah Vokasi, Universitas Gadjah Mada yang berstatus aktif."
        )
    }

    /* ------------------------ Detail Pengajuan ------------------------ */

    private const val NAMA_KADEP = "Ir. Isnan Nur Rifa'i, S.Si., M.Eng., Ph.D"

    private val judulTahap = listOf(
        "Pengajuan dibuat",
        "Pemeriksaan Sekretaris",
        "Persetujuan Ketua Departemen",
        "Pemeriksaan Keuangan",
        "Pencairan Dana"
    )
    private val waktuTahap = listOf(
        "12 Sep 2026 10:24",
        "12 Sep 2026 14:32",
        "13 Sep 2026 12:45",
        "16 Sep 2026 10:02",
        "17 Sep 2026 07:49"
    )

    /** id pengajuan -> varian detail. TODO API: ganti dengan GET /api/submissions/{id} + mapper status. */
    private val varianById = mapOf(
        1 to DetailVarian.SEKRETARIS,
        2 to DetailVarian.DISETUJUI,
        3 to DetailVarian.DIAJUKAN,
        4 to DetailVarian.DITOLAK
    )

    private fun posisiTahap(v: DetailVarian): List<TahapStatus> = when (v) {
        DetailVarian.SEKRETARIS -> listOf(TahapStatus.SELESAI, TahapStatus.PROSES, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI)
        DetailVarian.REVISI -> listOf(TahapStatus.SELESAI, TahapStatus.REVISI, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI)
        DetailVarian.KADEP -> listOf(TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.PROSES, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI)
        DetailVarian.DISETUJUI -> listOf(TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.PROSES, TahapStatus.TERKUNCI)
        DetailVarian.DIAJUKAN -> listOf(TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.DIAJUKAN)
        DetailVarian.DITOLAK -> listOf(TahapStatus.SELESAI, TahapStatus.SELESAI, TahapStatus.DITOLAK, TahapStatus.TERKUNCI, TahapStatus.TERKUNCI)
        DetailVarian.SELESAI -> List(5) { TahapStatus.SELESAI }
    }

    private fun bannerUntuk(v: DetailVarian): BannerInfo = when (v) {
        DetailVarian.SEKRETARIS -> BannerInfo("Pengajuan ini masih dalam pemeriksaan Sekretaris. Anda tidak dapat mengedit data pengajuan kecuali terdapat revisi.", BannerTipe.INFO)
        DetailVarian.REVISI -> BannerInfo("Terdapat beberapa bagian yang perlu diperbaiki pada pengajuan ini. Silakan lihat bagian yang direvisi.", BannerTipe.PERINGATAN)
        DetailVarian.KADEP -> BannerInfo("Pengajuan ini masih dalam pemeriksaan Ketua Departemen. Anda tidak dapat mengedit data pengajuan kecuali terdapat revisi.", BannerTipe.INFO)
        DetailVarian.DISETUJUI -> BannerInfo("Pengajuan ini masih dalam pemeriksaan Keuangan. Anda tidak dapat mengedit data pengajuan kecuali terdapat revisi.", BannerTipe.INFO)
        DetailVarian.DIAJUKAN -> BannerInfo("Pengajuan ini diajukan ke Sekolah Vokasi. Anda tidak dapat mengedit data pengajuan kecuali terdapat revisi.", BannerTipe.INFO)
        DetailVarian.DITOLAK -> BannerInfo("Pengajuan ditolak oleh Ketua Departemen. Alasan penolakan dapat dilihat pada deskripsi.", BannerTipe.GAGAL)
        DetailVarian.SELESAI -> BannerInfo("Dana telah cair dari Sekolah Vokasi. Anda tidak dapat mengedit data pengajuan kecuali terdapat revisi.", BannerTipe.INFO)
    }

    /** Detail pengajuan [id]; [varian] opsional untuk memaksa tampilan tertentu (mis. di Preview). */
    fun detail(id: Int, varian: DetailVarian? = null): DetailPengajuan? {
        val p = (riwayat + draf).firstOrNull { it.id == id } ?: return null
        val v = varian ?: varianById[id] ?: DetailVarian.SEKRETARIS
        val tahapan = posisiTahap(v).mapIndexed { i, st ->
            val terkunci = st == TahapStatus.TERKUNCI
            Tahap(
                judul = judulTahap[i],
                waktu = if (terkunci) null else waktuTahap[i],
                oleh = when {
                    terkunci -> null
                    i == 0 -> profil.nama
                    i == 4 -> null
                    else -> NAMA_KADEP
                },
                status = st
            )
        }
        return DetailPengajuan(p, v.status, v.labelStatus, tahapan, bannerUntuk(v))
    }
}
