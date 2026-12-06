package com.example.sipengembangandiridtedi

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.local.DraftDbHelper
import com.example.sipengembangandiridtedi.data.local.SessionManager
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.data.remote.CategoryDto
import com.example.sipengembangandiridtedi.ui.form.FormInitialData
import com.example.sipengembangandiridtedi.ui.form.FormMode
import com.example.sipengembangandiridtedi.ui.form.FormPengajuanScreen
import com.example.sipengembangandiridtedi.ui.form.FormSubmitPayload
import com.example.sipengembangandiridtedi.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.math.roundToLong

/**
 * Activity 3 (Form Buat / Draf Lokal / Edit Revisi Pengajuan):
 * - Menyimpan & memperbarui draf ke SQLite internal (DraftDbHelper).
 * - Mengirim pengajuan baru atau revisi beserta berkas PDF ke REST API Laravel.
 */
class FormPengajuanActivity : ComponentActivity() {

    private lateinit var draftDb: DraftDbHelper
    private var mode: FormMode = FormMode.BUAT
    private var targetId: Int = -1

    private var categories by mutableStateOf<List<CategoryDto>>(emptyList())
    private var initialData by mutableStateOf(FormInitialData())
    private var loading by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        draftDb = DraftDbHelper(this)
        val session = SessionManager(this)
        val profil = session.getProfil() ?: Profil("Dosen", "-", "Dosen")

        mode = runCatching {
            FormMode.valueOf(intent.getStringExtra(EXTRA_MODE) ?: FormMode.BUAT.name)
        }.getOrDefault(FormMode.BUAT)
        targetId = intent.getIntExtra(EXTRA_ID, -1)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        muatDataAwal()

