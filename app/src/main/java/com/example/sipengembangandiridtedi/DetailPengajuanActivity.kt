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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.local.SessionManager
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.data.remote.SubmissionDto
import com.example.sipengembangandiridtedi.ui.detail.DetailPengajuanScreen
import com.example.sipengembangandiridtedi.ui.theme.AppTheme
import kotlinx.coroutines.launch

/**
 * Activity 4 (Detail Pengajuan):
 * Mengambil detail pengajuan, dokumen lampiran, catatan revisi, dan log audit dari GET /api/submissions/{id}.
 */
class DetailPengajuanActivity : ComponentActivity() {

    private var submissionId: Int = -1
    private var submission by mutableStateOf<SubmissionDto?>(null)
    private var loading by mutableStateOf(true)
    private var error by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        submissionId = intent.getIntExtra(EXTRA_ID, -1)
        val profil = SessionManager(this).getProfil() ?: Profil("Dosen", "-", "Dosen")

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            AppTheme {
                DetailPengajuanScreen(
                    submission = submission,
                    profil = profil,
                    loading = loading,
                    error = error,
                    onBack = { finish() },
                    onBell = { startActivity(NotifikasiActivity.newIntent(this)) },
                    onEdit = {
                        if (submissionId > 0) {
                            startActivity(FormPengajuanActivity.newEditIntent(this, submissionId))
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (submissionId > 0) {
            muatDetail()
        } else {
            loading = false
            error = "ID pengajuan tidak valid."
        }
    }

    private fun muatDetail() {
        loading = submission == null
        error = null
        lifecycleScope.launch {
            try {
                submission = ApiClient.getService(this@DetailPengajuanActivity)
                    .submissionDetail(submissionId)
                    .data
            } catch (e: Exception) {
                error = ApiClient.parseError(e)
            } finally {
                loading = false
            }
        }
    }

    companion object {
        private const val EXTRA_ID = "extra_submission_id"

        fun newIntent(context: Context, submissionId: Int) =
            Intent(context, DetailPengajuanActivity::class.java).apply {
                putExtra(EXTRA_ID, submissionId)
            }
    }
}
