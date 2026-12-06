package com.example.sipengembangandiridtedi.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.StatusPengajuan
import com.example.sipengembangandiridtedi.data.remote.SubmissionDto
import com.example.sipengembangandiridtedi.ui.components.AppTopBar
import com.example.sipengembangandiridtedi.ui.components.DtDivider
import com.example.sipengembangandiridtedi.ui.components.PrimaryButton
import com.example.sipengembangandiridtedi.ui.components.StatusChip
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.DtIcons
import com.example.sipengembangandiridtedi.util.formatIsoTanggal
import com.example.sipengembangandiridtedi.util.inisial
import com.example.sipengembangandiridtedi.util.prodiLabel
import com.example.sipengembangandiridtedi.util.toRupiah
import kotlin.math.roundToLong

@Composable
fun DetailPengajuanScreen(
    submission: SubmissionDto?,
    profil: Profil,
    loading: Boolean = false,
    error: String? = null,
    notifCount: Int = 0,
    onBack: () -> Unit = {},
    onBell: () -> Unit = {},
    onAvatar: () -> Unit = {},
    onEdit: () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Dt.Bg)
    ) {
        AppTopBar(
            title = "Detail Pengajuan",
            showBack = true,
            onBack = onBack,
            notifCount = notifCount,
            initials = profil.nama.inisial(),
            onBell = onBell,
            onAvatar = onAvatar,
        )

        when {
            loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Dt.Blue)
                }
            }
            error != null -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(error, color = Dt.Red, fontSize = 14.sp)
                }
            }
            submission != null -> {
                val statusEnum = StatusPengajuan.fromApi(submission.status)
                val sudahDisetujui = submission.status in listOf("disetujui", "diajukan_ke_fakultas", "selesai")
                val nominalDisetujui = when {
                    submission.jumlahDisetujui != null -> submission.jumlahDisetujui.roundToLong()
                    sudahDisetujui -> submission.jumlahDana.roundToLong()
                    else -> null
                }
                val latestNote = submission.logs
                    .firstOrNull { it.statusBaru == submission.status && !it.catatanPenolakan.isNullOrBlank() }
                    ?.catatanPenolakan

                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header kartu
                    item {
                        Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = submission.category?.namaKategori ?: "Pengajuan Dana",
                                    color = Dt.TextMain,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusChip(statusEnum)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tanggal Pengajuan: ${formatIsoTanggal(submission.createdAt)}",
                                color = Dt.TextMuted,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(14.dp))
                            DtDivider()
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth()) {
                                Column(Modifier.weight(1f)) {
                                    Text("Nominal Diajukan", color = Dt.TextMuted, fontSize = 12.sp)
                                    Text(
                                        submission.jumlahDana.roundToLong().toRupiah(),
                                        color = Dt.TextMain,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("Nominal Disetujui", color = Dt.TextMuted, fontSize = 12.sp)
                                    Text(
                                        nominalDisetujui?.toRupiah() ?: "–",
                                        color = Dt.TealDark,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // Catatan revisi / penolakan
                    if ((submission.status == "revisi" || submission.status == "ditolak") && !latestNote.isNullOrBlank()) {
                        val isRevisi = submission.status == "revisi"
                        item {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .dtCard(
                                        16.dp,
                                        color = if (isRevisi) Color(0xFFFFF7ED) else Dt.RedSoft,
                                        borderColor = if (isRevisi) Color(0xFFFDBA74) else Dt.RedBorder,
                                    )
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = if (isRevisi) "Catatan Revisi" else "Alasan Penolakan",
                                    color = if (isRevisi) Color(0xFF9A3412) else Dt.Red,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(text = latestNote, color = Dt.TextMain, fontSize = 13.sp)
                            }
                        }
                    }

                    // Tombol Perbaiki jika status revisi
                    if (submission.status == "revisi") {
                        item {
                            PrimaryButton(
                                text = "Perbaiki Pengajuan (Revisi)",
                                onClick = onEdit,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Informasi Pengaju & Deskripsi
                    item {
                        Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                            Text("Informasi Pengajuan", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            DetailRow("Nama Pengaju", submission.user?.nama ?: profil.nama)
                            DetailRow("Program Studi", prodiLabel(submission.user?.prodi ?: profil.prodi))
                            DetailRow("Deskripsi Singkat", submission.tujuanPenggunaan.ifBlank { "-" })
                        }
                    }

                    // Dokumen Lampiran
                    item {
                        Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                            Text("Dokumen Lampiran", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            if (submission.attachments.isEmpty()) {
                                Text("Tidak ada dokumen lampiran.", color = Dt.TextMuted, fontSize = 13.sp)
                            } else {
                                submission.attachments.forEachIndexed { idx, att ->
                                    if (idx > 0) DtDivider(Modifier.padding(vertical = 8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Dt.BlueSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(DtIcons.File, null, tint = Dt.Blue, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(att.namaDokumen, color = Dt.TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "${att.jenisDokumen.uppercase()} · ${formatIsoTanggal(att.createdAt)}",
                                                color = Dt.TextMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Riwayat Tahapan (Audit Log)
                    item {
                        Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                            Text("Riwayat Tahapan", color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            if (submission.logs.isEmpty()) {
                                Text("Belum ada catatan tahapan.", color = Dt.TextMuted, fontSize = 13.sp)
                            } else {
                                submission.logs.forEachIndexed { idx, log ->
                                    if (idx > 0) Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(
                                            Modifier
                                                .padding(top = 4.dp)
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Dt.Blue)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                StatusPengajuan.fromApi(log.statusBaru).label,
                                                color = Dt.TextMain,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val oleh = log.actor?.nama?.let { "Oleh $it · " } ?: ""
                                            Text(
                                                "$oleh${formatIsoTanggal(log.createdAt)}",
                                                color = Dt.TextMuted,
                                                fontSize = 11.sp
                                            )
                                            if (!log.catatanPenolakan.isNullOrBlank()) {
                                                Text(
                                                    "Catatan: ${log.catatanPenolakan}",
                                                    color = Dt.Red,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(label, color = Dt.TextMuted, fontSize = 12.sp)
        Text(value, color = Dt.TextMain, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
