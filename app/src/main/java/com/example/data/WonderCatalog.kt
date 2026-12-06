package com.example.data

import com.example.R
import com.example.model.ArtistMilestone
import com.example.model.ArtistProfile
import com.example.model.MusicRelease
import com.example.model.MusicalProfile
import com.example.model.ReleaseType
import com.example.model.TourShow
import com.example.model.Track

object WonderCatalog {

    val artistProfile = ArtistProfile(
        stageName = "Wonder Uganda",
        originCity = "Kampala, Uganda",
        bioParagraphs = listOf(
            "Born and raised between the bustling hills of Kampala and the shores of Lake Victoria, Wonder Uganda blends warm East African acoustic heritage—adungu harp, marimba, and Luganda storytelling—with contemporary Afro-soul and sun-drenched electronic percussion.",
            "Following the breakout success of the 'Equator Pulse' EP, his 2026 flagship project 'Kampala Nights' captures midnight boda lights, monsoon rhythms over Kololo, and the electric optimism of East Africa's new sonic wave."
        ),
        monthlyListeners = "1.4M",
        totalStreams = "42.8M",
        studioQuote = "\"Every groove starts with a Kampala heartbeat—half memory of home, half tomorrow's horizon.\"",
        studioLocation = "Recorded at Pearl Sound Studios, Muyenga",
        bookingEmail = "bookings@wonderuganda.music",
        managementName = "Savannah Sun Creative",
        instruments = listOf("Adungu Harp", "Kalimba", "Analog Synth", "Ugandan Percussion", "Vocals"),
        milestones = listOf(
            ArtistMilestone("2026", "Kampala Nights Deluxe", "Headline arena tour announced across East Africa following 18M first-month streams."),
            ArtistMilestone("2025", "Equator Pulse EP", "Debuted #1 on East African Afro-Soul charts with breakout track 'Equator Pulse'."),
            ArtistMilestone("2024", "Nile Acoustic Sessions", "Recorded live on the banks of the Nile in Jinja with a 12-piece traditional ensemble."),
            ArtistMilestone("2022", "First Kampala Underground Show", "Sold out 400-cap intimate rooftop session in Ntinda, launching Wonder Uganda's independent label.")
        )
    )

    val releases = listOf(
        MusicRelease(
            id = "kampala_nights_album",
            title = "Kampala Nights",
            type = ReleaseType.ALBUM,
            year = "2026",
            releaseDateLabel = "Latest Album • Out Now",
            coverResId = R.drawable.img_cover_kampala_nights_1796548446634,
            description = "A midnight love letter to Kampala's seven hills—lush brass horizons, velvet Afro-soul vocals, and shimmering percussion.",
            producerCredits = "Produced by Wonder Uganda & Kigo Beats • Mastered in Kampala",
            isFeaturedLatest = true
        ),
        MusicRelease(
            id = "pearl_rhythm_single",
            title = "Pearl Rhythm",
            type = ReleaseType.SINGLE,
            year = "2026",
            releaseDateLabel = "2026 Double Single",
            coverResId = R.drawable.img_cover_pearl_rhythm_1796548446727,
            description = "Fluid kalimba ripples and Nile sunset basslines celebrating Uganda's natural rhythm and resilience.",
            producerCredits = "Produced by Wonder Uganda • Live Adungu by Ssemwogerere"
        ),
        MusicRelease(
            id = "equator_pulse_ep",
            title = "Equator Pulse",
            type = ReleaseType.EP,
            year = "2025",
            releaseDateLabel = "Breakthrough EP • 2025",
            coverResId = R.drawable.img_cover_equator_pulse_1796548446594,
            description = "High-energy Afro-fusion meets traditional adungu strings on the zero-latitude line.",
            producerCredits = "Co-produced with East Coast Sound Collective"
        )
    )

