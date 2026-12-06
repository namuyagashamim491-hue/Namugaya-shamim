package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.WonderViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NowPlayingOverlay
import com.example.ui.navigation.ArtistRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.MusicRoute
import com.example.ui.navigation.ReleaseDetailRoute
import com.example.ui.navigation.ShowsRoute
import com.example.ui.screens.ArtistScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ReleaseDetailScreen
import com.example.ui.screens.ShowsScreen
import com.example.ui.theme.WonderUgandaTheme
import kotlinx.coroutines.launch

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = HomeRoute,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = MusicRoute,
        labelRes = R.string.nav_music,
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
        testTag = "nav_music"
    ),
    TopLevelDestination(
        route = ShowsRoute,
        labelRes = R.string.nav_shows,
        selectedIcon = Icons.Filled.ConfirmationNumber,
        unselectedIcon = Icons.Outlined.ConfirmationNumber,
        testTag = "nav_shows"
    ),
    TopLevelDestination(
        route = ArtistRoute,
        labelRes = R.string.nav_artist,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_artist"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: WonderViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WonderUgandaTheme(darkTheme = uiState.isDarkTheme) {
                WonderUgandaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun WonderUgandaApp(viewModel: WonderViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    fun shareText(subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    fun emailBooking(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Booking Inquiry — Wonder Uganda")
        }
        runCatching { context.startActivity(intent) }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Wonder Uganda Booking", text))
        coroutineScope.launch {
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isExpandedWidth) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            MiniPlayerBar(
                                playbackState = uiState.playbackState,
                                isLiked = uiState.playbackState.currentTrack?.id in uiState.likedTrackIds,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onLikeClick = {
                                    uiState.playbackState.currentTrack?.id?.let { viewModel.toggleLikeTrack(it) }
                                },
                                onExpandClick = { viewModel.setPlayerExpanded(true) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )

                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = when (dest.route) {
                                        is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                        is MusicRoute -> currentDestination?.hasRoute<MusicRoute>() == true ||
                                            currentDestination?.hasRoute<ReleaseDetailRoute>() == true
                                        is ShowsRoute -> currentDestination?.hasRoute<ShowsRoute>() == true
                                        is ArtistRoute -> currentDestination?.hasRoute<ArtistRoute>() == true
                                        else -> false
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    if (isExpandedWidth) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = when (dest.route) {
                                    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    is MusicRoute -> currentDestination?.hasRoute<MusicRoute>() == true ||
                                        currentDestination?.hasRoute<ReleaseDetailRoute>() == true
                                    is ShowsRoute -> currentDestination?.hasRoute<ShowsRoute>() == true
                                    is ArtistRoute -> currentDestination?.hasRoute<ArtistRoute>() == true
                                    else -> false
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(text = stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentBottomPadding = if (isExpandedWidth) 104.dp else 24.dp

                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onPlayLatest = { viewModel.playLatestHeroTrack() },
                                    onToggleFollow = { viewModel.toggleFollowArtist() },
                                    onShareArtist = {
                                        shareText(
                                            subject = "Wonder Uganda — Official Music",
                                            body = "Listen to Wonder Uganda's latest album 'Kampala Nights' and live tour dates!"
                                        )
                                    },
                                    onToggleTheme = { viewModel.toggleDarkTheme() },
                                    onOpenRelease = { releaseId ->
                                        navController.navigate(ReleaseDetailRoute(releaseId))
                                    },
                                    onOpenAllMusic = { navigateTopLevel(MusicRoute) },
                                    onPlayTrack = { track -> viewModel.playTrack(track) },
                                    onToggleLikeTrack = { trackId -> viewModel.toggleLikeTrack(trackId) }
                                )
                            }

                            composable<MusicRoute> {
                                MusicScreen(
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectFilter = { viewModel.selectFilter(it) },
                                    onOpenRelease = { releaseId ->
                                        navController.navigate(ReleaseDetailRoute(releaseId))
                                    },
                                    onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                    onToggleLikeTrack = { trackId -> viewModel.toggleLikeTrack(trackId) }
                                )
                            }

                            composable<ShowsRoute> {
                                ShowsScreen(
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onToggleRsvp = { showId -> viewModel.toggleShowRsvp(showId) },
                                    onShareShow = { show ->
                                        shareText(
                                            subject = "Wonder Uganda Live in ${show.city}",
                                            body = "Join Wonder Uganda live at ${show.venue} on ${show.monthShort} ${show.dayNumber} (${show.timeLabel})!"
                                        )
                                    }
                                )
                            }

                            composable<ArtistRoute> {
                                ArtistScreen(
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onEmailBooking = { email -> emailBooking(email) },
                                    onCopyBookingEmail = { email -> copyToClipboard(email) }
                                )
                            }

                            composable<ReleaseDetailRoute> { entry ->
                                val route = entry.toRoute<ReleaseDetailRoute>()
                                ReleaseDetailScreen(
                                    releaseId = route.releaseId,
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBackClick = { navController.popBackStack() },
                                    onPlayAll = { id -> viewModel.playRelease(id, shuffle = false) },
                                    onShufflePlay = { id -> viewModel.playRelease(id, shuffle = true) },
                                    onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                    onToggleLikeTrack = { trackId -> viewModel.toggleLikeTrack(trackId) }
                                )
                            }
                        }

                        if (isExpandedWidth) {
                            MiniPlayerBar(
                                playbackState = uiState.playbackState,
                                isLiked = uiState.playbackState.currentTrack?.id in uiState.likedTrackIds,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onLikeClick = {
                                    uiState.playbackState.currentTrack?.id?.let { viewModel.toggleLikeTrack(it) }
                                },
                                onExpandClick = { viewModel.setPlayerExpanded(true) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .widthIn(max = 640.dp)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.isPlayerExpanded,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                NowPlayingOverlay(
                    playbackState = uiState.playbackState,
                    isLiked = uiState.playbackState.currentTrack?.id in uiState.likedTrackIds,
                    onDismiss = { viewModel.setPlayerExpanded(false) },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSeek = { viewModel.seekTo(it) },
                    onNext = { viewModel.skipNext() },
                    onPrev = { viewModel.skipPrevious() },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onToggleRepeat = { viewModel.toggleRepeat() },
                    onToggleLike = {
                        uiState.playbackState.currentTrack?.id?.let { viewModel.toggleLikeTrack(it) }
                    },
                    onShareTrack = { track ->
                        shareText(
                            subject = "${track.title} — Wonder Uganda",
                            body = "Now listening to '${track.title}' from '${track.releaseTitle}' by Wonder Uganda!"
                        )
                    }
                )
            }
        }
    }
}
