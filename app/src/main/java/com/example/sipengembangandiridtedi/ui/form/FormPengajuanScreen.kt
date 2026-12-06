package com.example.sipengembangandiridtedi.ui.form

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.ui.components.DtDivider
import com.example.sipengembangandiridtedi.ui.components.IconOutlineButton
import com.example.sipengembangandiridtedi.ui.components.PrimaryButton
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.DtIcons
import com.example.sipengembangandiridtedi.util.toRupiah
import java.util.Locale

enum class FormMode(val judul: String) {
    BUAT("Buat Pengajuan"),
    DRAF("Draf Pengajuan"),
    EDIT("Edit Pengajuan")
}

/** Berkas PDF yang dipilih. [uri] null untuk data dummy. TODO API: unggah ke backend. */
data class BerkasPdf(val nama: String, val ukuran: String, val uri: Uri? = null)

private const val MAX_DESKRIPSI = 100
private const val MAX_BYTES = 5L * 1024 * 1024
private const val TOTAL_LANGKAH = 2

/**
 * Form 2 langkah untuk Buat / Draf / Edit Pengajuan.
 * Langkah 1: data pengaju + detail pengembangan. Langkah 2: unggah dokumen.
 *
 * [awal] = data awal untuk mode DRAF dan EDIT.
 */
