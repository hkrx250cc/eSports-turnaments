package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthHelper
import com.example.data.model.EntryType
import com.example.data.model.TournamentMode
import com.example.data.model.UiState
import com.example.data.repository.AdminRepository
import com.example.data.repository.EsportsRepository
import com.example.fcm.EsportsMessagingService
import com.example.ui.components.AnimatedSplashLoadingScreen
import com.example.ui.components.JoinSuccessCelebrationDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.EsportsTournamentTheme
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.util.ApkDownloader
import com.example.util.HapticsAndSoundManager
import com.example.util.UserPreferencesManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

object NavRoutes {
    const val HOME = "home"
    const val TOURNAMENTS = "tournaments"
    const val WALLET = "wallet"
    const val REWARDS = "rewards"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        EsportsMessagingService.createChannels(applicationContext)
        setContent {
            EsportsTournamentTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        delay(350L)
        AuthHelper.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
        delay(1050L)
        showSplash = false
    }

    if (showSplash) {
        AnimatedSplashLoadingScreen()
    } else {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            key(user.uid) {
                AuthenticatedArenaRoot(
                    firebaseUser = user,
                    onSignOut = {
                        AuthHelper.signOut(credentialManager, scope) {
                            currentUser = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AuthenticatedArenaRoot(
    firebaseUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val mainViewModel: MainViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(com.example.R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(
                    repository = EsportsRepository(db),
                    apkDownloader = ApkDownloader(app.applicationContext),
                    prefsManager = UserPreferencesManager(app.applicationContext),
                    hapticsAndSound = HapticsAndSoundManager(app.applicationContext),
                    firebaseUser = firebaseUser
                )
            }
        }
    )

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(mainViewModel) {
        mainViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val userProfileState by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()
    val walletState by mainViewModel.wallet.collectAsStateWithLifecycle()
    val tournamentsState by mainViewModel.tournaments.collectAsStateWithLifecycle()
    val registrationsState by mainViewModel.myRegistrations.collectAsStateWithLifecycle()
    val transactionsState by mainViewModel.myTransactions.collectAsStateWithLifecycle()
    val withdrawalsState by mainViewModel.myWithdrawals.collectAsStateWithLifecycle()
    val referralsState by mainViewModel.myReferrals.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notifications.collectAsStateWithLifecycle()
    val winnersState by mainViewModel.recentWinners.collectAsStateWithLifecycle()
    val matchResultsState by mainViewModel.matchResults.collectAsStateWithLifecycle()
    val appSettings by mainViewModel.appSettings.collectAsStateWithLifecycle()
    val reportsState by mainViewModel.myReports.collectAsStateWithLifecycle()
    val joinedIds by mainViewModel.joinedTournamentIds.collectAsStateWithLifecycle()
    val apkDownloadState by mainViewModel.apkDownloadState.collectAsStateWithLifecycle()
    val feedbackSettings by mainViewModel.feedbackSettings.collectAsStateWithLifecycle()
    val joinSuccessTournament by mainViewModel.joinSuccessTournament.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.HOME

    var initialModeFilter by remember { mutableStateOf<TournamentMode?>(null) }
    var initialEntryFilter by remember { mutableStateOf<EntryType?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val userProfile = (userProfileState as? UiState.Success)?.data
    val defaultPlayerName = userProfile?.inGameName?.ifBlank { userProfile.displayName }
        ?: firebaseUser.displayName
        ?: "Player"
    val defaultInGameUid = userProfile?.inGameUid.orEmpty()

    val bottomItems = listOf(
        Triple(NavRoutes.HOME, "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
        Triple(NavRoutes.TOURNAMENTS, "Tournaments", Pair(Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents)),
        Triple(NavRoutes.WALLET, "Wallet", Pair(Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)),
        Triple(NavRoutes.REWARDS, "Rewards", Pair(Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard)),
        Triple(NavRoutes.PROFILE, "Profile", Pair(Icons.Filled.Person, Icons.Outlined.Person))
    )

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentRoute != NavRoutes.ADMIN) {
                Column {
                    HorizontalDivider(
                        color = ChampionshipGold.copy(alpha = 0.38f),
                        thickness = 1.dp
                    )
                    NavigationBar(containerColor = ObsidianSurface) {
                        bottomItems.forEach { (route, label, icons) ->
                            val selected = currentRoute == route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (route == NavRoutes.TOURNAMENTS) {
                                        initialModeFilter = null
                                        initialEntryFilter = null
                                    }
                                    navController.navigate(route) {
                                        popUpTo(NavRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RadiantGold,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_$route")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(navController = navController, startDestination = NavRoutes.HOME) {
                composable(NavRoutes.HOME) {
                    HomeScreen(
                        tournamentsState = tournamentsState,
                        walletState = walletState,
                        winnersState = winnersState,
                        notificationsState = notificationsState,
                        joinedTournamentIds = joinedIds,
                        appSettings = appSettings,
                        apkDownloadState = apkDownloadState,
                        onOpenNotifications = { showNotificationsDialog = true },
                        onNavigateCategory = { mode, entry ->
                            initialModeFilter = mode
                            initialEntryFilter = entry
                            navController.navigate(NavRoutes.TOURNAMENTS) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateWallet = {
                            navController.navigate(NavRoutes.WALLET) { launchSingleTop = true }
                        },
                        onNavigateRewards = {
                            navController.navigate(NavRoutes.REWARDS) { launchSingleTop = true }
                        },
                        onOpenTournament = {
                            initialModeFilter = TournamentMode.fromRaw(it.mode)
                            initialEntryFilter = null
                            navController.navigate(NavRoutes.TOURNAMENTS) { launchSingleTop = true }
                        },
                        onJoinTournament = { t ->
                            if (defaultInGameUid.isNotBlank()) {
                                mainViewModel.joinTournament(t, defaultInGameUid, defaultPlayerName)
                            } else {
                                initialModeFilter = TournamentMode.fromRaw(t.mode)
                                navController.navigate(NavRoutes.TOURNAMENTS) { launchSingleTop = true }
                                mainViewModel.emitNotice("Enter your In-Game UID in Tournaments or Profile to join.")
                            }
                        },
                        onDownloadApk = {
                            mainViewModel.downloadOfficialApk(appSettings.apkDownloadUrl, appSettings.latestApkVersion)
                        },
                        onOpenDownloads = { mainViewModel.openDownloadsFolder() }
                    )
                }

                composable(NavRoutes.TOURNAMENTS) {
                    TournamentsScreen(
                        tournamentsState = tournamentsState,
                        registrationsState = registrationsState,
                        resultsState = matchResultsState,
                        initialModeFilter = initialModeFilter,
                        initialEntryFilter = initialEntryFilter,
                        defaultInGameUid = defaultInGameUid,
                        defaultPlayerName = defaultPlayerName,
                        onJoinTournament = { t, uid, name -> mainViewModel.joinTournament(t, uid, name) },
                        onSubmitMatchResult = { t, uid, name, kills, isWinner, note ->
                            mainViewModel.submitMatchResultFallback(t, uid, name, kills, isWinner, note)
                        },
                        onReportPlayer = { suspect, tid, reason, details ->
                            mainViewModel.submitFairPlayReport(suspect, tid, reason, details)
                        },
                        onCopyFeedback = { mainViewModel.emitNotice(it) }
                    )
                }

                composable(NavRoutes.WALLET) {
                    WalletScreen(
                        walletState = walletState,
                        transactionsState = transactionsState,
                        withdrawalsState = withdrawalsState,
                        appSettings = appSettings,
                        playerName = defaultPlayerName,
                        onRequestTopUp = { coins, method, ref ->
                            mainViewModel.requestCoinTopUp(coins, method, ref)
                        },
                        onRequestWithdrawal = { coins, method, details, name ->
                            mainViewModel.requestWithdrawal(coins, method, details, name)
                        }
                    )
                }

                composable(NavRoutes.REWARDS) {
                    RewardsScreen(
                        userProfileState = userProfileState,
                        referralsState = referralsState,
                        reportsState = reportsState,
                        onClaimReferral = { code, name -> mainViewModel.claimReferral(code, name) },
                        onSubmitReport = { suspect, tid, reason, details ->
                            mainViewModel.submitFairPlayReport(suspect, tid, reason, details)
                        },
                        onCopyFeedback = { mainViewModel.emitNotice(it) }
                    )
                }

                composable(NavRoutes.PROFILE) {
                    ProfileScreen(
                        userProfileState = userProfileState,
                        isEmailVerified = firebaseUser.isEmailVerified,
                        isAdmin = isAdmin,
                        appSettings = appSettings,
                        apkDownloadState = apkDownloadState,
                        feedbackSettings = feedbackSettings,
                        onSetVibration = { mainViewModel.setVibrationEnabled(it) },
                        onSetSound = { mainViewModel.setSoundEnabled(it) },
                        onSaveProfile = { name, ign, uid -> mainViewModel.updateProfile(name, ign, uid) },
                        onOpenAdminPanel = {
                            if (isAdmin) {
                                navController.navigate(NavRoutes.ADMIN) { launchSingleTop = true }
                            }
                        },
                        onDownloadApk = {
                            mainViewModel.downloadOfficialApk(appSettings.apkDownloadUrl, appSettings.latestApkVersion)
                        },
                        onOpenDownloads = { mainViewModel.openDownloadsFolder() },
                        onSignOut = onSignOut,
                        onCopyFeedback = { mainViewModel.emitNotice(it) }
                    )
                }

                composable(NavRoutes.ADMIN) {
                    if (isAdmin) {
                        val adminViewModel: AdminViewModel = viewModel(
                            key = "admin_${firebaseUser.uid}",
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val dbId = app.getString(com.example.R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(dbId)
                                    AdminViewModel(AdminRepository(db))
                                }
                            }
                        )
                        LaunchedEffect(adminViewModel) {
                            adminViewModel.events.collect { msg ->
                                snackbarHostState.showSnackbar(msg)
                            }
                        }

                        val allUsersState by adminViewModel.allUsers.collectAsStateWithLifecycle()
                        val allRegistrationsState by adminViewModel.allRegistrations.collectAsStateWithLifecycle()
                        val allResultsState by adminViewModel.allResults.collectAsStateWithLifecycle()
                        val allTransactionsState by adminViewModel.allTransactions.collectAsStateWithLifecycle()
                        val allWithdrawalsState by adminViewModel.allWithdrawals.collectAsStateWithLifecycle()
                        val allReferralsState by adminViewModel.allReferrals.collectAsStateWithLifecycle()
                        val allReportsState by adminViewModel.allReports.collectAsStateWithLifecycle()
                        val apkUploadProgress by adminViewModel.apkUploadProgress.collectAsStateWithLifecycle()
                        val uploadedApkUrl by adminViewModel.uploadedApkUrl.collectAsStateWithLifecycle()

                        AdminPanelScreen(
                            adminViewModel = adminViewModel,
                            tournamentsState = tournamentsState,
                            allUsersState = allUsersState,
                            allRegistrationsState = allRegistrationsState,
                            allResultsState = allResultsState,
                            allTransactionsState = allTransactionsState,
                            allWithdrawalsState = allWithdrawalsState,
                            allReferralsState = allReferralsState,
                            allReportsState = allReportsState,
                            appSettings = appSettings,
                            apkUploadProgress = apkUploadProgress,
                            uploadedApkUrl = uploadedApkUrl,
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    }
                }
            }
        }
    }

    joinSuccessTournament?.let { tournament ->
        JoinSuccessCelebrationDialog(
            tournament = tournament,
            onViewDetails = {
                mainViewModel.dismissJoinSuccessDialog()
                initialModeFilter = TournamentMode.fromRaw(tournament.mode)
                initialEntryFilter = null
                navController.navigate(NavRoutes.TOURNAMENTS) {
                    launchSingleTop = true
                }
            },
            onDismiss = { mainViewModel.dismissJoinSuccessDialog() }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notificationsState = notificationsState,
            onDismiss = { showNotificationsDialog = false }
        )
    }
}
