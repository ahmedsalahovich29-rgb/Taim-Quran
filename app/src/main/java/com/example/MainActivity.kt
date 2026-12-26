package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AudioMiniPlayer
import com.example.ui.screens.*
import com.example.ui.theme.TaimQuranTheme
import com.example.ui.viewmodel.MainViewModel

private data class BottomNavTab(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val prefs by vm.prefs.collectAsStateWithLifecycle()
            val isAr = prefs.language == "ar"

            TaimQuranTheme(
                themeMode = prefs.themeMode,
                accentPalette = prefs.accentPalette,
                fontScale = prefs.fontScale,
                isArabic = isAr
            ) {
                TaimQuranRoot(vm = vm, isAr = isAr)
            }
        }
    }
}

@Composable
private fun TaimQuranRoot(
    vm: MainViewModel,
    isAr: Boolean
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    val tabs = remember {
        listOf(
            BottomNavTab("home", "الرئيسية", "Home", Icons.Default.Home),
            BottomNavTab("quran", "القرآن", "Quran", Icons.AutoMirrored.Filled.MenuBook),
            BottomNavTab("adhkar", "الأذكار", "Adhkar", Icons.Default.AutoAwesome),
            BottomNavTab("tasbeeh", "المسبحة", "Tasbeeh", Icons.Default.TouchApp),
            BottomNavTab("more", "المزيد", "More", Icons.Default.GridView)
        )
    }
    val topRoutes = remember { tabs.map { it.route }.toSet() }

    fun navigateTo(route: String) {
        if (route == currentRoute) return
        if (route in topRoutes) {
            navController.navigate(route) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                AudioMiniPlayer(
                    state = audioState,
                    onTogglePlay = { vm.toggleAudioPlayPause() },
                    onToggleRepeat = { vm.toggleAudioRepeat() },
                    onCycleSpeed = { vm.cycleAudioSpeed() },
                    onStop = { vm.stopAudio() }
                )
                if (currentRoute in topRoutes) {
                    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = if (isAr) tab.labelAr else tab.labelEn
                                    )
                                },
                                label = { Text(if (isAr) tab.labelAr else tab.labelEn, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable("home") { HomeScreen(vm = vm, onNavigate = ::navigateTo) }
            composable("quran") { QuranScreen(vm = vm) }
            composable("adhkar") { AdhkarScreen(vm = vm) }
            composable("tasbeeh") { TasbeehScreen(vm = vm) }
            composable("more") { MoreHubScreen(vm = vm, onNavigate = ::navigateTo) }
            composable("prayer_times") {
                PrayerTimesScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onOpenAdhanSettings = { navigateTo("adhan_settings") }
                )
            }
            composable("adhan_settings") {
                AdhanSettingsScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("qibla") {
                QiblaScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("hijri") {
                HijriCalendarScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("ramadan") {
                RamadanScreen(vm = vm, onBack = { navController.popBackStack() }, onNavigate = ::navigateTo)
            }
            composable("hadith") {
                HadithScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("names") {
                AllahNamesScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("mosques") {
                MosquesScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("zakat_worship") {
                ZakatWorshipScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("education") {
                EducationScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("search") {
                GlobalSearchScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onOpenAdhan = { navigateTo("adhan_settings") },
                    onOpenPrayers = { navigateTo("prayer_times") }
                )
            }
        }
    }
}
