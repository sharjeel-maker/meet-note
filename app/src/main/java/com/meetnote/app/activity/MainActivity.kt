package com.meetnote.app.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.meetnote.app.MeetNoteApp
import com.meetnote.app.audio.RecorderService
import com.meetnote.app.data.entity.CustomWordEntity
import com.meetnote.app.packmanager.PackManager
import com.meetnote.app.sharing.ShareManager
import com.meetnote.app.ui.navigation.NavRoutes
import com.meetnote.app.ui.screens.ExtrasScreen
import com.meetnote.app.ui.screens.HomeScreen
import com.meetnote.app.ui.screens.LibraryScreen
import com.meetnote.app.ui.screens.MeetingDetailScreen
import com.meetnote.app.ui.screens.OnboardingScreen
import com.meetnote.app.ui.screens.RecordingScreen
import com.meetnote.app.ui.screens.SettingsScreen
import com.meetnote.app.ui.screens.TestScreen
import com.meetnote.app.ui.theme.MeetNoteTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: false
        if (audioGranted) {
            startRecordingService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as MeetNoteApp
        val meetingRepo = app.meetingRepository
        val vocabRepo = app.vocabularyRepository
        val packManager = PackManager(this)

        setContent {
            MeetNoteTheme {
                val navController = rememberNavController()
                val coroutineScope = rememberCoroutineScope()

                var currentRoute by remember { mutableStateOf(NavRoutes.HOME) }
                val isRecording by RecorderService.isRecordingFlow.collectAsState()
                val liveSegments by RecorderService.liveSegmentsFlow.collectAsState()
                val inputLevel by RecorderService.audioLevelFlow.collectAsState()

                val recentMeetings by meetingRepo.getAllMeetings().collectAsState(initial = emptyList())
                val customWords by vocabRepo.getAllWords().collectAsState(initial = emptyList())

                val prefs = getSharedPreferences("meetnote_prefs", MODE_PRIVATE)
                val onboardingCompleted = prefs.getBoolean("onboarding_done", false)

                val startDestination = if (!onboardingCompleted) NavRoutes.ONBOARDING else NavRoutes.HOME

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute in listOf(NavRoutes.HOME, NavRoutes.LIBRARY, NavRoutes.SETTINGS)) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == NavRoutes.HOME,
                                    onClick = {
                                        currentRoute = NavRoutes.HOME
                                        navController.navigate(NavRoutes.HOME)
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == NavRoutes.LIBRARY,
                                    onClick = {
                                        currentRoute = NavRoutes.LIBRARY
                                        navController.navigate(NavRoutes.LIBRARY)
                                    },
                                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Library") },
                                    label = { Text("Library") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == NavRoutes.SETTINGS,
                                    onClick = {
                                        currentRoute = NavRoutes.SETTINGS
                                        navController.navigate(NavRoutes.SETTINGS)
                                    },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(NavRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onGetStarted = {
                                    prefs.edit().putBoolean("onboarding_done", true).apply()
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(NavRoutes.HOME) {
                            HomeScreen(
                                isRecording = isRecording,
                                recentMeetings = recentMeetings,
                                onStartRecord = {
                                    if (isRecording) {
                                        stopRecordingService()
                                    } else {
                                        checkAndRequestPermissions()
                                        navController.navigate(NavRoutes.RECORDING)
                                    }
                                },
                                onMeetingClick = { meetingId ->
                                    navController.navigate(NavRoutes.meetingDetail(meetingId))
                                }
                            )
                        }

                        composable(NavRoutes.RECORDING) {
                            RecordingScreen(
                                inputLevel = inputLevel,
                                liveSegments = liveSegments,
                                onPause = {
                                    val intent = Intent(this@MainActivity, RecorderService::class.java).apply {
                                        action = RecorderService.ACTION_PAUSE
                                    }
                                    startService(intent)
                                },
                                onResume = {
                                    val intent = Intent(this@MainActivity, RecorderService::class.java).apply {
                                        action = RecorderService.ACTION_RESUME
                                    }
                                    startService(intent)
                                },
                                onStop = {
                                    stopRecordingService()
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onBookmark = {
                                    // Add bookmark timestamp
                                }
                            )
                        }

                        composable(NavRoutes.LIBRARY) {
                            var searchMeetings by remember { mutableStateOf<List<com.meetnote.app.data.entity.MeetingEntity>?>(null) }
                            
                            LibraryScreen(
                                meetings = searchMeetings ?: recentMeetings,
                                onSearch = { query ->
                                    if (query.isBlank()) {
                                        searchMeetings = null
                                    } else {
                                        coroutineScope.launch {
                                            searchMeetings = meetingRepo.searchMeetings(query)
                                        }
                                    }
                                },
                                onMeetingClick = { meetingId ->
                                    navController.navigate(NavRoutes.meetingDetail(meetingId))
                                }
                            )
                        }

                        composable(NavRoutes.SETTINGS) {
                            SettingsScreen(
                                customWords = customWords,
                                onAddWord = { word ->
                                    coroutineScope.launch {
                                        vocabRepo.addWord(CustomWordEntity(word = word))
                                    }
                                },
                                onDeleteWord = { wordEntity ->
                                    coroutineScope.launch {
                                        vocabRepo.deleteWord(wordEntity)
                                    }
                                },
                                onOpenExtras = {
                                    navController.navigate(NavRoutes.EXTRAS)
                                },
                                onOpenTestScreen = {
                                    navController.navigate(NavRoutes.TEST)
                                }
                            )
                        }

                        composable(NavRoutes.EXTRAS) {
                            val downloadProgress by packManager.downloadProgressFlow.collectAsState()
                            ExtrasScreen(
                                packs = packManager.getAvailablePacks(),
                                downloadProgress = downloadProgress,
                                onBack = { navController.popBackStack() },
                                onDownloadPack = { pack ->
                                    packManager.downloadPack(pack) { /* progress */ }
                                },
                                onDeletePack = { pack ->
                                    packManager.deletePack(pack)
                                }
                            )
                        }

                        composable(NavRoutes.TEST) {
                            TestScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(NavRoutes.MEETING_DETAIL) { backStackEntry ->
                            val meetingId = backStackEntry.arguments?.getString("meetingId") ?: ""
                            var meetingState by remember { mutableStateOf<com.meetnote.app.data.entity.MeetingEntity?>(null) }
                            var segmentsState by remember { mutableStateOf<List<com.meetnote.app.data.entity.SegmentEntity>>(emptyList()) }

                            androidx.compose.runtime.LaunchedEffect(meetingId) {
                                meetingState = meetingRepo.getMeetingById(meetingId)
                                segmentsState = meetingRepo.getSegmentsForMeeting(meetingId)
                            }

                            meetingState?.let { meeting ->
                                MeetingDetailScreen(
                                    meeting = meeting,
                                    segments = segmentsState,
                                    onBack = { navController.popBackStack() },
                                    onShareText = {
                                        ShareManager.shareAsPlainText(this@MainActivity, meeting, segmentsState)
                                    },
                                    onSharePdf = {
                                        ShareManager.shareAsPdf(this@MainActivity, meeting, segmentsState)
                                    },
                                    onDelete = {
                                        coroutineScope.launch {
                                            meetingRepo.deleteMeeting(meeting)
                                            navController.popBackStack()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        } else {
            startRecordingService()
        }
    }

    private fun startRecordingService() {
        val intent = Intent(this, RecorderService::class.java).apply {
            action = RecorderService.ACTION_START
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopRecordingService() {
        val intent = Intent(this, RecorderService::class.java).apply {
            action = RecorderService.ACTION_STOP
        }
        startService(intent)
    }
}