@Composable
fun FormPengajuanScreen(
    mode: FormMode,
    profil: Profil = FakeData.profil,
    awal: Pengajuan? = null,
    onClose: () -> Unit = {},
    onSubmit: () -> Unit = {},              // TODO API: POST /api/submissions
    onUnduhFormat: () -> Unit = {}          // TODO API: unduh template surat pernyataan
) {
    val key = "${mode.name}_${awal?.id}"

    var step by rememberSaveable(key) { mutableStateOf(1) }
    var jenis by rememberSaveable(key) { mutableStateOf(awal?.kategori.orEmpty()) }
    var nominal by rememberSaveable(key) { mutableStateOf(awal?.nominalDiajukan?.toString().orEmpty()) }
    var deskripsi by rememberSaveable(key) {
        mutableStateOf(awal?.deskripsi?.removeSuffix("...")?.take(MAX_DESKRIPSI).orEmpty())
    }

    // Mode EDIT: berkas yang sudah terunggah (dummy). TODO API: ambil dari server.
    var surat by remember(key) {
        mutableStateOf<BerkasPdf?>(
            if (mode == FormMode.EDIT) BerkasPdf("Surat_Pernyataan_Nama.pdf", "245 KB · PDF") else null
        )
    }
    val bukti = remember(key) {
        mutableStateListOf<BerkasPdf>().apply {
            if (mode == FormMode.EDIT) add(BerkasPdf("Bukti_Undangan Kegiatan_Nama.pdf", "245 KB · PDF"))
        }
    }

    var coba1 by remember { mutableStateOf(false) }
    var coba2 by remember { mutableStateOf(false) }
    var pesanFile by remember { mutableStateOf<String?>(null) }

    val pickSurat = rememberPdfPicker(
        onPicked = { surat = it; pesanFile = null },
        onError = { pesanFile = it }
    )
    val pickBukti = rememberPdfPicker(
        onPicked = { bukti.add(it); pesanFile = null },
        onError = { pesanFile = it }
    )

    BackHandler(enabled = step == 2) { step = 1 }

    val nominalLong = nominal.toLongOrNull() ?: 0L
    val valid1 = jenis.isNotEmpty() && nominalLong > 0 && deskripsi.isNotBlank()
    val valid2 = surat != null && bukti.isNotEmpty()

    val scroll = rememberScrollState()
    LaunchedEffect(step) { scroll.scrollTo(0) }

    Column(Modifier.fillMaxSize().background(Dt.Bg).imePadding()) {
        FormTopBar(title = mode.judul, step = step, total = TOTAL_LANGKAH, onClose = onClose)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (step == 1) {
                Text(
                    "Lengkapi data pengajuan dana bantuan pengembangan diri berikut.",
                    color = Dt.TextMuted,
                    fontSize = 14.sp
                )
                FormSection(1, "Data Pengaju") {
                    LockedField("Nama Lengkap", profil.nama)
                    LockedField("Program Studi", profil.prodi)
                }
                FormSection(2, "Detail Pengembangan") {
                    FormField(
                        "Jenis Pengembangan", required = true,
                        error = if (coba1 && jenis.isEmpty()) "Pilih jenis pengembangan." else null
                    ) {
                        FormDropdown(
                            value = jenis,
                            placeholder = "-- Pilih --",
                            options = FakeData.jenisKegiatan.map { it.nama },
                            onSelect = { jenis = it },
                            isError = coba1 && jenis.isEmpty()
                        )
                    }
                    FormField(
                        "Nominal Pengajuan", required = true,
                        error = if (coba1 && nominalLong <= 0) "Nominal harus lebih dari 0." else null
                    ) {
                        FormInput(
                            value = formatNominal(nominal),
                            onValueChange = { nominal = it.filter(Char::isDigit).take(10).trimStart('0') },
                            placeholder = "0",
                            prefix = "Rp",
                            keyboardType = KeyboardType.Number,
                            isError = coba1 && nominalLong <= 0
                        )
                    }
                    FormField(
                        "Deskripsi Singkat", required = true,
                        error = if (coba1 && deskripsi.isBlank()) "Deskripsi wajib diisi." else null
                    ) {
                        FormTextArea(
                            value = deskripsi,
                            onValueChange = { deskripsi = it.take(MAX_DESKRIPSI) },
                            placeholder = "Isi deskripsi singkat",
                            max = MAX_DESKRIPSI,
                            isError = coba1 && deskripsi.isBlank()
                        )
                    }
                }
            } else {
                Text(
                    "Unggah dokumen yang diperlukan untuk menyelesaikan pengajuan.",
                    color = Dt.TextMuted,
                    fontSize = 14.sp
                )
                FormSection(3, "Dokumen Pengajuan") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FormLabel("Surat Pernyataan", required = true)
                        Row(
                            Modifier.clickable(onClick = onUnduhFormat),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(DtIcons.Download, null, tint = Dt.Blue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Unduh format surat pernyataan",
                                color = Dt.Blue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val s = surat
                        if (s != null) {
                            FileCard(s, onHapus = { surat = null })
                        } else {
                            DropZone(onClick = pickSurat, isError = coba2)
                            if (coba2) ErrorText("Surat pernyataan wajib diunggah.")
                        }
                    }

                    DtDivider()

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FormLabel("Dokumen Bukti", required = true)
                        Text(
                            "Kebutuhan dokumen untuk ${jenis.ifEmpty { "jenis pengembangan yang dipilih" }}:",
                            color = Dt.TextMuted,
                            fontSize = 12.sp
                        )
                        FakeData.dokumenBukti.forEach { SyaratRow(it) }
                        DropZone(onClick = pickBukti, isError = coba2 && bukti.isEmpty())
                        bukti.forEachIndexed { i, b ->
                            FileCard(b, onHapus = { bukti.removeAt(i) })
                        }
                        if (coba2 && bukti.isEmpty()) ErrorText("Unggah minimal satu dokumen bukti.")
                    }

                    pesanFile?.let { ErrorText(it) }
                }
            }
        }

        // Bar tombol bawah
        Column(Modifier.fillMaxWidth().background(Dt.Surface)) {
            DtDivider()
            Row(
                Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step == 1) {
                    PrimaryButton(
                        text = "Selanjutnya",
                        onClick = {
                            coba1 = true
                            if (valid1) step = 2
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    KembaliButton(onClick = { step = 1 }, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Ajukan",
                        onClick = {
                            coba2 = true
                            if (valid2) onSubmit()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/* ----------------------------- Bagian layar ----------------------------- */

@Composable
private fun FormTopBar(title: String, step: Int, total: Int, onClose: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Dt.Surface)) {
        Row(
            Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(DtIcons.Close, "Tutup", tint = Dt.TextMain, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                title,
                color = Dt.TextMain,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$step/$total",
                color = Dt.Blue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Dt.BlueSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        // Progress: segmen biru = langkah yang sudah dicapai
        Row(Modifier.fillMaxWidth().height(3.dp)) {
            repeat(total) { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (i < step) Dt.Blue else Dt.Border)
                )
            }
        }
    }
}

@Composable
private fun FormSection(no: Int, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(Dt.Blue),
                contentAlignment = Alignment.Center
            ) {
                Text(no.toString(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(title, color = Dt.TextMain, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
        content()
    }
}

@Composable
private fun KembaliButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .height(52.dp)
            .clip(shape)
            .background(Dt.Surface)
            .border(1.dp, Dt.BlueBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text("Kembali", color = Dt.Blue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

/* ------------------------------ Kolom isian ------------------------------ */

@Composable
private fun FormLabel(text: String, required: Boolean) {
    Text(
        buildAnnotatedString {
            append(text)
            if (required) withStyle(SpanStyle(color = Dt.Red)) { append(" *") }
        },
        color = Dt.TextMain,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ErrorText(text: String) {
    Text(text, color = Dt.Red, fontSize = 11.sp)
}

@Composable
private fun FormField(
    label: String,
    required: Boolean,
    error: String? = null,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FormLabel(label, required)
        content()
        if (error != null) ErrorText(error)
    }
}

/** Kolom terkunci (abu-abu + gembok): Nama Lengkap & Program Studi. */
@Composable
private fun LockedField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FormLabel(label, required = false)
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFEEF1F5))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                value,
                color = Dt.TextMuted,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(DtIcons.Lock, null, tint = Dt.TextMuted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun FormInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 14.sp, color = Dt.TextMain),
        cursorBrush = SolidColor(Dt.Blue),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Dt.Surface)
            .border(1.dp, if (isError) Dt.Red else Dt.Border, shape),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (prefix != null) {
                    Text(prefix, color = Dt.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, color = Dt.TextMuted, fontSize = 14.sp)
                    inner()
                }
            }
        }
    )
}

/** Isian banyak baris dengan penghitung "0/100" di pojok kanan bawah. */
@Composable
private fun FormTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    max: Int,
    isError: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(fontSize = 14.sp, color = Dt.TextMain),
        cursorBrush = SolidColor(Dt.Blue),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Dt.Surface)
            .border(1.dp, if (isError) Dt.Red else Dt.Border, shape),
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .padding(14.dp)
            ) {
                Box(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    if (value.isEmpty()) Text(placeholder, color = Dt.TextMuted, fontSize = 14.sp)
                    inner()
                }
                Text(
                    "${value.length}/$max",
                    color = Dt.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    )
}

