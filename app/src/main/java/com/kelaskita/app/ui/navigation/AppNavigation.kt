package com.kelaskita.app.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kelaskita.app.R
import com.kelaskita.app.ui.screens.ExamScreen
import com.kelaskita.app.ui.screens.HomeScreen
import com.kelaskita.app.ui.screens.JadwalScreen
import com.kelaskita.app.ui.screens.LoginScreen
import com.kelaskita.app.ui.screens.ModulScreen
import com.kelaskita.app.ui.screens.NilaiScreen
import com.kelaskita.app.ui.screens.ProfileScreen
import com.kelaskita.app.ui.screens.TugasScreen
import com.kelaskita.app.ui.screens.UjianListScreen
import com.kelaskita.app.ui.theme.Blue50
import com.kelaskita.app.ui.theme.Blue700
import com.kelaskita.app.ui.theme.Blue900
import com.kelaskita.app.viewmodel.AppViewModelProvider
import com.kelaskita.app.viewmodel.AuthViewModel

object Routes {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val JADWAL = "jadwal"
    const val MODUL = "modul"
    const val TUGAS = "tugas"
    const val NILAI = "nilai"
    const val UJIAN = "ujian/{tipe}"
    const val EXAM = "exam/{id}/{cbt}"

    fun ujian(tipe: String) = "ujian/$tipe"
    fun exam(id: Int, cbt: Boolean) = "exam/$id/$cbt"
}

/** Root navigasi: Splash -> Login -> Aplikasi utama, mengikuti status token sesi. */
@Composable
fun AppNavigation() {
    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val loggedIn by authViewModel.isLoggedIn.collectAsState()

    when (loggedIn) {
        null -> SplashContent()
        false -> LoginScreen(viewModel = authViewModel)
        true -> MainNavHost(onLogout = authViewModel::logout)
    }
}

@Composable
private fun SplashContent() {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Blue900, Blue700))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painterResource(R.drawable.logo_mentah), contentDescription = null,
                modifier = Modifier.size(110.dp).clip(CircleShape).background(Color.White).padding(10.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("Kelas Kita", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
private fun MainNavHost(onLogout: () -> Unit) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBottomBar = route == Routes.HOME || route == Routes.PROFILE

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White, tonalElevation = 6.dp) {
                    listOf(
                        Triple(Routes.HOME, "Beranda", Icons.Filled.Home),
                        Triple(Routes.PROFILE, "Profil", Icons.Filled.Person)
                    ).forEach { (dest, label, icon) ->
                        NavigationBarItem(
                            selected = route == dest,
                            onClick = {
                                nav.navigate(dest) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Blue700,
                                selectedTextColor = Blue700,
                                indicatorColor = Blue50
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenJadwal = { nav.navigate(Routes.JADWAL) },
                    onOpenModul = { nav.navigate(Routes.MODUL) },
                    onOpenUjianHarian = { nav.navigate(Routes.ujian("harian")) },
                    onOpenTugas = { nav.navigate(Routes.TUGAS) },
                    onOpenCbt = { nav.navigate(Routes.ujian("cbt")) }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(onOpenNilai = { nav.navigate(Routes.NILAI) }, onLogout = onLogout)
            }
            composable(Routes.JADWAL) { JadwalScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.MODUL) { ModulScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.TUGAS) { TugasScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.NILAI) { NilaiScreen(onBack = { nav.popBackStack() }) }
            composable(
                Routes.UJIAN,
                arguments = listOf(navArgument("tipe") { type = NavType.StringType })
            ) {
                UjianListScreen(
                    onBack = { nav.popBackStack() },
                    onStart = { id, cbt -> nav.navigate(Routes.exam(id, cbt)) }
                )
            }
            composable(
                Routes.EXAM,
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType },
                    navArgument("cbt") { type = NavType.BoolType }
                )
            ) {
                ExamScreen(onFinish = { nav.popBackStack() })
            }
        }
    }
}
