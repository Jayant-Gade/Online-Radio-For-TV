package com.jay.onlinetvradio

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.preference.PreferenceManager
import com.jay.onlinetvradio.ui.AppSettings
import com.jay.onlinetvradio.ui.ChangeServerDialog
import com.jay.onlinetvradio.ui.ConfigStationContextDialog
import com.jay.onlinetvradio.ui.ConfigStationGroup
import com.jay.onlinetvradio.ui.CustomConfigSection
import com.jay.onlinetvradio.ui.CustomSectionConfig
import com.jay.onlinetvradio.ui.FavoritesSection
import com.jay.onlinetvradio.ui.ImportConfigBanner
import com.jay.onlinetvradio.ui.InfoDialog
import com.jay.onlinetvradio.ui.NowPlayingBar
import com.jay.onlinetvradio.ui.NowPlayingState
import com.jay.onlinetvradio.ui.RadioStation
import com.jay.onlinetvradio.ui.SearchDialog
import com.jay.onlinetvradio.ui.SettingsDialog
import com.jay.onlinetvradio.ui.StationContextDialog
import com.jay.onlinetvradio.ui.TopSearchAndSettingsBar
import com.jay.onlinetvradio.ui.theme.AppBackground
import com.jay.onlinetvradio.ui.theme.RadioTheme
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    private val db = DBHelper(this, null)
    private var mediaController: MediaController? = null

    private val stations = mutableStateListOf<RadioStation>()
    private var nowPlaying by mutableStateOf(NowPlayingState())
    private var logMessage by mutableStateOf("")
    private var appSettings by mutableStateOf(AppSettings())
    private var apiServer by mutableStateOf<String?>(null)

    private var showSearchDialog by mutableStateOf(false)
    private var showSettingsDialog by mutableStateOf(false)
    private var contextMenuStation by mutableStateOf<RadioStation?>(null)
    private var configContextGroup by mutableStateOf<ConfigStationGroup?>(null)
    private var changeServerGroup by mutableStateOf<ConfigStationGroup?>(null)
    private var infoDialogMeta by mutableStateOf<JSONObject?>(null)

    private var customConfig by mutableStateOf<CustomSectionConfig?>(null)
    private val selectedServers = mutableStateMapOf<String, Int>()

    private val importConfigLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importConfigFromUri(uri)
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val prefs = PreferenceManager.getDefaultSharedPreferences(this)
            val enableHttp = prefs.getBoolean("enable_http_other", false)
            val url = chain.request().url
            if (!enableHttp && url.scheme.equals("http", ignoreCase = true)) {
                throw IOException("HTTP traffic disabled by user")
            }
            chain.proceed(chain.request())
        }
        .build()

    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        loadSettings()
        loadDynamicStations()
        loadCustomConfig()
        initApiServer()
        markFirstRun()
        registerPlayerEvents()

        setContent {
            RadioTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppBackground)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(1.dp)
                ) {
                    TopSearchAndSettingsBar(
                        onSearchClick = { showSearchDialog = true },
                        onSettingsClick = { showSettingsDialog = true }
                    )

                    if (appSettings.enableDefaultSection) {
                        val cfg = customConfig
                        if (cfg == null) {
                            ImportConfigBanner(
                                onImportClick = {
                                    importConfigLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            )
                        } else {
                            CustomConfigSection(
                                config = cfg,
                                configColumns = appSettings.configColumns,
                                selectedServers = selectedServers,
                                currentStreamUrl = nowPlaying.currentStreamUrl,
                                isPlaying = nowPlaying.isPlaying,
                                onStationClick = { group, serverIdx ->
                                    val server = group.activeServer(serverIdx)
                                    playStationDirect(group.displayName(serverIdx), server.iconUrl, server.streamUrl)
                                },
                                onStationLongClick = { group, _ ->
                                    configContextGroup = group
                                }
                            )
                        }
                    }

                    FavoritesSection(
                        stations = stations,
                        columns = appSettings.favColumns,
                        currentStreamUrl = nowPlaying.currentStreamUrl,
                        isPlaying = nowPlaying.isPlaying,
                        onStationClick = { station ->
                            playStationDirect(station.name, station.iconUrl, station.link)
                        },
                        onStationLongClick = { station ->
                            contextMenuStation = station
                        },
                        modifier = Modifier.weight(1f)
                    )

                    NowPlayingBar(
                        state = nowPlaying,
                        enablePlayingGif = appSettings.enablePlayingGif,
                        logMessage = logMessage,
                        enableLogWindow = appSettings.enableLogWindow
                    )
                }

                if (showSearchDialog) {
                    SearchDialog(
                        apiServer = apiServer,
                        okHttpClient = okHttpClient,
                        onSelect = { stationJson ->
                            val name = stationJson.getString("name")
                            val link = stationJson.getString("url_resolved")
                            val iconUrl = stationJson.optString("favicon", "").ifBlank { null }
                            addDynamicStation(name, iconUrl, link, stationJson)
                        },
                        onDismiss = { showSearchDialog = false }
                    )
                }

                if (showSettingsDialog) {
                    SettingsDialog(
                        settings = appSettings,
                        onUpdate = { updated ->
                            saveSettings(updated)
                        },
                        onDismiss = { showSettingsDialog = false }
                    )
                }

                contextMenuStation?.let { station ->
                    StationContextDialog(
                        station = station,
                        onPlay = {
                            playStationDirect(station.name, station.iconUrl, station.link)
                        },
                        onDelete = {
                            removeDynamicStation(station.link)
                        },
                        onInfo = {
                            infoDialogMeta = station.meta
                        },
                        onDismiss = { contextMenuStation = null }
                    )
                }

                infoDialogMeta?.let { meta ->
                    InfoDialog(
                        station = meta,
                        onDismiss = { infoDialogMeta = null }
                    )
                }

                configContextGroup?.let { group ->
                    val idx = selectedServers[group.name] ?: 0
                    val server = group.activeServer(idx)
                    ConfigStationContextDialog(
                        group = group,
                        selectedIndex = idx,
                        onPlay = {
                            playStationDirect(group.displayName(idx), server.iconUrl, server.streamUrl)
                        },
                        onChangeServer = {
                            changeServerGroup = group
                        },
                        onInfo = {
                            infoDialogMeta = group.toMetaJson(idx)
                        },
                        onDismiss = { configContextGroup = null }
                    )
                }

                changeServerGroup?.let { group ->
                    val currentIdx = selectedServers[group.name] ?: 0
                    ChangeServerDialog(
                        group = group,
                        selectedIndex = currentIdx,
                        onSelectServer = { newIdx ->
                            val oldDisplayName = group.displayName(currentIdx)
                            saveSelectedServer(group.name, newIdx)
                            val newServer = group.activeServer(newIdx)
                            if (nowPlaying.currentStreamName == oldDisplayName ||
                                nowPlaying.currentStreamName == group.name
                            ) {
                                playStationDirect(
                                    group.displayName(newIdx),
                                    newServer.iconUrl,
                                    newServer.streamUrl
                                )
                            }
                        },
                        onDismiss = { changeServerGroup = null }
                    )
                }
            }
        }
    }

    private fun loadSettings() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        appSettings = AppSettings(
            enableDefaultSection = prefs.getBoolean("enable_default_section", true),
            enablePlayingGif = prefs.getBoolean("enable_playing_gif", true),
            favColumns = prefs.getString("fav_columns", "3")?.toIntOrNull() ?: 3,
            configColumns = prefs.getInt("config_columns", 0),
            swapSections = prefs.getBoolean("swap_sections", false),
            enableHttp = prefs.getBoolean("enable_http", false),
            enableHttpOther = prefs.getBoolean("enable_http_other", false),
            enableLogWindow = prefs.getBoolean("enable_log_window", false)
        )
    }

    private fun saveSettings(updated: AppSettings) {
        appSettings = updated
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit {
            putBoolean("enable_default_section", updated.enableDefaultSection)
            putBoolean("enable_playing_gif", updated.enablePlayingGif)
            putString("fav_columns", updated.favColumns.toString())
            putInt("config_columns", updated.configColumns)
            putBoolean("swap_sections", updated.swapSections)
            putBoolean("enable_http", updated.enableHttp)
            putBoolean("enable_http_other", updated.enableHttpOther)
            putBoolean("enable_log_window", updated.enableLogWindow)
        }
    }

    private fun loadCustomConfig() {
        val stationPrefs = getSharedPreferences("stations_prefs", MODE_PRIVATE)
        val rawJson = stationPrefs.getString("custom_config_json", null) ?: return
        try {
            val parsed = CustomSectionConfig.fromJson(rawJson)
            customConfig = parsed
            selectedServers.clear()
            parsed.stations.forEach { group ->
                val savedIdx = stationPrefs.getInt("config_selected_server_${group.name}", 0)
                selectedServers[group.name] = savedIdx.coerceIn(0, (group.servers.size - 1).coerceAtLeast(0))
            }
        } catch (e: Exception) {
            Log.e("ConfigImport", "Failed to load saved config", e)
        }
    }

    private fun saveSelectedServer(stationName: String, index: Int) {
        selectedServers[stationName] = index
        val stationPrefs = getSharedPreferences("stations_prefs", MODE_PRIVATE)
        stationPrefs.edit {
            putInt("config_selected_server_$stationName", index)
        }
    }

    private fun importConfigFromUri(uri: Uri) {
        try {
            val json = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IOException("Unable to read selected file")
            val parsed = CustomSectionConfig.fromJson(json)
            val stationPrefs = getSharedPreferences("stations_prefs", MODE_PRIVATE)
            stationPrefs.edit {
                putString("custom_config_json", json)
            }
            customConfig = parsed
            selectedServers.clear()
            parsed.stations.forEach { group ->
                val savedIdx = stationPrefs.getInt("config_selected_server_${group.name}", 0)
                selectedServers[group.name] = savedIdx.coerceIn(0, (group.servers.size - 1).coerceAtLeast(0))
            }
            Toast.makeText(
                this,
                "Imported \"${parsed.sectionTitle}\" (${parsed.stations.size} stations)",
                Toast.LENGTH_LONG
            ).show()
            log("Imported config: ${parsed.sectionTitle}")
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid config file: ${e.message}", Toast.LENGTH_LONG).show()
            log("Config import failed: ${e.message}")
        }
    }

    private fun clearCustomConfig() {
        val stationPrefs = getSharedPreferences("stations_prefs", MODE_PRIVATE)
        stationPrefs.edit {
            remove("custom_config_json")
        }
        customConfig = null
        selectedServers.clear()
        Toast.makeText(this, "Imported config removed", Toast.LENGTH_SHORT).show()
        log("Removed imported config")
    }

    private fun markFirstRun() {
        val prefs = getSharedPreferences("stations_prefs", MODE_PRIVATE)
        prefs.edit { putBoolean("is_first_run", false) }
    }

    private fun initApiServer() {
        val servers = listOf(
            "de1.api.radio-browser.info", "fi1.api.radio-browser.info",
            "fr1.api.radio-browser.info", "nl1.api.radio-browser.info"
        )
        thread {
            for (server in servers) {
                try {
                    val url = "https://$server/json/stats"
                    val response = okHttpClient.newCall(Request.Builder().url(url).build()).execute()
                    if (response.isSuccessful) {
                        apiServer = server
                        log("Using API: $server")
                        break
                    }
                } catch (_: Exception) {
                }
            }
            if (apiServer == null) log("All servers failed")
        }
    }

    private fun registerPlayerEvents() {
        PlayerEvents.onQualityUpdate = { codec, bitrate, channel ->
            runOnUiThread {
                nowPlaying = nowPlaying.copy(
                    codec = codec ?: nowPlaying.codec,
                    bitrate = if (bitrate > 0) bitrate else nowPlaying.bitrate,
                    channels = if (channel > 0) channel else nowPlaying.channels,
                    qualityStatusOverride = null
                )
            }
            Log.d("ExoPlayer", "Audio bitrate: ${bitrate / 1000} kbps, Codec: $codec, Channels: $channel")
        }

        PlayerEvents.onPlayerError = { error ->
            runOnUiThread {
                val httpOn = PreferenceManager.getDefaultSharedPreferences(this)
                    .getBoolean("enable_http", false)
                val scheme = nowPlaying.currentStreamUrl?.toUri()?.scheme?.lowercase()
                if (scheme != "http" || httpOn) {
                    log("Error: ${error.message}")
                    nowPlaying = nowPlaying.copy(
                        stationName = getString(R.string.error),
                        isError = true,
                        isPlaying = false
                    )
                }
            }
        }

        PlayerEvents.onPlayingUpdate = { isPlaying ->
            runOnUiThread {
                nowPlaying = nowPlaying.copy(isPlaying = isPlaying)
                val displayName = nowPlaying.currentStreamName?.substringBefore("+")
                log(if (isPlaying) "Playing: $displayName" else "Paused: $displayName")
            }
        }

        PlayerEvents.onMetadataUpdate = { entry ->
            runOnUiThread {
                if (entry.isNullOrEmpty()) {
                    nowPlaying = nowPlaying.copy(title = "Unknown", artist = "Unknown")
                } else {
                    nowPlaying = nowPlaying.copy(
                        title = entry.substringAfter(" - "),
                        artist = entry.substringBefore(" - ")
                    )
                }
            }
        }

        PlayerEvents.onBitrateUpdate = { bitrate ->
            runOnUiThread {
                if (bitrate > 0) {
                    nowPlaying = nowPlaying.copy(
                        bitrate = bitrate,
                        qualityStatusOverride = null
                    )
                }
            }
            Log.d("Exodata", "bitrate is $bitrate")
        }
    }

    private fun loadDynamicStations() {
        stations.clear()
        val cursor = db.getStationsDB()
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.NAME_COL))
                    val iconUrl = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.ICONURL_COL))
                    val link = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.LINK_COL))
                    val meta = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.META_COL))
                    stations.add(RadioStation(name, iconUrl.ifBlank { null }, link, JSONObject(meta)))
                } while (cursor.moveToNext())
            }
        }
    }

    private fun addDynamicStation(
        name: String,
        iconUrl: String?,
        link: String,
        meta: JSONObject
    ) {
        if (db.isStationExists(link)) {
            log("Station already added: $name")
            return
        }
        db.addStationDB(name, iconUrl, link, meta)
        stations.add(RadioStation(name, iconUrl, link, meta))
        Toast.makeText(this, "Station added to Favorite", Toast.LENGTH_LONG).show()
    }

    private fun removeDynamicStation(link: String) {
        val name = db.removeStationsDB(link)
        stations.removeAll { it.link == link }
        Toast.makeText(this, "Station \"$name\" removed from Favorite", Toast.LENGTH_LONG).show()
        log("Removed station with name: $name")
    }

    @OptIn(UnstableApi::class)
    private fun playStationDirect(name: String, iconUrl: String?, streamUrl: String) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val httpOn = prefs.getBoolean("enable_http", false)
        val connectionType = streamUrl.toUri().scheme?.lowercase()
        val controller = mediaController

        if (nowPlaying.currentStreamName == name && controller != null) {
            if (controller.isPlaying) {
                controller.pause()
                nowPlaying = nowPlaying.copy(isPlaying = false)
                log("Paused: ${name.substringBefore("+")}")
            } else if (connectionType == "http" && !httpOn) {
                nowPlaying = nowPlaying.copy(title = "...", artist = "...", isPlaying = false)
            } else {
                controller.play()
                nowPlaying = nowPlaying.copy(isPlaying = true)
                log("Playing: ${name.substringBefore("+")}")
            }
            return
        }

        nowPlaying = nowPlaying.copy(
            title = "...",
            artist = "...",
            codec = null,
            bitrate = 0,
            channels = 0,
            qualityStatusOverride = "Loading...",
            isError = false
        )

        lifecycleScope.launch {
            try {
                val activeController = mediaController ?: run {
                    val sessionToken = SessionToken(
                        this@MainActivity,
                        ComponentName(this@MainActivity, PlaybackService::class.java)
                    )
                    MediaController.Builder(this@MainActivity, sessionToken).buildAsync().await()
                        .also { mediaController = it }
                }

                val mediaItem = MediaItem.Builder()
                    .setUri(streamUrl.toUri())
                    .setMediaId("radio-001")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(name.substringBefore("+"))
                            .setArtworkUri(iconUrl?.run(Uri::parse))
                            .setStation(name)
                            .build()
                    ).build()

                activeController.setMediaItem(mediaItem)

                nowPlaying = nowPlaying.copy(
                    currentStreamName = name,
                    currentStreamUrl = streamUrl,
                    stationName = name.substringBefore("+"),
                    iconUrl = iconUrl,
                    isError = false
                )

                if (connectionType == "http" && !httpOn) {
                    nowPlaying = nowPlaying.copy(
                        qualityStatusOverride = "HTTP playback blocked by settings",
                        isPlaying = false
                    )
                    log("HTTP playback blocked by settings")
                } else {
                    log("Playing: ${name.substringBefore("+")}")
                    activeController.play()
                }
            } catch (e: Exception) {
                log("Error: ${e.message}")
                nowPlaying = nowPlaying.copy(
                    stationName = getString(R.string.error),
                    isError = true,
                    isPlaying = false
                )
            }
        }
    }

    private fun log(msg: String) {
        runOnUiThread {
            logMessage = msg
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaController?.release()
        mediaController = null
    }
}
