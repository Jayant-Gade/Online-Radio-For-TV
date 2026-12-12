package com.jay.onlinetvradio.ui

import org.json.JSONObject

data class RadioStation(
    val name: String,
    val iconUrl: String?,
    val link: String,
    val meta: JSONObject
)

data class ConfigServer(
    val subname: String,
    val iconUrl: String?,
    val streamUrl: String,
    val country: String,
    val tags: String,
    val language: String
)

data class ConfigStationGroup(
    val name: String,
    val row: Int,
    val servers: List<ConfigServer>
) {
    fun activeServer(selectedIndex: Int): ConfigServer {
        val safeIdx = selectedIndex.coerceIn(0, servers.lastIndex)
        return servers[safeIdx]
    }

    fun displayName(selectedIndex: Int): String {
        val server = activeServer(selectedIndex)
        return if (server.subname.isNotBlank()) "$name (${server.subname})" else name
    }

    fun toMetaJson(selectedIndex: Int): JSONObject {
        val server = activeServer(selectedIndex)
        return JSONObject().apply {
            put("name", displayName(selectedIndex))
            put("countrycode", server.country)
            put("tags", server.tags)
            put("languagecodes", server.language)
            put("favicon", server.iconUrl ?: "")
            put("url_resolved", server.streamUrl)
        }
    }
}

data class CustomSectionConfig(
    val sectionTitle: String,
    val sectionIconUrl: String?,
    val stations: List<ConfigStationGroup>
) {
    companion object {
        fun fromJson(jsonString: String): CustomSectionConfig {
            val root = JSONObject(jsonString)
            val title = root.optString("sectionTitle", "Custom Stations").ifBlank { "Custom Stations" }
            val iconUrl = root.optString("sectionIconUrl", root.optString("iconUrl", "")).trim().ifBlank { null }
            val array = root.getJSONArray("stations")

            val grouped = linkedMapOf<String, Pair<Int, MutableList<ConfigServer>>>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                val row = obj.optInt("row", 1).coerceAtLeast(1)
                val server = ConfigServer(
                    subname = obj.optString("subname", "").trim(),
                    iconUrl = obj.optString("iconUrl", "").trim().ifBlank { null },
                    streamUrl = obj.optString("streamUrl", "").trim(),
                    country = obj.optString("country", "").trim(),
                    tags = obj.optString("tags", "").trim(),
                    language = obj.optString("language", "").trim()
                )
                val existing = grouped[name]
                if (existing == null) {
                    grouped[name] = row to mutableListOf(server)
                } else {
                    existing.second.add(server)
                }
            }

            val groups = grouped.map { (name, pair) ->
                ConfigStationGroup(name = name, row = pair.first, servers = pair.second)
            }
            return CustomSectionConfig(sectionTitle = title, sectionIconUrl = iconUrl, stations = groups)
        }
    }
}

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
    val configColumns: Int = 0, // 0 = Default (grouped by config `row`), 1..5 = fixed columns
    val swapSections: Boolean = false,
    val enableHttp: Boolean = false,
    val enableHttpOther: Boolean = false,
    val enableLogWindow: Boolean = false
)
