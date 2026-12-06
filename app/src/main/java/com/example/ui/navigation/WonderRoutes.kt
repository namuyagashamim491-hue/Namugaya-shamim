package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object MusicRoute

@Serializable
data object ShowsRoute

@Serializable
data object ArtistRoute

@Serializable
data class ReleaseDetailRoute(val releaseId: String)
