package com.example.sipengembangandiridtedi.ui.notifikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.NotifTipe
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.ui.components.AppTopBar
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.DtIcons
import com.example.sipengembangandiridtedi.util.inisial

/**
 * Layar Notifikasi. Stateless: daftar & aksi "tandai dibaca" dikelola pemanggil (MainShell)
 * supaya badge lonceng di semua layar ikut sinkron.
 */
@Composable
fun NotifikasiScreen(
    daftar: List<Notifikasi>,                    // TODO API: belum ada endpoint notifikasi
    profil: Profil = FakeData.profil,
    onBack: () -> Unit = {},
    onAvatar: () -> Unit = {},
    onTandaiDibaca: (Int) -> Unit = {},
    onTandaiSemua: () -> Unit = {},
    onOpenPengajuan: (Int) -> Unit = {}
) {
    var hanyaBelumDibaca by rememberSaveable { mutableStateOf(false) }

    val belumDibaca = daftar.count { !it.dibaca }
    val tampil = if (hanyaBelumDibaca) daftar.filter { !it.dibaca } else daftar
    val grup = tampil.groupBy { it.kelompok }          // urutan kelompok mengikuti urutan data

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Notifikasi",
            showBack = true,
            onBack = onBack,
            notifCount = belumDibaca,
            initials = profil.nama.inisial(),
            onAvatar = onAvatar
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Notifikasi", color = Dt.TextMain, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Lihat informasi terbaru terkait pengajuan dan dana pengembangan diri Anda.",
                        color = Dt.TextMuted,
                        fontSize = 14.sp
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterTab("Semua", daftar.size, selected = !hanyaBelumDibaca) { hanyaBelumDibaca = false }
                    FilterTab("Belum Dibaca", belumDibaca, selected = hanyaBelumDibaca) { hanyaBelumDibaca = true }
                }
            }
            item {
                Row(
                    Modifier.clickable(onClick = onTandaiSemua).padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(DtIcons.CheckCheck, null, tint = Dt.Blue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Tandai semua sudah dibaca",
                        color = Dt.Blue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (tampil.isEmpty()) {
                item {
                    Text(
                        "Tidak ada notifikasi.",
                        color = Dt.TextMuted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            grup.forEach { (nama, list) ->
                item(key = "header_$nama") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(nama, color = Dt.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("(${list.size})", color = Dt.TextMuted, fontSize = 15.sp)
                    }
                }
                items(list, key = { it.id }) { n ->
                    NotifCard(n) {
                        onTandaiDibaca(n.id)
                        n.pengajuanId?.let(onOpenPengajuan)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTab(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .clip(shape)
            .background(if (selected) Dt.Blue else Dt.Surface)
            .border(1.dp, if (selected) Dt.Blue else Dt.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (selected) Color.White else Dt.TextMain,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .defaultMinSize(minWidth = 20.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(if (selected) Color.White else Dt.Border),
            contentAlignment = Alignment.Center
        ) {
            Text(
                count.toString(),
                color = if (selected) Dt.Blue else Dt.TextMain,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NotifCard(n: Notifikasi, onClick: () -> Unit) {
    val (bg, fg, icon) = when (n.tipe) {
        NotifTipe.DIPERIKSA -> Triple(Dt.AmberSoft, Dt.AmberDark, DtIcons.Clock)
        NotifTipe.DISETUJUI -> Triple(Dt.TealSoft, Dt.TealDark, DtIcons.Check)
        NotifTipe.REVISI -> Triple(Dt.OrangeSoft, Dt.OrangeDark, DtIcons.TriangleAlert)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .dtCard(
                radius = 16.dp,
                color = if (n.dibaca) Dt.Surface else Dt.BlueSoft,
                borderColor = if (n.dibaca) Dt.Border else Dt.BlueBorder
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(n.judul, color = Dt.TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(n.pesan, color = Dt.TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
            Text(n.waktu, color = Dt.TextMuted, fontSize = 11.sp)
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun NotifikasiPreview() {
    val data = remember { mutableStateListOf<Notifikasi>().apply { addAll(FakeData.notifikasi) } }
    NotifikasiScreen(
        daftar = data,
        onTandaiDibaca = { id ->
            val i = data.indexOfFirst { it.id == id }
            if (i >= 0) data[i] = data[i].copy(dibaca = true)
        },
        onTandaiSemua = {
            data.indices.forEach { data[it] = data[it].copy(dibaca = true) }
        }
    )
}
