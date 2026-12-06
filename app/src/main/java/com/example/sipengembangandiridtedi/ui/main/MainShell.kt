package com.example.sipengembangandiridtedi.ui.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sipengembangandiridtedi.data.FakeData
import com.example.sipengembangandiridtedi.ui.beranda.BerandaScreen
import com.example.sipengembangandiridtedi.ui.beranda.BerandaViewModel
import com.example.sipengembangandiridtedi.ui.common.UiState
import com.example.sipengembangandiridtedi.ui.components.AppBottomBar
import com.example.sipengembangandiridtedi.ui.components.ErrorView
import com.example.sipengembangandiridtedi.ui.components.FabBuatPengajuan
import com.example.sipengembangandiridtedi.ui.components.LoadingView
import com.example.sipengembangandiridtedi.ui.components.MainTab
import com.example.sipengembangandiridtedi.ui.components.ProfileBottomSheet
import com.example.sipengembangandiridtedi.ui.detail.DetailPengajuanScreen
import com.example.sipengembangandiridtedi.ui.detail.DetailPengajuanViewModel
import com.example.sipengembangandiridtedi.ui.form.FormMode
import com.example.sipengembangandiridtedi.ui.form.FormPengajuanScreen
import com.example.sipengembangandiridtedi.ui.form.FormPengajuanViewModel
import com.example.sipengembangandiridtedi.ui.notifikasi.NotifikasiScreen
import com.example.sipengembangandiridtedi.ui.notifikasi.NotifikasiViewModel
import com.example.sipengembangandiridtedi.ui.panduan.PanduanScreen
import com.example.sipengembangandiridtedi.ui.panduan.PanduanViewModel
import com.example.sipengembangandiridtedi.ui.pengajuan.PengajuanScreen
import com.example.sipengembangandiridtedi.ui.pengajuan.PengajuanViewModel
import com.example.sipengembangandiridtedi.ui.riwayat.RiwayatScreen
import com.example.sipengembangandiridtedi.ui.riwayat.RiwayatViewModel
import com.example.sipengembangandiridtedi.ui.theme.Dt

/** Rute tambahan di dalam MainShell (di luar 4 tab). */
private object ShellRoute {
    const val Notifikasi = "notifikasi"
    const val Detail = "detail/{id}"
    const val FormBuat = "form/buat"
    const val FormDraf = "form/draf/{id}"
    const val FormEdit = "form/edit/{id}"

    fun detail(id: Int) = "detail/$id"
    fun formDraf(id: Int) = "form/draf/$id"
    fun formEdit(id: Int) = "form/edit/$id"
}

/**
 * Kerangka halaman dosen: 4 tab (Beranda, Pengajuan, Riwayat, Panduan) + bottom bar + FAB,
 * ditambah layar Notifikasi, Detail Pengajuan, dan Form (Buat / Draf / Edit).
 * Menggunakan ViewModel per layar dengan tiga keadaan: Loading, Success, Error.
 * Menggunakan collectAsStateWithLifecycle untuk mengamati StateFlow dengan aman.
 */
