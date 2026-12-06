package com.example.sipengembangandiridtedi.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sipengembangandiridtedi.data.DetailPengajuan
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.data.Profil

@Composable
fun DetailPengajuanScreen(
    detail: DetailPengajuan = FakeData.detail(1)!!,
    profil: Profil = FakeData.profil,
    notifCount: Int = FakeData.notifBelumDibaca,
    onBack: () -> Unit = {},
    onBell: () -> Unit = {},
    onAvatar: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    Column(Modifier.fillMaxSize()) {
        Text("Detail Pengajuan Screen")
    }
}
