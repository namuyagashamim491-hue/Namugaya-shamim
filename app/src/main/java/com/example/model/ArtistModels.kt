package com.example.model

import androidx.annotation.DrawableRes

enum class ReleaseType(val label: String) {
    ALBUM("Album"),
    SINGLE("Single"),
    EP("EP")
}

data class MusicalProfile(
    val rootFreqHz: Double,
    val scaleSemitones: List<Int>,
    val patternSteps: List<Int>,
    val bassWeight: Float,
    val shimmerAmount: Float
)

data class Track(
    val id: String,
    val releaseId: String,
    val trackNumber: Int,
    val title: String,
    val featuring: String? = null,
    val durationLabel: String,
    val previewDurationSeconds: Int,
    val bpm: Int,
    val genreTag: String,
    val mood: String,
    @param:DrawableRes val coverResId: Int,
    val releaseTitle: String,
    val lyrics: List<String>,
    val storyNote: String,
    val musicalProfile: MusicalProfile
)

data class MusicRelease(
    val id: String,
    val title: String,
    val type: ReleaseType,
    val year: String,
    val releaseDateLabel: String,
    @param:DrawableRes val coverResId: Int,
    val description: String,
    val producerCredits: String,
    val isFeaturedLatest: Boolean = false
)

data class TourShow(
    val id: String,
    val city: String,
    val country: String,
    val venue: String,
    val monthShort: String,
    val dayNumber: String,
    val timeLabel: String,
    val ticketTier: String,
    val isFestival: Boolean,
    val note: String
)

data class ArtistMilestone(
    val year: String,
    val title: String,
    val detail: String
)

data class ArtistProfile(
    val stageName: String,
    val originCity: String,
    val bioParagraphs: List<String>,
    val monthlyListeners: String,
    val totalStreams: String,
    val studioQuote: String,
    val studioLocation: String,
    val bookingEmail: String,
    val managementName: String,
    val instruments: List<String>,
    val milestones: List<ArtistMilestone>
)