@Composable
fun MainShell(onLogout: () -> Unit) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var showProfile by remember { mutableStateOf(false) }

    // Observe Shared Notifikasi ViewModel so badge lonceng stays in sync
    val notifViewModel: NotifikasiViewModel = viewModel()
    val notifState by notifViewModel.uiState.collectAsStateWithLifecycle()
    val notifikasiDaftar = (notifState as? UiState.Success)?.data?.list ?: emptyList()
    val notifCount = notifikasiDaftar.count { !it.dibaca }

    val tabAktif = MainTab.entries.firstOrNull { it.route == route }
    val tabSorot = tabAktif ?: if (route == ShellRoute.Detail) MainTab.Riwayat else null
    val tampilkanBottomBar = route?.startsWith("form") != true

    fun goTab(t: MainTab) {
        nav.navigate(t.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun bukaNotifikasi() = nav.navigate(ShellRoute.Notifikasi) { launchSingleTop = true }
    fun bukaDetail(id: Int) = nav.navigate(ShellRoute.detail(id))

    Scaffold(
        containerColor = Dt.Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (tampilkanBottomBar) AppBottomBar(selected = tabSorot, onSelect = { goTab(it) })
        },
        floatingActionButton = {
            if (tabAktif == MainTab.Beranda || tabAktif == MainTab.Pengajuan) {
                FabBuatPengajuan(onClick = { nav.navigate(ShellRoute.FormBuat) })
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = MainTab.Beranda.route,
            modifier = Modifier.padding(inner)
        ) {
            /* ------------------------------ 4 tab ------------------------------ */
            composable(MainTab.Beranda.route) {
                val vm: BerandaViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        BerandaScreen(
                            profil = s.data.profil,
                            dana = s.data.dana,
                            ringkasan = s.data.riwayatSingkat,
                            pengajuanAktif = s.data.pengajuanAktif,
                            notifCount = notifCount,
                            onBell = { bukaNotifikasi() },
                            onAvatar = { showProfile = true },
                            onLihatSemua = { goTab(MainTab.Riwayat) },
                            onItemClick = { bukaDetail(it) }
                        )
                    }
                }
            }
            composable(MainTab.Pengajuan.route) {
                val vm: PengajuanViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        PengajuanScreen(
                            profil = s.data.profil,
                            notifCount = notifCount,
                            onBell = { bukaNotifikasi() },
                            onAvatar = { showProfile = true },
                            onLanjutkanDraf = { nav.navigate(ShellRoute.formDraf(it)) }
                        )
                    }
                }
            }
            composable(MainTab.Riwayat.route) {
                val vm: RiwayatViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        RiwayatScreen(
                            profil = s.data.profil,
                            data = s.data.riwayatList,
                            notifCount = notifCount,
                            onBell = { bukaNotifikasi() },
                            onAvatar = { showProfile = true },
                            onDetail = { bukaDetail(it) }
                        )
                    }
                }
            }
            composable(MainTab.Panduan.route) {
                val vm: PanduanViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        PanduanScreen(
                            profil = s.data.profil,
                            jenisKegiatan = s.data.jenisKegiatan,
                            faq = s.data.faq,
                            notifCount = notifCount,
                            onBell = { bukaNotifikasi() },
                            onAvatar = { showProfile = true }
                        )
                    }
                }
            }

            /* --------------------------- layar tambahan --------------------------- */
            composable(ShellRoute.Notifikasi) {
                val state by notifViewModel.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { notifViewModel.loadData() })
                    is UiState.Success -> {
                        NotifikasiScreen(
                            daftar = s.data.list,
                            profil = s.data.profil,
                            onBack = { nav.popBackStack() },
                            onAvatar = { showProfile = true },
                            onTandaiDibaca = { id -> notifViewModel.tandaiDibaca(id) },
                            onTandaiSemua = { notifViewModel.tandaiDibaca(null) },
                            onOpenPengajuan = { bukaDetail(it) }
                        )
                    }
                }
            }

            composable(
                ShellRoute.Detail,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { e ->
                val id = e.arguments?.getInt("id") ?: -1
                val vm: DetailPengajuanViewModel = viewModel()
                LaunchedEffect(id) { vm.loadDetail(id) }

                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadDetail(id) })
                    is UiState.Success -> {
                        DetailPengajuanScreen(
                            detail = s.data.detail,
                            profil = s.data.profil,
                            notifCount = notifCount,
                            onBack = { nav.popBackStack() },
                            onBell = { bukaNotifikasi() },
                            onAvatar = { showProfile = true },
                            onEdit = { nav.navigate(ShellRoute.formEdit(id)) }
                        )
                    }
                }
            }

            composable(ShellRoute.FormBuat) {
                val vm: FormPengajuanViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        FormPengajuanScreen(
                            mode = FormMode.BUAT,
                            profil = s.data.profil,
                            onClose = { nav.popBackStack() },
                            onSubmit = { goTab(MainTab.Riwayat) }
                        )
                    }
                }
            }

            composable(
                ShellRoute.FormDraf,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { e ->
                val id = e.arguments?.getInt("id") ?: -1
                val vm: FormPengajuanViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        FormPengajuanScreen(
                            mode = FormMode.DRAF,
                            profil = s.data.profil,
                            awal = FakeData.draf.firstOrNull { it.id == id },
                            onClose = { nav.popBackStack() },
                            onSubmit = { goTab(MainTab.Riwayat) }
                        )
                    }
                }
            }

            composable(
                ShellRoute.FormEdit,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { e ->
                val id = e.arguments?.getInt("id") ?: -1
                val vm: FormPengajuanViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                when (val s = state) {
                    is UiState.Loading -> LoadingView()
                    is UiState.Error -> ErrorView(message = s.message, onRetry = { vm.loadData() })
                    is UiState.Success -> {
                        FormPengajuanScreen(
                            mode = FormMode.EDIT,
                            profil = s.data.profil,
                            awal = FakeData.riwayat.firstOrNull { it.id == id },
                            onClose = { nav.popBackStack() },
                            onSubmit = { goTab(MainTab.Riwayat) }
                        )
                    }
                }
            }
        }
    }

    val profilDua = (notifState as? UiState.Success)?.data?.profil ?: FakeData.profil
    if (showProfile) {
        ProfileBottomSheet(
            profil = profilDua,
            onDismiss = { showProfile = false },
            onLogout = {
                showProfile = false
                onLogout()
            }
        )
    }
}
