package com.example.sipengembangandiridtedi.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.BannerInfo
import com.example.sipengembangandiridtedi.data.BannerTipe
import com.example.sipengembangandiridtedi.data.DetailPengajuan
import com.example.sipengembangandiridtedi.data.DetailVarian
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.data.StatusPengajuan
import com.example.sipengembangandiridtedi.data.Tahap
import com.example.sipengembangandiridtedi.data.TahapStatus
import com.example.sipengembangandiridtedi.ui.components.AppTopBar
import com.example.sipengembangandiridtedi.ui.components.DtDivider
import com.example.sipengembangandiridtedi.ui.components.PrimaryButton
import com.example.sipengembangandiridtedi.ui.components.StatusChip
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.DtIcons
import com.example.sipengembangandiridtedi.util.inisial
import com.example.sipengembangandiridtedi.util.toRupiah

@Composable
fun DetailPengajuanScreen(
    detail: DetailPengajuan,
    profil: Profil = FakeData.profil,
    notifCount: Int = FakeData.notifBelumDibaca,
    onBack: () -> Unit = {},
    onBell: () -> Unit = {},
    onAvatar: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    val p = detail.pengajuan

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Detail Pengajuan",
            showBack = true,
            onBack = onBack,
            notifCount = notifCount,
            initials = profil.nama.inisial(),
            onBell = onBell,
            onAvatar = onAvatar
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RingkasanCard(detail)

            SectionTitle("Tahapan Pengajuan")
            Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
                detail.tahapan.forEachIndexed { i, t ->
                    TahapRow(no = i + 1, tahap = t, isLast = i == detail.tahapan.lastIndex)
                }
                Spacer(Modifier.height(16.dp))
                Banner(detail.banner)
            }

            SectionTitle("Informasi Pengaju")
            Column(
                Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow("Nama Lengkap", profil.nama)
                InfoRow("Program Studi", profil.prodi)
                InfoRow("Jenis Pengembangan", p.kategori)
                InfoRow("Deskripsi Singkat", p.deskripsi)
            }

            // Pengajuan berstatus Revisi boleh diedit
            if (detail.status == StatusPengajuan.REVISI) {
                PrimaryButton("Edit Pengajuan", onClick = onEdit, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Dt.TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun RingkasanCard(detail: DetailPengajuan) {
    val p = detail.pengajuan
    Column(Modifier.fillMaxWidth().dtCard(16.dp).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Dt.Blue),
                contentAlignment = Alignment.Center
            ) {
                Icon(DtIcons.LayoutGrid, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                p.judul,
                color = Dt.TextMain,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        StatusChip(detail.status, label = detail.labelStatus)
        Spacer(Modifier.height(14.dp))
        DtDivider()
        Spacer(Modifier.height(14.dp))
        Text("Tanggal Pengajuan", color = Dt.TextMuted, fontSize = 12.sp)
        Text(p.tanggal, color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Row {
            Column(Modifier.weight(1f)) {
                Text("Nominal Diajukan", color = Dt.TextMuted, fontSize = 12.sp)
                Text(
                    p.nominalDiajukan.toRupiah(),
                    color = Dt.TextMain,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Nominal Disetujui", color = Dt.TextMuted, fontSize = 12.sp)
                Text(
                    p.nominalDisetujui?.toRupiah() ?: "–",
                    color = Dt.TextMain,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/** Satu baris timeline: lingkaran ikon + garis penghubung di kiri, teks di kanan. */
@Composable
private fun TahapRow(no: Int, tahap: Tahap, isLast: Boolean) {
    val (bg, fg, icon) = when (tahap.status) {
        TahapStatus.SELESAI -> Triple(Dt.TealSoft, Dt.TealDark, DtIcons.Check)
        TahapStatus.PROSES -> Triple(Dt.AmberSoft, Dt.AmberDark, DtIcons.Clock)
        TahapStatus.REVISI -> Triple(Dt.OrangeSoft, Dt.OrangeDark, DtIcons.TriangleAlert)
        TahapStatus.DITOLAK -> Triple(Color(0xFFFECACA), Dt.Red, DtIcons.CircleAlert)
        TahapStatus.TERKUNCI -> Triple(Dt.Locked, Dt.TextMuted, DtIcons.Lock)
        TahapStatus.DIAJUKAN -> Triple(Dt.BlueSoft, Dt.Blue, DtIcons.Upload)
    }

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(16.dp))
            }
            if (!isLast) {
                Box(
                    Modifier
                        .padding(vertical = 4.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(Dt.Border)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                "$no. ${tahap.judul}",
                color = Dt.TextMain,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (tahap.status == TahapStatus.TERKUNCI) {
                Text("Belum diproses", color = Dt.TextMuted, fontSize = 12.sp)
            } else {
                tahap.waktu?.let { Text(it, color = Dt.TextMuted, fontSize = 12.sp) }
                tahap.oleh?.let { Text("Oleh $it", color = Dt.TextMuted, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun Banner(info: BannerInfo) {
    val (bg, fg) = when (info.tipe) {
        BannerTipe.INFO -> Dt.BlueSoft to Dt.BlueDark
        BannerTipe.PERINGATAN -> Dt.OrangeBannerBg to Dt.OrangeBannerText
        BannerTipe.GAGAL -> Dt.RedSoft to Dt.RedBannerText
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(DtIcons.Info, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(info.teks, color = fg, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Dt.TextMuted, fontSize = 12.sp)
        Text(value, color = Dt.TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1100, name = "Diperiksa Sekretaris")
@Composable
private fun DetailSekretarisPreview() {
    FakeData.detail(1, DetailVarian.SEKRETARIS)?.let { DetailPengajuanScreen(it) }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1100, name = "Revisi")
@Composable
private fun DetailRevisiPreview() {
    FakeData.detail(1, DetailVarian.REVISI)?.let { DetailPengajuanScreen(it) }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1100, name = "Ditolak")
@Composable
private fun DetailDitolakPreview() {
    FakeData.detail(1, DetailVarian.DITOLAK)?.let { DetailPengajuanScreen(it) }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1100, name = "Selesai")
@Composable
private fun DetailSelesaiPreview() {
    FakeData.detail(1, DetailVarian.SELESAI)?.let { DetailPengajuanScreen(it) }
}
