package com.example.sipengembangandiridtedi

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.sipengembangandiridtedi.data.NotifTipe
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.local.SessionManager
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.ui.notifikasi.NotifikasiScreen
import com.example.sipengembangandiridtedi.ui.theme.AppTheme
import kotlinx.coroutines.launch

/**
 * Activity 5 (Notifikasi):
 * Mengambil daftar notifikasi dari GET /api/notifications, menandai dibaca, dan membuka DetailPengajuanActivity.
 */
class NotifikasiActivity : ComponentActivity() {

    private val daftar = mutableStateListOf<Notifikasi>()
    private var loading by mutableStateOf(true)
    private var error by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val profil = SessionManager(this).getProfil() ?: Profil("Dosen", "-", "Dosen")

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            AppTheme {
                NotifikasiScreen(
                    daftar = daftar,
                    profil = profil,
                    loading = loading,
                    error = error,
                    onBack = { finish() },
                    onTandaiDibaca = { id -> tandaiDibaca(id) },
                    onTandaiSemua = { tandaiSemuaDibaca() },
                    onOpenPengajuan = { subId ->
                        startActivity(DetailPengajuanActivity.newIntent(this, subId))
                    },
                )
            }
        }

        muatNotifikasi()
    }

    private fun muatNotifikasi() {
        loading = true
        error = null
        lifecycleScope.launch {
            try {
                val res = ApiClient.getService(this@NotifikasiActivity).notifications(page = 1)
                daftar.clear()
                daftar.addAll(
                    res.data.data.map { n ->
                        val teks = "${n.judul} ${n.pesan}".lowercase()
                        val tipe = when {
                            "revisi" in teks || "perbaikan" in teks || "ditolak" in teks -> NotifTipe.REVISI
                            "disetujui" in teks || "dicairkan" in teks || "selesai" in teks -> NotifTipe.DISETUJUI
                            else -> NotifTipe.DIPERIKSA
                        }
                        Notifikasi(
                            id = n.id,
                            judul = n.judul,
                            pesan = n.pesan,
                            waktu = n.tanggal ?: n.waktuLalu ?: "",
                            kelompok = "Terbaru",
                            tipe = tipe,
                            dibaca = n.isRead,
                            pengajuanId = n.submissionId,
                        )
                    }
                )
            } catch (e: Exception) {
                error = ApiClient.parseError(e)
            } finally {
                loading = false
            }
        }
    }

    private fun tandaiDibaca(id: Int) {
        val idx = daftar.indexOfFirst { it.id == id }
        if (idx >= 0) daftar[idx] = daftar[idx].copy(dibaca = true)
        lifecycleScope.launch {
            try {
                ApiClient.getService(this@NotifikasiActivity).markNotificationRead(id)
            } catch (_: Exception) {
            }
        }
    }

    private fun tandaiSemuaDibaca() {
        daftar.indices.forEach { i ->
            if (!daftar[i].dibaca) daftar[i] = daftar[i].copy(dibaca = true)
        }
        lifecycleScope.launch {
            try {
                ApiClient.getService(this@NotifikasiActivity).markAllNotificationsRead()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        fun newIntent(context: Context) = Intent(context, NotifikasiActivity::class.java)
    }
}