        setContent {
            AppTheme {
                FormPengajuanScreen(
                    mode = mode,
                    profil = profil,
                    categories = categories,
                    initial = initialData,
                    loading = loading,
                    errorMessage = errorMessage,
                    onClose = { finish() },
                    onSaveDraft = { payload -> simpanKeDrafLokal(payload) },
                    onSubmit = { payload -> kirimKeServer(payload) },
                )
            }
        }
    }

    private fun muatDataAwal() {
        val api = ApiClient.getService(this)

        lifecycleScope.launch {
            try {
                categories = api.categories().data
            } catch (_: Exception) {
                // Fallback agar tetap bisa memilih kategori dan menyimpan draf saat offline
                categories = FakeData.jenisKegiatan.mapIndexed { idx, j ->
                    CategoryDto(id = idx + 1, namaKategori = j.nama)
                }
            }

            if (mode == FormMode.DRAF && targetId > 0) {
                val draft = withContext(Dispatchers.IO) { draftDb.getDraftById(targetId) }
                if (draft != null) {
                    initialData = FormInitialData(
                        categoryId = draft.categoryId,
                        kategoriNama = draft.kategoriNama,
                        nominal = draft.nominal,
                        deskripsi = draft.deskripsi,
                        suratUri = draft.suratUri,
                        buktiUris = draft.buktiUris,
                    )
                }
            } else if (mode == FormMode.EDIT && targetId > 0) {
                try {
                    val sub = api.submissionDetail(targetId).data
                    initialData = FormInitialData(
                        categoryId = sub.categoryId,
                        kategoriNama = sub.category?.namaKategori.orEmpty(),
                        nominal = sub.jumlahDana.roundToLong(),
                        deskripsi = sub.tujuanPenggunaan,
                    )
                } catch (e: Exception) {
                    errorMessage = ApiClient.parseError(e)
                }
            }
        }
    }

    private fun simpanKeDrafLokal(payload: FormSubmitPayload) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val buktiList = payload.buktiUris.map { it.toString() }
                if (mode == FormMode.DRAF && targetId > 0) {
                    draftDb.updateDraft(
                        id = targetId,
                        categoryId = payload.categoryId,
                        kategoriNama = payload.kategoriNama,
                        nominal = payload.nominal,
                        deskripsi = payload.deskripsi,
                        suratUri = payload.suratUri?.toString(),
                        buktiUris = buktiList,
                    )
                } else {
                    draftDb.insertDraft(
                        categoryId = payload.categoryId,
                        kategoriNama = payload.kategoriNama,
                        nominal = payload.nominal,
                        deskripsi = payload.deskripsi,
                        suratUri = payload.suratUri?.toString(),
                        buktiUris = buktiList,
                    )
                }
            }
            Toast.makeText(
                this@FormPengajuanActivity,
                "Draf berhasil disimpan di penyimpanan internal.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }

    private fun kirimKeServer(payload: FormSubmitPayload) {
        loading = true
        errorMessage = null

        lifecycleScope.launch {
            try {
                val api = ApiClient.getService(this@FormPengajuanActivity)

                val namaParts = mutableListOf<MultipartBody.Part>()
                val fileParts = mutableListOf<MultipartBody.Part>()

                withContext(Dispatchers.IO) {
                    payload.suratUri?.let { uri ->
                        val part = ApiClient.uriToMultipart(this@FormPengajuanActivity, uri, "lampiran[]")
                        if (part != null) {
                            namaParts.add(MultipartBody.Part.createFormData("nama_dokumen[]", "Surat Pernyataan"))
                            fileParts.add(part)
                        }
                    }

                    payload.buktiUris.forEach { uri ->
                        val part = ApiClient.uriToMultipart(this@FormPengajuanActivity, uri, "lampiran[]")
                        if (part != null) {
                            val label = ApiClient.getFileName(this@FormPengajuanActivity, uri)
                            namaParts.add(MultipartBody.Part.createFormData("nama_dokumen[]", label))
                            fileParts.add(part)
                        }
                    }
                }

                if (mode == FormMode.EDIT && targetId > 0) {
                    api.updateSubmission(
                        id = targetId,
                        method = "PUT".toPlainPart(),
                        categoryId = payload.categoryId.toString().toPlainPart(),
                        jumlahDana = payload.nominal.toString().toPlainPart(),
                        tujuanPenggunaan = payload.deskripsi.toPlainPart(),
                        hapusSurat = (if (payload.suratUri != null) "1" else "0").toPlainPart(),
                        hapusBukti = emptyList(),
                        namaDokumen = namaParts,
                        lampiran = fileParts,
                    )
                    Toast.makeText(this@FormPengajuanActivity, "Revisi pengajuan berhasil dikirim.", Toast.LENGTH_SHORT).show()
                } else {
                    api.createSubmission(
                        categoryId = payload.categoryId.toString().toPlainPart(),
                        jumlahDana = payload.nominal.toString().toPlainPart(),
                        tujuanPenggunaan = payload.deskripsi.toPlainPart(),
                        namaDokumen = namaParts,
                        lampiran = fileParts,
                    )
                    // Jika dikirim dari draf lokal, hapus drafnya dari SQLite
                    if (mode == FormMode.DRAF && targetId > 0) {
                        withContext(Dispatchers.IO) { draftDb.deleteDraft(targetId) }
                    }
                    Toast.makeText(this@FormPengajuanActivity, "Pengajuan berhasil dikirim ke server.", Toast.LENGTH_SHORT).show()
                }

                finish()
            } catch (e: Exception) {
                errorMessage = ApiClient.parseError(e)
            } finally {
                loading = false
            }
        }
    }

    private fun String.toPlainPart(): RequestBody =
        toRequestBody("text/plain".toMediaTypeOrNull())

    companion object {
        private const val EXTRA_MODE = "extra_form_mode"
        private const val EXTRA_ID = "extra_form_id"

        fun newCreateIntent(context: Context) = Intent(context, FormPengajuanActivity::class.java).apply {
            putExtra(EXTRA_MODE, FormMode.BUAT.name)
        }

        fun newDraftIntent(context: Context, draftId: Int) = Intent(context, FormPengajuanActivity::class.java).apply {
            putExtra(EXTRA_MODE, FormMode.DRAF.name)
            putExtra(EXTRA_ID, draftId)
        }

        fun newEditIntent(context: Context, submissionId: Int) = Intent(context, FormPengajuanActivity::class.java).apply {
            putExtra(EXTRA_MODE, FormMode.EDIT.name)
            putExtra(EXTRA_ID, submissionId)
        }
    }
}
