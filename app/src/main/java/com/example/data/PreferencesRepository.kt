package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wonderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wonder_uganda_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LIKED_TRACKS = stringSetPreferencesKey("liked_track_ids")
        val RSVP_SHOWS = stringSetPreferencesKey("rsvp_show_ids")
        val FOLLOWING_ARTIST = booleanPreferencesKey("following_artist")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val likedTrackIds: Flow<Set<String>> = context.wonderDataStore.data.map { prefs ->
        prefs[Keys.LIKED_TRACKS] ?: setOf("kampala_nights", "pearl_of_africa")
    }

    val rsvpShowIds: Flow<Set<String>> = context.wonderDataStore.data.map { prefs ->
        prefs[Keys.RSVP_SHOWS] ?: emptySet()
    }

    val isFollowingArtist: Flow<Boolean> = context.wonderDataStore.data.map { prefs ->
        prefs[Keys.FOLLOWING_ARTIST] ?: true
    }

    val isDarkTheme: Flow<Boolean> = context.wonderDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    suspend fun toggleLikedTrack(trackId: String) {
        context.wonderDataStore.edit { prefs ->
            val current = prefs[Keys.LIKED_TRACKS] ?: setOf("kampala_nights", "pearl_of_africa")
            prefs[Keys.LIKED_TRACKS] = if (trackId in current) current - trackId else current + trackId
        }
    }

    suspend fun toggleShowRsvp(showId: String) {
        context.wonderDataStore.edit { prefs ->
            val current = prefs[Keys.RSVP_SHOWS] ?: emptySet()
            prefs[Keys.RSVP_SHOWS] = if (showId in current) current - showId else current + showId
        }
    }

    suspend fun toggleFollowArtist() {
        context.wonderDataStore.edit { prefs ->
            val current = prefs[Keys.FOLLOWING_ARTIST] ?: true
            prefs[Keys.FOLLOWING_ARTIST] = !current
        }
    }

    suspend fun toggleDarkTheme() {
        context.wonderDataStore.edit { prefs ->
            val current = prefs[Keys.DARK_THEME] ?: true
            prefs[Keys.DARK_THEME] = !current
        }
    }
}
