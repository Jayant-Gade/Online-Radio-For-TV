package com.jay.onlinetvradio.ui

import org.json.JSONObject

data class RadioStation(
    val name: String,
    val iconUrl: String?,
    val link: String,
    val meta: JSONObject
)

data class NowPlayingState(
    val title: String = "Not playing",
    val artist: String = "Not playing",
    val stationName: String = "Not playing",
    val iconUrl: String? = null,
    val isError: Boolean = false,
    val codec: String? = null,
    val bitrate: Int = 0,
    val channels: Int = 0,
    val qualityStatusOverride: String? = "Quality Info",
    val isPlaying: Boolean = false,
    val currentStreamName: String? = null,
    val currentStreamUrl: String? = null
)

data class AppSettings(
    val enableDefaultSection: Boolean = true,
    val enablePlayingGif: Boolean = true,
    val favColumns: Int = 3,
    val enableHttp: Boolean = false,
    val enableHttpOther: Boolean = false,
    val enableLogWindow: Boolean = false
)
