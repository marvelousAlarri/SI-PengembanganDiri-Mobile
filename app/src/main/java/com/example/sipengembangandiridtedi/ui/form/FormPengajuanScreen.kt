package com.example.sipengembangandiridtedi.ui.form

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.data.remote.CategoryDto
import com.example.sipengembangandiridtedi.ui.components.AppDropdownField
import com.example.sipengembangandiridtedi.ui.components.AppTextField
import com.example.sipengembangandiridtedi.ui.components.AppTopBar
import com.example.sipengembangandiridtedi.ui.components.DtOutlineButton
import com.example.sipengembangandiridtedi.ui.components.PrimaryButton
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.ErrorRed
import com.example.sipengembangandiridtedi.util.inisial

enum class FormMode { BUAT, DRAF, EDIT }

data class FormInitialData(
    val categoryId: Int = 0,
    val kategoriNama: String = "",
    val nominal: Long = 0L,
    val deskripsi: String = "",
    val suratUri: String? = null,
    val buktiUris: List<String> = emptyList(),
)

data class FormSubmitPayload(
    val categoryId: Int,
    val kategoriNama: String,
    val nominal: Long,
    val deskripsi: String,
    val suratUri: Uri?,
    val buktiUris: List<Uri>,
)

@Composable
fun FormPengajuanScreen(
    mode: FormMode = FormMode.BUAT,
    profil: Profil,
    categories: List<CategoryDto> = emptyList(),
    initial: FormInitialData = FormInitialData(),
    loading: Boolean = false,
    errorMessage: String? = null,
    onClose: () -> Unit = {},
    onSaveDraft: (FormSubmitPayload) -> Unit = {},
    onSubmit: (FormSubmitPayload) -> Unit = {},
) {
    val context = LocalContext.current

    var selectedCategoryName by remember(initial, categories) {
        val byId = categories.firstOrNull { it.id == initial.categoryId }?.namaKategori
        mutableStateOf(byId ?: initial.kategoriNama)
    }
    var nominalText by remember(initial) {
        mutableStateOf(if (initial.nominal > 0) initial.nominal.toString() else "")
    }
    var deskripsi by remember(initial) { mutableStateOf(initial.deskripsi) }
    var suratUri by remember(initial) {
        mutableStateOf(initial.suratUri?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
    }
    val buktiUris = remember(initial) {
        mutableStateListOf<Uri>().apply {
            initial.buktiUris.filter { it.isNotBlank() }.forEach { add(Uri.parse(it)) }
        }
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val suratPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            suratUri = uri
            localError = null
        }
    }

    val buktiPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            if (!buktiUris.contains(uri)) buktiUris.add(uri)
        }
        if (uris.isNotEmpty()) localError = null
    }

    val title = when (mode) {
        FormMode.BUAT -> "Buat Pengajuan"
        FormMode.DRAF -> "Lanjutkan Draf"
        FormMode.EDIT -> "Perbaiki Pengajuan"
    }

    fun buildPayload(): FormSubmitPayload {
        val catId = categories.firstOrNull { it.namaKategori == selectedCategoryName }?.id ?: initial.categoryId
        val nominalVal = nominalText.filter { it.isDigit() }.toLongOrNull() ?: 0L
        return FormSubmitPayload(
            categoryId = catId,
            kategoriNama = selectedCategoryName,
            nominal = nominalVal,
            deskripsi = deskripsi.trim(),
            suratUri = suratUri,
            buktiUris = buktiUris.toList(),
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Dt.Bg)
    ) {
        AppTopBar(
            title = title,
            showBack = true,
            onBack = onClose,
            initials = profil.nama.inisial(),
        )

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Data Pengaju
            item {
                Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                    Text("1. Data Pengaju", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(profil.nama, color = Dt.TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(profil.prodi, color = Dt.TextMuted, fontSize = 12.sp)
                }
            }

            // Detail Pengembangan
            item {
                Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                    Text("2. Detail Pengembangan", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))

                    AppDropdownField(
                        label = "Jenis Pengembangan",
                        options = categories.map { it.namaKategori },
                        selected = selectedCategoryName,
                        onSelected = {
                            selectedCategoryName = it
                            localError = null
                        },
                    )

                    Spacer(Modifier.height(12.dp))

                    AppTextField(
                        label = "Nominal yang Diajukan (Rp)",
                        value = nominalText,
                        onValueChange = {
                            nominalText = it.filter { ch -> ch.isDigit() }
                            localError = null
                        },
                        placeholder = "Contoh: 2500000",
                        required = true,
                        keyboardType = KeyboardType.Number,
                    )

                    Spacer(Modifier.height(12.dp))

                    AppTextField(
                        label = "Deskripsi Singkat",
                        value = deskripsi,
                        onValueChange = {
                            deskripsi = it
                            localError = null
                        },
                        placeholder = "Jelaskan kegiatan pengembangan diri yang diikuti...",
                        required = true,
                    )
                }
            }

            // Dokumen Lampiran
            item {
                Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                    Text("3. Dokumen Pengajuan (PDF)", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    Text("Surat Pernyataan *", color = Dt.TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    if (suratUri != null) {
                        Row(
                            Modifier.fillMaxWidth().dtCard(10.dp, color = Dt.TealSoft, borderColor = Dt.TealBorder).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                ApiClient.getFileName(context, suratUri!!),
                                color = Dt.TextMain,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            DtOutlineButton("Hapus", onClick = { suratUri = null })
                        }
                    } else {
                        DtOutlineButton(
                            text = "Pilih File PDF Surat Pernyataan",
                            onClick = { suratPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text("Dokumen Bukti (minimal 1 PDF) *", color = Dt.TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    DtOutlineButton(
                        text = "Tambah File PDF Dokumen Bukti",
                        onClick = { buktiPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (buktiUris.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        buktiUris.forEachIndexed { idx, uri ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .dtCard(10.dp, color = Dt.BlueTint, borderColor = Dt.BlueBorder)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    ApiClient.getFileName(context, uri),
                                    color = Dt.TextMain,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                DtOutlineButton("Hapus", onClick = { buktiUris.removeAt(idx) })
                            }
                        }
                    }
                }
            }

            // Pesan Error
            val err = localError ?: errorMessage
            if (!err.isNullOrBlank()) {
                item {
                    Text(err, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }

            // Tombol Aksi
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = when {
                            loading -> "Mengirim..."
                            mode == FormMode.EDIT -> "Simpan Revisi"
                            else -> "Ajukan Sekarang"
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val p = buildPayload()
                            when {
                                p.categoryId <= 0 -> localError = "Pilih jenis pengembangan terlebih dahulu."
                                p.nominal <= 0 -> localError = "Isi nominal pengajuan yang valid."
                                p.deskripsi.isBlank() -> localError = "Isi deskripsi singkat kegiatan."
                                mode != FormMode.EDIT && p.suratUri == null -> localError = "Pilih file PDF Surat Pernyataan."
                                mode != FormMode.EDIT && p.buktiUris.isEmpty() -> localError = "Pilih minimal 1 file PDF Dokumen Bukti."
                                else -> {
                                    localError = null
                                    onSubmit(p)
                                }
                            }
                        }
                    )

                    if (mode != FormMode.EDIT) {
                        DtOutlineButton(
                            text = "Simpan ke Draf Lokal (Offline)",
                            onClick = {
                                val p = buildPayload()
                                if (p.kategoriNama.isBlank() && p.deskripsi.isBlank() && p.nominal <= 0L) {
                                    localError = "Isi minimal salah satu data sebelum menyimpan draf."
                                } else {
                                    localError = null
                                    onSaveDraft(p)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
