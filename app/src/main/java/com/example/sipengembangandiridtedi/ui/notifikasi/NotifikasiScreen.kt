package com.example.sipengembangandiridtedi.ui.notifikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.Notifikasi
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.ui.components.AppTopBar
import com.example.sipengembangandiridtedi.ui.components.dtCard
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.DtIcons
import com.example.sipengembangandiridtedi.util.inisial

@Composable
fun NotifikasiScreen(
    daftar: List<Notifikasi> = emptyList(),
    profil: Profil,
    loading: Boolean = false,
    error: String? = null,
    onBack: () -> Unit = {},
    onAvatar: () -> Unit = {},
    onTandaiDibaca: (Int) -> Unit = {},
    onTandaiSemua: () -> Unit = {},
    onOpenPengajuan: (Int) -> Unit = {},
) {
    val belumDibaca = daftar.count { !it.dibaca }

    Column(
        Modifier
            .fillMaxSize()
            .background(Dt.Bg)
    ) {
        AppTopBar(
            title = "Notifikasi",
            showBack = true,
            onBack = onBack,
            notifCount = belumDibaca,
            initials = profil.nama.inisial(),
            onAvatar = onAvatar,
        )

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Dt.Blue)
            }
            error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(error, color = Dt.Red, fontSize = 14.sp)
            }
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Belum dibaca: $belumDibaca",
                            color = Dt.TextMain,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (belumDibaca > 0) {
                            Text(
                                "Tandai semua dibaca",
                                color = Dt.Blue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable(onClick = onTandaiSemua)
                            )
                        }
                    }
                }

                if (daftar.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().dtCard(16.dp).padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Belum ada notifikasi.", color = Dt.TextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(daftar, key = { it.id }) { n ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .dtCard(
                                    14.dp,
                                    color = if (n.dibaca) Dt.Surface else Dt.BlueTint,
                                    borderColor = if (n.dibaca) Dt.Border else Dt.BlueBorder,
                                )
                                .clickable {
                                    if (!n.dibaca) onTandaiDibaca(n.id)
                                    n.pengajuanId?.let(onOpenPengajuan)
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(Dt.BlueSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(DtIcons.Bell, null, tint = Dt.Blue, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n.judul, color = Dt.TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(n.pesan, color = Dt.TextMuted, fontSize = 13.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(n.waktu, color = Dt.TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
