package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PlaybackState
import com.example.audio.WonderAudioEngine
import com.example.data.PreferencesRepository
import com.example.data.WonderCatalog
import com.example.model.ArtistProfile
import com.example.model.MusicRelease
import com.example.model.ReleaseType
import com.example.model.TourShow
import com.example.model.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MusicFilter {
    ALL,
    ALBUMS,
    SINGLES_EPS,
    FAVORITES
}

data class WonderUiState(
    val artistProfile: ArtistProfile = WonderCatalog.artistProfile,
    val releases: List<MusicRelease> = WonderCatalog.releases,
    val allTracks: List<Track> = WonderCatalog.tracks,
    val tourShows: List<TourShow> = WonderCatalog.tourShows,
    val likedTrackIds: Set<String> = setOf("kampala_nights", "pearl_of_africa"),
    val rsvpShowIds: Set<String> = emptySet(),
    val isFollowingArtist: Boolean = true,
    val isDarkTheme: Boolean = true,
    val selectedFilter: MusicFilter = MusicFilter.ALL,
    val searchQuery: String = "",
    val playbackState: PlaybackState = PlaybackState(
        currentTrack = WonderCatalog.tracks.first(),
        durationSeconds = WonderCatalog.tracks.first().previewDurationSeconds
    ),
    val isPlayerExpanded: Boolean = false
) {
    val featuredRelease: MusicRelease
        get() = releases.firstOrNull { it.isFeaturedLatest } ?: releases.first()

    val filteredReleases: List<MusicRelease>
        get() {
            val query = searchQuery.trim().lowercase()
            return releases.filter { release ->
                val typeMatches = when (selectedFilter) {
                    MusicFilter.ALL -> true
                    MusicFilter.ALBUMS -> release.type == ReleaseType.ALBUM
                    MusicFilter.SINGLES_EPS -> release.type == ReleaseType.SINGLE || release.type == ReleaseType.EP
                    MusicFilter.FAVORITES -> {
                        val releaseTracks = WonderCatalog.tracksForRelease(release.id)
                        releaseTracks.any { it.id in likedTrackIds }
                    }
                }
                val queryMatches = query.isEmpty() ||
                    release.title.lowercase().contains(query) ||
                    WonderCatalog.tracksForRelease(release.id).any { track ->
                        track.title.lowercase().contains(query) ||
                            track.mood.lowercase().contains(query) ||
                            (track.featuring?.lowercase()?.contains(query) == true)
                    }
                typeMatches && queryMatches
            }
        }

    val filteredTracks: List<Track>
        get() {
            val query = searchQuery.trim().lowercase()
            return allTracks.filter { track ->
                val release = releases.firstOrNull { it.id == track.releaseId }
                val filterMatches = when (selectedFilter) {
                    MusicFilter.ALL -> true
                    MusicFilter.ALBUMS -> release?.type == ReleaseType.ALBUM
                    MusicFilter.SINGLES_EPS -> release?.type == ReleaseType.SINGLE || release?.type == ReleaseType.EP
                    MusicFilter.FAVORITES -> track.id in likedTrackIds
                }
                val queryMatches = query.isEmpty() ||
                    track.title.lowercase().contains(query) ||
                    track.genreTag.lowercase().contains(query) ||
                    track.mood.lowercase().contains(query) ||
                    track.releaseTitle.lowercase().contains(query) ||
                    (track.featuring?.lowercase()?.contains(query) == true)
                filterMatches && queryMatches
            }
        }
}

class WonderViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = PreferencesRepository(application.applicationContext)

    private val selectedFilter = MutableStateFlow(MusicFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val isPlayerExpanded = MutableStateFlow(false)
    private val currentQueue = MutableStateFlow(WonderCatalog.tracks)

    private val audioEngine = WonderAudioEngine(
        onTrackFinished = { skipNext() }
    )

    init {
        // Preload flagship track into mini-player without auto-playing audio at cold boot
        val latestTrack = WonderCatalog.tracks.first()
        audioEngine.seekTo(0)
        // Initialize currentTrack cleanly via helper
        currentQueue.value = WonderCatalog.tracks
    }

    private data class LocalControlState(
        val filter: MusicFilter,
        val query: String,
        val playerExpanded: Boolean,
        val playback: PlaybackState
    )

    private data class PersistedPrefs(
        val likedTracks: Set<String>,
        val rsvpShows: Set<String>,
        val isFollowing: Boolean,
        val isDarkTheme: Boolean
    )

    private val localControlFlow = combine(
        selectedFilter,
        searchQuery,
        isPlayerExpanded,
        audioEngine.playbackState
    ) { filter, query, expanded, playback ->
        val hydratedPlayback = if (playback.currentTrack == null) {
            playback.copy(
                currentTrack = WonderCatalog.tracks.first(),
                durationSeconds = WonderCatalog.tracks.first().previewDurationSeconds
            )
        } else {
            playback
        }
        LocalControlState(filter, query, expanded, hydratedPlayback)
    }

    private val persistedPrefsFlow = combine(
        preferences.likedTrackIds,
        preferences.rsvpShowIds,
        preferences.isFollowingArtist,
        preferences.isDarkTheme
    ) { likes, rsvps, following, dark ->
        PersistedPrefs(likes, rsvps, following, dark)
    }

    val uiState: StateFlow<WonderUiState> = combine(
        localControlFlow,
        persistedPrefsFlow
    ) { local, prefs ->
        WonderUiState(
            likedTrackIds = prefs.likedTracks,
            rsvpShowIds = prefs.rsvpShows,
            isFollowingArtist = prefs.isFollowing,
            isDarkTheme = prefs.isDarkTheme,
            selectedFilter = local.filter,
            searchQuery = local.query,
            playbackState = local.playback,
            isPlayerExpanded = local.playerExpanded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WonderUiState()
    )

    fun playTrack(track: Track, queue: List<Track> = WonderCatalog.tracks) {
        currentQueue.value = queue
        val active = uiState.value.playbackState.currentTrack
        if (active?.id == track.id && audioEngine.playbackState.value.currentTrack != null) {
            audioEngine.togglePlayPause()
        } else {
            audioEngine.playTrack(track)
        }
    }

    fun playRelease(releaseId: String, shuffle: Boolean = false) {
        val tracks = WonderCatalog.tracksForRelease(releaseId)
        if (tracks.isEmpty()) return
        val ordered = if (shuffle) tracks.shuffled() else tracks
        currentQueue.value = ordered
        audioEngine.setShuffle(shuffle)
        audioEngine.playTrack(ordered.first())
    }

    fun playLatestHeroTrack() {
        val latest = WonderCatalog.tracks.first()
        currentQueue.value = WonderCatalog.tracks
        audioEngine.playTrack(latest)
    }

    fun togglePlayPause() {
        val playback = audioEngine.playbackState.value
        if (playback.currentTrack == null) {
            audioEngine.playTrack(WonderCatalog.tracks.first())
        } else {
            audioEngine.togglePlayPause()
        }
    }

    fun seekTo(seconds: Int) {
        audioEngine.seekTo(seconds)
    }

    fun skipNext() {
        val queue = currentQueue.value.ifEmpty { WonderCatalog.tracks }
        val currentId = uiState.value.playbackState.currentTrack?.id
        val currentIndex = queue.indexOfFirst { it.id == currentId }
        val nextTrack = if (uiState.value.playbackState.isShuffleEnabled && queue.size > 1) {
            queue.filter { it.id != currentId }.random()
        } else {
            val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % queue.size
            queue[nextIndex]
        }
        audioEngine.playTrack(nextTrack)
    }

    fun skipPrevious() {
        val playback = uiState.value.playbackState
        if (playback.positionSeconds > 3) {
            audioEngine.seekTo(0)
            return
        }
        val queue = currentQueue.value.ifEmpty { WonderCatalog.tracks }
        val currentId = playback.currentTrack?.id
        val currentIndex = queue.indexOfFirst { it.id == currentId }
        val prevIndex = if (currentIndex <= 0) queue.lastIndex else currentIndex - 1
        audioEngine.playTrack(queue[prevIndex])
    }

    fun toggleShuffle() {
        audioEngine.setShuffle(!uiState.value.playbackState.isShuffleEnabled)
    }

    fun toggleRepeat() {
        audioEngine.setRepeat(!uiState.value.playbackState.isRepeatEnabled)
    }

    fun setPlayerExpanded(expanded: Boolean) {
        isPlayerExpanded.value = expanded
    }

    fun selectFilter(filter: MusicFilter) {
        selectedFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleLikeTrack(trackId: String) {
        viewModelScope.launch {
            preferences.toggleLikedTrack(trackId)
        }
    }

    fun toggleShowRsvp(showId: String) {
        viewModelScope.launch {
            preferences.toggleShowRsvp(showId)
        }
    }

    fun toggleFollowArtist() {
        viewModelScope.launch {
            preferences.toggleFollowArtist()
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            preferences.toggleDarkTheme()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