    val tracks = listOf(
        Track(
            id = "kampala_nights",
            releaseId = "kampala_nights_album",
            trackNumber = 1,
            title = "Kampala Nights",
            featuring = "Joshua Baraka",
            durationLabel = "3:24",
            previewDurationSeconds = 36,
            bpm = 108,
            genreTag = "Afro-Soul",
            mood = "Golden Hour",
            coverResId = R.drawable.img_cover_kampala_nights_1796548446634,
            releaseTitle = "Kampala Nights",
            lyrics = listOf(
                "Golden dust rising over Kololo hill,",
                "City lights humming while the evening stands still.",
                "Ekiro kyaffe kinyuma nnyo, feel the bassline glow,",
                "From Muyenga down to Entebbe road we flow.",
                "",
                "Kampala nights, shining like the morning sun,",
                "Two heartbeats moving till the drums become one.",
                "Hold onto the rhythm, let the brass take flight,",
                "We own the horizon in the Kampala night."
            ),
            storyNote = "Written at 2 AM looking across the lights of Kololo and Mengo after a rooftop jam session.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 220.0,
                scaleSemitones = listOf(0, 2, 4, 7, 9, 12, 14, 16),
                patternSteps = listOf(0, 2, 4, 3, 5, 4, 2, 1),
                bassWeight = 0.42f,
                shimmerAmount = 0.35f
            )
        ),
        Track(
            id = "golden_matatu",
            releaseId = "kampala_nights_album",
            trackNumber = 2,
            title = "Golden Matatu",
            durationLabel = "2:58",
            previewDurationSeconds = 32,
            bpm = 114,
            genreTag = "Afrobeats",
            mood = "Uplifting",
            coverResId = R.drawable.img_cover_kampala_nights_1796548446634,
            releaseTitle = "Kampala Nights",
            lyrics = listOf(
                "Windows down, wind carrying cedar and rain,",
                "Radio spinning melodies that wash away pain.",
                "Every corner got a story, every street got a song,",
                "Dancing in the traffic where the dreamers belong.",
                "",
                "Ride on, golden matatu through the amber haze,",
                "Counting small blessings in a thousand ways."
            ),
            storyNote = "Inspired by morning commutes across Kampala when sunlight hits the red dust.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 246.94,
                scaleSemitones = listOf(0, 3, 5, 7, 10, 12, 15),
                patternSteps = listOf(0, 4, 2, 5, 3, 4, 1, 2),
                bassWeight = 0.48f,
                shimmerAmount = 0.40f
            )
        ),
        Track(
            id = "kololo_rain",
            releaseId = "kampala_nights_album",
            trackNumber = 3,
            title = "Kololo Rain",
            durationLabel = "3:45",
            previewDurationSeconds = 40,
            bpm = 96,
            genreTag = "Alté Soul",
            mood = "Midnight Chill",
            coverResId = R.drawable.img_cover_kampala_nights_1796548446634,
            releaseTitle = "Kampala Nights",
            lyrics = listOf(
                "First drops tapping on the iron roof slow,",
                "Soft thunder rolling in the valley below.",
                "Pour another cup of spiced chai by the door,",
                "Listen to the kalimba echo across the floor.",
                "",
                "Enkuba etonnya, washing the old week clean,",
                "In the quiet of the storm, we see what we mean."
            ),
            storyNote = "Recorded during an actual April rainstorm with open studio mic ambiance layered beneath.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 196.0,
                scaleSemitones = listOf(0, 2, 3, 7, 9, 12, 14),
                patternSteps = listOf(0, 1, 3, 4, 2, 3, 1, 0),
                bassWeight = 0.35f,
                shimmerAmount = 0.50f
            )
        ),
        Track(
            id = "nakasero_dawn",
            releaseId = "kampala_nights_album",
            trackNumber = 4,
            title = "Nakasero Dawn",
            featuring = "Azawi",
            durationLabel = "3:12",
            previewDurationSeconds = 36,
            bpm = 104,
            genreTag = "Afro-Pop",
            mood = "Radiant",
            coverResId = R.drawable.img_cover_kampala_nights_1796548446634,
            releaseTitle = "Kampala Nights",
            lyrics = listOf(
                "Saffron sky breaking over market stalls awake,",
                "Fresh mangoes stacked beside the road to the lake.",
                "Singing oh-ay, a brand new day is here to stay,",
                "We turn the struggle into gold along the way."
            ),
            storyNote = "A duet celebrating East African resilience and morning market energy.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 261.63,
                scaleSemitones = listOf(0, 2, 4, 7, 9, 12, 16),
                patternSteps = listOf(0, 3, 2, 4, 5, 3, 2, 4),
                bassWeight = 0.38f,
                shimmerAmount = 0.45f
            )
        ),
        Track(
            id = "pearl_of_africa",
            releaseId = "pearl_rhythm_single",
            trackNumber = 1,
            title = "Pearl Rhythm (Nile Sunset)",
            durationLabel = "3:08",
            previewDurationSeconds = 36,
            bpm = 112,
            genreTag = "Afro-Fusion",
            mood = "Euphoric",
            coverResId = R.drawable.img_cover_pearl_rhythm_1796548446727,
            releaseTitle = "Pearl Rhythm",
            lyrics = listOf(
                "Where the river wakes and splits the emerald stone,",
                "Every ripple sings a melody of its own.",
                "Pearl of Africa, crown of golden light,",
                "Carry my voice across the water tonight.",
                "",
                "Nile sunset burning amber in the sky,",
                "Hands lifted high, we were born to fly."
            ),
            storyNote = "Lead 2026 single blending river-side acoustic adungu patterns with modern sub-bass.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 233.08,
                scaleSemitones = listOf(0, 2, 4, 7, 9, 12, 14),
                patternSteps = listOf(0, 4, 3, 5, 2, 4, 1, 3),
                bassWeight = 0.44f,
                shimmerAmount = 0.48f
            )
        ),
        Track(
            id = "jinja_current",
            releaseId = "pearl_rhythm_single",
            trackNumber = 2,
            title = "Jinja Current (Acoustic Dub)",
            durationLabel = "2:49",
            previewDurationSeconds = 32,
            bpm = 92,
            genreTag = "Acoustic Dub",
            mood = "Meditative",
            coverResId = R.drawable.img_cover_pearl_rhythm_1796548446727,
            releaseTitle = "Pearl Rhythm",
            lyrics = listOf(
                "Let the current pull the heavy thoughts downstream,",
                "Wooden strings vibrating inside an endless dream.",
                "Peace like water over smooth obsidian rock,",
                "No rush in the soul, no shadow on the clock."
            ),
            storyNote = "Stripped-back B-side recorded at sunset near the Source of the Nile.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 174.61,
                scaleSemitones = listOf(0, 2, 5, 7, 9, 12),
                patternSteps = listOf(0, 2, 4, 2, 3, 5, 3, 1),
                bassWeight = 0.30f,
                shimmerAmount = 0.55f
            )
        ),
        Track(
            id = "equator_pulse",
            releaseId = "equator_pulse_ep",
            trackNumber = 1,
            title = "Equator Pulse",
            durationLabel = "3:18",
            previewDurationSeconds = 36,
            bpm = 118,
            genreTag = "Afro-Electronic",
            mood = "High Energy",
            coverResId = R.drawable.img_cover_equator_pulse_1796548446594,
            releaseTitle = "Equator Pulse",
            lyrics = listOf(
                "Zero latitude, standing right between the poles,",
                "Electric drums igniting fire in our souls.",
                "Step into the circle, feel the equator pulse,",
                "No imitation here, we never move on impulse—",
                "Pure rhythm, pure Kampala fire!"
            ),
            storyNote = "The anthem that launched Wonder Uganda onto festival mainstages.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 277.18,
                scaleSemitones = listOf(0, 3, 5, 7, 10, 12, 15),
                patternSteps = listOf(0, 2, 5, 3, 6, 4, 2, 5),
                bassWeight = 0.52f,
                shimmerAmount = 0.42f
            )
        ),
        Track(
            id = "adungu_dreams",
            releaseId = "equator_pulse_ep",
            trackNumber = 2,
            title = "Adungu Dreams",
            durationLabel = "3:36",
            previewDurationSeconds = 38,
            bpm = 100,
            genreTag = "Heritage Soul",
            mood = "Nostalgic",
            coverResId = R.drawable.img_cover_equator_pulse_1796548446594,
            releaseTitle = "Equator Pulse",
            lyrics = listOf(
                "Nine strings tuned to my grandfather's song,",
                "Echoing stories of where our roots belong.",
                "Pluck the high note, let the low bridge hum,",
                "We carry tomorrow everywhere we come from."
            ),
            storyNote = "Built around a traditional Northern Ugandan adungu riff sampled on vintage tape.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 207.65,
                scaleSemitones = listOf(0, 2, 4, 7, 9, 12),
                patternSteps = listOf(0, 3, 1, 4, 2, 5, 3, 1),
                bassWeight = 0.34f,
                shimmerAmount = 0.52f
            )
        ),
        Track(
            id = "entebbe_sky",
            releaseId = "equator_pulse_ep",
            trackNumber = 3,
            title = "Entebbe Sky",
            durationLabel = "3:02",
            previewDurationSeconds = 34,
            bpm = 106,
            genreTag = "Afro-Pop",
            mood = "Breezy",
            coverResId = R.drawable.img_cover_equator_pulse_1796548446594,
            releaseTitle = "Equator Pulse",
            lyrics = listOf(
                "Touchdown by the lake, warm breeze on my face,",
                "No corner of the planet ever matches this place.",
                "Palm trees swaying beneath an Entebbe sky,",
                "Tell the whole world Kampala's flying high."
            ),
            storyNote = "Written on a flight descending over Lake Victoria back home to Entebbe.",
            musicalProfile = MusicalProfile(
                rootFreqHz = 293.66,
                scaleSemitones = listOf(0, 2, 4, 7, 9, 12, 14),
                patternSteps = listOf(0, 2, 3, 5, 4, 2, 3, 1),
                bassWeight = 0.40f,
                shimmerAmount = 0.38f
            )
        )
    )

    val tourShows = listOf(
        TourShow(
            id = "show_kampala_serena",
            city = "Kampala",
            country = "Uganda",
            venue = "Kampala Serena Hotel • Victoria Hall",
            monthShort = "DEC",
            dayNumber = "19",
            timeLabel = "8:00 PM EAT",
            ticketTier = "UGX 80,000 • VIP Available",
            isFestival = false,
            note = "Kampala Nights Album Live Experience with 10-piece band"
        ),
        TourShow(
            id = "show_jinja_nile",
            city = "Jinja",
            country = "Uganda",
            venue = "Source of the Nile Waterfront Stage",
            monthShort = "DEC",
            dayNumber = "28",
            timeLabel = "6:30 PM EAT",
            ticketTier = "UGX 50,000 • Sunset Pass",
            isFestival = true,
            note = "Headline sunset performance + live adungu showcase"
        ),
        TourShow(
            id = "show_entebbe_gardens",
            city = "Entebbe",
            country = "Uganda",
            venue = "Botanical Gardens Amphitheatre",
            monthShort = "JAN",
            dayNumber = "10",
            timeLabel = "5:00 PM EAT",
            ticketTier = "UGX 60,000 • Lawn & Lounge",
            isFestival = false,
            note = "Intimate lakeside acoustic & Afro-soul evening"
        ),
        TourShow(
            id = "show_nairobi_carnivore",
            city = "Nairobi",
            country = "Kenya",
            venue = "Carnivore Grounds • Simba Stage",
            monthShort = "JAN",
            dayNumber = "24",
            timeLabel = "7:30 PM EAT",
            ticketTier = "KES 2,500 • General & Golden Circle",
            isFestival = true,
            note = "East Africa Afro-Fusion Showcase"
        ),
        TourShow(
            id = "show_kigali_arena",
            city = "Kigali",
            country = "Rwanda",
            venue = "BK Arena Pavilion",
            monthShort = "FEB",
            dayNumber = "07",
            timeLabel = "8:00 PM CAT",
            ticketTier = "RWF 15,000 • Early Bird",
            isFestival = false,
            note = "Special guest acoustic ensemble from Kampala"
        )
    )

    fun tracksForRelease(releaseId: String): List<Track> =
        tracks.filter { it.releaseId == releaseId }.sortedBy { it.trackNumber }

    fun releaseById(releaseId: String): MusicRelease? =
        releases.find { it.id == releaseId }

    fun trackById(trackId: String): Track? =
        tracks.find { it.id == trackId }
}
