package com.example.sipengembangandiridtedi.ui.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sipengembangandiridtedi.data.DanaInfo
import com.example.sipengembangandiridtedi.data.FaqItem
import com.example.sipengembangandiridtedi.data.JenisKegiatan
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.Profil
import com.example.sipengembangandiridtedi.ui.beranda.BerandaScreen
import com.example.sipengembangandiridtedi.ui.components.AppBottomBar
import com.example.sipengembangandiridtedi.ui.components.FabBuatPengajuan
import com.example.sipengembangandiridtedi.ui.components.MainTab
import com.example.sipengembangandiridtedi.ui.components.ProfileBottomSheet
import com.example.sipengembangandiridtedi.ui.panduan.PanduanScreen
import com.example.sipengembangandiridtedi.ui.pengajuan.PengajuanScreen
import com.example.sipengembangandiridtedi.ui.riwayat.RiwayatScreen
import com.example.sipengembangandiridtedi.ui.theme.Dt

/**
 * Kerangka utama 4 tab pada HomeActivity (Beranda, Pengajuan/Draf Lokal, Riwayat, Panduan).
 * Layar Form, Detail, dan Notifikasi dibuka sebagai Activity terpisah via Intent.
 */
@Composable
fun MainShell(
    profil: Profil,
    dana: DanaInfo,
    pengajuanAktif: Int,
    ringkasan: List<Pengajuan>,
    riwayat: List<Pengajuan>,
    drafLokal: List<Pengajuan>,
    jenisKegiatan: List<JenisKegiatan>,
    faq: List<FaqItem>,
    notifCount: Int,
    loadingRiwayat: Boolean = false,
    errorRiwayat: String? = null,
    onBukaNotifikasi: () -> Unit,
    onBukaDetail: (Int) -> Unit,
    onBuatPengajuan: () -> Unit,
    onLanjutkanDraf: (Int) -> Unit,
    onHapusDraf: (Int) -> Unit,
    onLogout: () -> Unit,
) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var showProfile by remember { mutableStateOf(false) }

    val tabAktif = MainTab.entries.firstOrNull { it.route == route }

    fun goTab(t: MainTab) {
        nav.navigate(t.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Dt.Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AppBottomBar(selected = tabAktif, onSelect = { goTab(it) })
        },
        floatingActionButton = {
            if (tabAktif == MainTab.Beranda || tabAktif == MainTab.Pengajuan) {
                FabBuatPengajuan(onClick = onBuatPengajuan)
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = MainTab.Beranda.route,
            modifier = Modifier.padding(inner)
        ) {
            composable(MainTab.Beranda.route) {
                BerandaScreen(
                    profil = profil,
                    dana = dana,
                    ringkasan = ringkasan,
                    pengajuanAktif = pengajuanAktif,
                    notifCount = notifCount,
                    onBell = onBukaNotifikasi,
                    onAvatar = { showProfile = true },
                    onLihatSemua = { goTab(MainTab.Riwayat) },
                    onItemClick = onBukaDetail,
                )
            }
            composable(MainTab.Pengajuan.route) {
                PengajuanScreen(
                    profil = profil,
                    draf = drafLokal,
                    kategoriOptions = jenisKegiatan.map { it.nama },
                    notifCount = notifCount,
                    onBell = onBukaNotifikasi,
                    onAvatar = { showProfile = true },
                    onLanjutkanDraf = onLanjutkanDraf,
                    onHapusDraf = onHapusDraf,
                )
            }
            composable(MainTab.Riwayat.route) {
                RiwayatScreen(
                    profil = profil,
                    data = riwayat,
                    kategoriOptions = jenisKegiatan.map { it.nama },
                    loading = loadingRiwayat,
                    error = errorRiwayat,
                    notifCount = notifCount,
                    onBell = onBukaNotifikasi,
                    onAvatar = { showProfile = true },
                    onDetail = onBukaDetail,
                )
            }
            composable(MainTab.Panduan.route) {
                PanduanScreen(
                    profil = profil,
                    jenisKegiatan = jenisKegiatan,
                    faq = faq,
                    notifCount = notifCount,
                    onBell = onBukaNotifikasi,
                    onAvatar = { showProfile = true },
                )
            }
        }
    }

    if (showProfile) {
        ProfileBottomSheet(
            profil = profil,
            onDismiss = { showProfile = false },
            onLogout = {
                showProfile = false
                onLogout()
            }
        )
    }
}