@Composable
private fun FormDropdown(
    value: String,
    placeholder: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    isError: Boolean = false
) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(Dt.Surface)
                .border(1.dp, if (isError) Dt.Red else Dt.Border, shape)
                .clickable { open = true }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                value.ifEmpty { placeholder },
                color = if (value.isEmpty()) Dt.TextMuted else Dt.TextMain,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(DtIcons.ChevronDown, null, tint = Dt.TextMain, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontSize = 13.sp) },
                    onClick = { onSelect(opt); open = false }
                )
            }
        }
    }
}

/* ------------------------------ Dokumen ------------------------------ */

@Composable
private fun SyaratRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(24.dp).clip(RoundedCornerShape(8.dp)).background(Dt.BlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(DtIcons.File, null, tint = Dt.Blue, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, color = Dt.TextMain, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/** Kotak unggah bergaris putus-putus. */
@Composable
private fun DropZone(onClick: () -> Unit, isError: Boolean = false) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .dashedBorder(if (isError) Dt.Red else Dt.BlueBorder, radius = 12.dp)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(Dt.BlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(DtIcons.CloudUpload, null, tint = Dt.Blue, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text("Pilih file", color = Dt.Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("atau drag & drop di sini", color = Dt.TextMuted, fontSize = 12.sp)
        Text("Format PDF : Maks 5 MB", color = Dt.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun FileCard(berkas: BerkasPdf, onHapus: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().dtCard(12.dp).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Dt.RedSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(DtIcons.File, null, tint = Dt.Red, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                berkas.nama,
                color = Dt.TextMain,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(berkas.ukuran, color = Dt.TextMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        IconOutlineButton(
            icon = DtIcons.Trash,
            contentDescription = "Hapus berkas",
            tint = Dt.Red,
            borderColor = Dt.RedBorder,
            background = Dt.RedSoft,
            onClick = onHapus
        )
    }
}

private fun Modifier.dashedBorder(color: Color, radius: Dp, strokeWidth: Dp = 1.dp): Modifier =
    drawBehind {
        val sw = strokeWidth.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(sw / 2, sw / 2),
            size = Size(size.width - sw, size.height - sw),
            cornerRadius = CornerRadius(radius.toPx()),
            style = Stroke(width = sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f))
        )
    }

/* ------------------------- Pemilih berkas PDF ------------------------- */

@Composable
private fun rememberPdfPicker(
    onPicked: (BerkasPdf) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val (nama, ukuran) = context.infoBerkas(uri)
            if (ukuran > MAX_BYTES) {
                onError("Ukuran file maksimal 5 MB.")
            } else {
                onPicked(BerkasPdf(nama, formatUkuran(ukuran), uri))
            }
        }
    }
    return { launcher.launch(arrayOf("application/pdf")) }
}

private fun Context.infoBerkas(uri: Uri): Pair<String, Long> {
    var nama = "berkas.pdf"
    var ukuran = 0L
    contentResolver.query(uri, null, null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val iNama = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val iUkuran = c.getColumnIndex(OpenableColumns.SIZE)
            if (iNama >= 0) nama = c.getString(iNama) ?: nama
            if (iUkuran >= 0 && !c.isNull(iUkuran)) ukuran = c.getLong(iUkuran)
        }
    }
    return nama to ukuran
}

private fun formatUkuran(bytes: Long): String = when {
    bytes <= 0 -> "PDF"
    bytes >= 1_048_576 ->
        String.format(Locale.forLanguageTag("id-ID"), "%.1f MB · PDF", bytes / 1_048_576.0)
    else -> "${maxOf(1L, bytes / 1024)} KB · PDF"
}

/** "2500000" -> "2.500.000" (tanpa awalan "Rp", karena "Rp" sudah jadi prefix kolom). */
private fun formatNominal(digits: String): String =
    digits.toLongOrNull()?.toRupiah()?.removePrefix("Rp").orEmpty()

/* -------------------------------- Preview -------------------------------- */

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Buat 1/2")
@Composable
private fun FormBuatPreview() {
    FormPengajuanScreen(mode = FormMode.BUAT)
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Draf 1/2")
@Composable
private fun FormDrafPreview() {
    FormPengajuanScreen(mode = FormMode.DRAF, awal = FakeData.draf.first())
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Edit 1/2")
@Composable
private fun FormEditPreview() {
    FormPengajuanScreen(mode = FormMode.EDIT, awal = FakeData.riwayat.first())
}
