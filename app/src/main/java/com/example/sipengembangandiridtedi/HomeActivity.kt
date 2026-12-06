package com.example.sipengembangandiridtedi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.sipengembangandiridtedi.data.DanaInfo
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.FaqItem
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.StatusPengajuan
import com.example.sipengembangandiridtedi.data.local.DraftDbHelper
import com.example.sipengembangandiridtedi.data.local.SessionManager
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.ui.main.MainShell
import com.example.sipengembangandiridtedi.ui.theme.AppTheme
import com.example.sipengembangandiridtedi.util.formatIsoTanggal
import com.example.sipengembangandiridtedi.util.prodiLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

/**
 * Activity 2 (Halaman Utama Dosen):
 * Menampilkan 4 tab (Beranda, Pengajuan/Draf Lokal, Riwayat, Panduan).
 * Mengambil data eksternal dari REST API Laravel dan data draf lokal dari SQLite.
 */
class HomeActivity : ComponentActivity() {

    private lateinit var session: SessionManager
    private lateinit var draftDb: DraftDbHelper

    private var profil by mutableStateOf(Profil("Dosen", "-", "Dosen"))
    private var dana by mutableStateOf(DanaInfo(total = 0L, terpakai = 0L))
    private var pengajuanAktif by mutableIntStateOf(0)
    private var ringkasan by mutableStateOf<List<Pengajuan>>(emptyList())
    private var riwayat by mutableStateOf<List<Pengajuan>>(emptyList())
    private var drafLokal by mutableStateOf<List<Pengajuan>>(emptyList())
    private var jenisKegiatan by mutableStateOf(FakeData.jenisKegiatan)
    private var faq by mutableStateOf<List<FaqItem>>(emptyList())
    private var notifCount by mutableIntStateOf(0)
    private var loadingRiwayat by mutableStateOf(true)
    private var errorRiwayat by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        draftDb = DraftDbHelper(this)

        if (!session.isLoggedIn()) {
            kembaliKeLogin()
            return
        }

        session.getProfil()?.let { profil = it }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            AppTheme {
                MainShell(
                    profil = profil,
                    dana = dana,
                    pengajuanAktif = pengajuanAktif,
                    ringkasan = ringkasan,
                    riwayat = riwayat,
                    drafLokal = drafLokal,
                    jenisKegiatan = jenisKegiatan,
                    faq = faq,
                    notifCount = notifCount,
                    loadingRiwayat = loadingRiwayat,
                    errorRiwayat = errorRiwayat,
                    onBukaNotifikasi = {
                        startActivity(NotifikasiActivity.newIntent(this))
                    },
                    onBukaDetail = { id ->
                        startActivity(DetailPengajuanActivity.newIntent(this, id))
                    },
                    onBuatPengajuan = {
                        startActivity(FormPengajuanActivity.newCreateIntent(this))
                    },
                    onLanjutkanDraf = { draftId ->
                        startActivity(FormPengajuanActivity.newDraftIntent(this, draftId))
                    },
                    onHapusDraf = { draftId ->
                        hapusDrafLokal(draftId)
                    },
                    onLogout = { prosesLogout() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (session.isLoggedIn()) {
            muatDrafLokal()
            muatDataApi()
        }
    }

    private fun muatDrafLokal() {
        lifecycleScope.launch {
            val drafts = withContext(Dispatchers.IO) { draftDb.getAllDrafts() }
            drafLokal = drafts.map { it.toPengajuan() }
        }
    }

    private fun hapusDrafLokal(draftId: Int) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { draftDb.deleteDraft(draftId) }
            muatDrafLokal()
            Toast.makeText(this@HomeActivity, "Draf lokal dihapus.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun muatDataApi() {
        val api = ApiClient.getService(this)

        // 1. Profil terbaru (/api/me)
        lifecycleScope.launch {
            try {
                val me = api.me().user
                profil = Profil(
                    nama = me.nama,
                    prodi = prodiLabel(me.prodi),
                    role = "Dosen",
                )
            } catch (_: Exception) {
            }
        }

        // 2. Dashboard (/api/dashboard)
        lifecycleScope.launch {
            try {
                val d = api.dashboard().data
                dana = DanaInfo(
                    total = d.ringkasanDana.totalDanaTahunan.roundToLong(),
                    terpakai = d.ringkasanDana.danaTerpakai.roundToLong(),
                )
                pengajuanAktif = d.pengajuanAktif.jumlah
                ringkasan = d.ringkasanRiwayat.map { r ->
                    Pengajuan(
                        id = r.id,
                        judul = r.jenisKegiatan,
                        kategori = r.jenisKegiatan,
                        tanggal = r.tanggalPengajuan,
                        nominalDiajukan = r.nominalDiajukan.roundToLong(),
                        nominalDisetujui = null,
                        deskripsi = "",
                        status = StatusPengajuan.fromApi(r.statusKode),
                    )
                }
            } catch (_: Exception) {
            }
        }

        // 3. Riwayat pengajuan (/api/submissions)
        lifecycleScope.launch {
            loadingRiwayat = riwayat.isEmpty()
            errorRiwayat = null
            try {
                val res = api.submissions(page = 1)
                riwayat = res.data.data.map { s ->
                    val sudahDisetujui = s.status in listOf("disetujui", "diajukan_ke_fakultas", "selesai")
                    val disetujuiVal = when {
                        s.jumlahDisetujui != null -> s.jumlahDisetujui.roundToLong()
                        sudahDisetujui -> s.jumlahDana.roundToLong()
                        else -> null
                    }
                    val kat = s.category?.namaKategori ?: "Pengajuan Dana"
                    Pengajuan(
                        id = s.id,
                        judul = kat,
                        kategori = kat,
                        tanggal = formatIsoTanggal(s.createdAt),
                        nominalDiajukan = s.jumlahDana.roundToLong(),
                        nominalDisetujui = disetujuiVal,
                        deskripsi = s.tujuanPenggunaan,
                        status = StatusPengajuan.fromApi(s.status),
                    )
                }
            } catch (e: Exception) {
                errorRiwayat = ApiClient.parseError(e)
            } finally {
                loadingRiwayat = false
            }
        }

        // 4. Kategori (/api/categories) & FAQ (/api/faqs)
        lifecycleScope.launch {
            try {
                val cats = api.categories().data
                if (cats.isNotEmpty()) {
                    jenisKegiatan = cats.map { c ->
                        val ref = FakeData.jenisKegiatan.firstOrNull {
                            it.nama.equals(c.namaKategori, ignoreCase = true)
                        }
                        JenisKegiatan(
                            nama = c.namaKategori,
                            deskripsi = ref?.deskripsi ?: "Program pengembangan diri dosen DTEDI.",
                            dokumen = ref?.dokumen ?: listOf("Surat Tugas", "Informasi Biaya", "Bukti Pembayaran"),
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }

        lifecycleScope.launch {
            try {
                faq = api.faqs().data.map { FaqItem(tanya = it.pertanyaan, jawab = it.jawaban) }
            } catch (_: Exception) {
            }
        }

        // 5. Jumlah notifikasi belum dibaca (/api/notifications)
        lifecycleScope.launch {
            try {
                notifCount = api.notifications(page = 1).unreadCount
            } catch (_: Exception) {
            }
        }
    }

    private fun prosesLogout() {
        lifecycleScope.launch {
            try {
                ApiClient.getService(this@HomeActivity).logout()
            } catch (_: Exception) {
            }
            session.clear()
            kembaliKeLogin()
        }
    }

    private fun kembaliKeLogin() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
