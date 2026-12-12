package com.jay.onlinetvradio.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.jay.onlinetvradio.R
import com.jay.onlinetvradio.ui.theme.AppBackground
import com.jay.onlinetvradio.ui.theme.DividerWhite
import com.jay.onlinetvradio.ui.theme.PlayingGlowCenter
import com.jay.onlinetvradio.ui.theme.PlayingGlowEnd
import com.jay.onlinetvradio.ui.theme.PlayingGlowStart
import com.jay.onlinetvradio.ui.theme.QualityCyan
import com.jay.onlinetvradio.ui.theme.SearchBarBackground
import com.jay.onlinetvradio.ui.theme.SearchBarFocused
import com.jay.onlinetvradio.ui.theme.SearchPlaceholderText
import com.jay.onlinetvradio.ui.theme.SectionBorder
import com.jay.onlinetvradio.ui.theme.SectionGradientEnd
import com.jay.onlinetvradio.ui.theme.SectionGradientStart
import com.jay.onlinetvradio.ui.theme.SectionHeadingText
import com.jay.onlinetvradio.ui.theme.StationBorderFocused
import com.jay.onlinetvradio.ui.theme.StationBorderUnfocused
import com.jay.onlinetvradio.ui.theme.StationCardInner
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun TopSearchAndSettingsBar(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        var searchFocused by remember { mutableStateOf(false) }
        val searchShape = RoundedCornerShape(24.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(searchShape)
                .background(if (searchFocused) SearchBarFocused else SearchBarBackground)
                .onFocusChanged { searchFocused = it.isFocused }
                .combinedClickable(onClick = onSearchClick)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(searchShape)
                    .background(SearchBarBackground)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.search_icon),
                    contentDescription = "Search",
                    modifier = Modifier
                        .size(40.dp)
                        .padding(5.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "Search Station Name...",
                    color = SearchPlaceholderText,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        var settingsFocused by remember { mutableStateOf(false) }
        val settingsShape = RoundedCornerShape(24.dp)

        Box(
            modifier = Modifier
                .height(46.dp)
                .clip(settingsShape)
                .background(if (settingsFocused) SearchBarFocused else SearchBarBackground)
                .onFocusChanged { settingsFocused = it.isFocused }
                .combinedClickable(onClick = onSettingsClick)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(settingsShape)
                    .background(SearchBarBackground)
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.setting_icon),
                    contentDescription = "Settings",
                    modifier = Modifier
                        .size(34.dp)
                        .padding(3.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun ImportConfigBanner(
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp)
             .padding(top = 5.dp)
            .clip(shape)
            .background(if (focused) StationBorderFocused else SectionGradientStart)
            .border(1.dp, if (focused) Color.White else SectionBorder, shape)
            .onFocusChanged { focused = it.isFocused }
            .combinedClickable(onClick = onImportClick)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Import",
            tint = SectionHeadingText,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(32.dp)
        )
        Text(
            text = "Import Station Set (.json)",
            color = SectionHeadingText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    iconUrl: String? = null,
    showStarIcon: Boolean = false
) {
    Box(
        modifier = Modifier
            .padding(start = 4.dp)
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        if (showStarIcon) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = title,
                tint = SectionHeadingText,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(28.dp)
            )
        } else if (!iconUrl.isNullOrBlank()) {
            AsyncImage(
                model = iconUrl,
                contentDescription = title,
                placeholder = painterResource(id = R.drawable.radio),
                error = painterResource(id = R.drawable.radio),
                fallback = painterResource(id = R.drawable.radio),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(28.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        Text(
            text = title,
            color = SectionHeadingText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
        )
    }
}

@Composable
fun CustomConfigSection(
    config: CustomSectionConfig,
    configColumns: Int,
    selectedServers: Map<String, Int>,
    currentStreamUrl: String?,
    isPlaying: Boolean,
    onStationClick: (ConfigStationGroup, Int) -> Unit,
    onStationLongClick: (ConfigStationGroup, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(config, configColumns) {
        if (configColumns <= 0) {
            config.stations
                .groupBy { it.row }
                .toSortedMap()
                .values
                .toList()
        } else {
            config.stations.chunked(configColumns.coerceIn(1, 5))
        }
    }
    val sectionShape = RoundedCornerShape(6.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clip(sectionShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(SectionGradientStart, SectionGradientEnd),
                    start = Offset.Zero,
                    end = Offset(1000f, 1000f)
                )
            )
            .border(width = 1.dp, color = SectionBorder, shape = sectionShape)
            .padding(horizontal = 5.dp)
            .padding(bottom = 8.dp)
    ) {
        SectionHeader(
            title = config.sectionTitle,
            iconUrl = config.sectionIconUrl
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(rows) { rowGroups ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowGroups.forEach { group ->
                        val serverIdx = selectedServers[group.name] ?: 0
                        val activeServer = group.activeServer(serverIdx)
                        val displayStation = RadioStation(
                            name = group.displayName(serverIdx),
                            iconUrl = activeServer.iconUrl,
                            link = activeServer.streamUrl,
                            meta = group.toMetaJson(serverIdx)
                        )
                        val isCurrent = currentStreamUrl != null && activeServer.streamUrl == currentStreamUrl
                        StationButton(
                            station = displayStation,
                            isCurrentStation = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            onClick = { onStationClick(group, serverIdx) },
                            onLongClick = { onStationLongClick(group, serverIdx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesSection(
    stations: List<RadioStation>,
    columns: Int,
    currentStreamUrl: String?,
    isPlaying: Boolean,
    onStationClick: (RadioStation) -> Unit,
    onStationLongClick: (RadioStation) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeColumns = columns.coerceIn(1, 5)
    val stationSnapshot = stations.toList()
    val rows = remember(stationSnapshot, safeColumns) { stationSnapshot.chunked(safeColumns) }
    val sectionShape = RoundedCornerShape(6.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clip(sectionShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(SectionGradientStart, SectionGradientEnd),
                    start = Offset.Zero,
                    end = Offset(1000f, 1000f)
                )
            )
            .border(width = 1.dp, color = SectionBorder, shape = sectionShape)
            .padding(horizontal = 5.dp)
            .padding(bottom = 10.dp)
    ) {
        SectionHeader(
            title = "Favorites/Recents",
            showStarIcon = true
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rows) { rowStations ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowStations.forEach { station ->
                        val isCurrent = currentStreamUrl != null && station.link == currentStreamUrl
                        StationButton(
                            station = station,
                            isCurrentStation = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            onClick = { onStationClick(station) },
                            onLongClick = { onStationLongClick(station) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StationButton(
    station: RadioStation,
    isCurrentStation: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val outerShape = RoundedCornerShape(5.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "playingGlow")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glowSweep"
    )

    BoxWithConstraints(
        modifier = modifier
            .height(46.dp)
            .clip(outerShape)
            .background(if (isFocused) StationBorderFocused else StationBorderUnfocused)
            .onFocusChanged { isFocused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Menu) {
                    onLongClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        if (isCurrentStation) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val offsetX = if (isPlaying) animProgress * widthPx else 0f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(offsetX.roundToInt(), 0) }
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(PlayingGlowStart, PlayingGlowCenter, PlayingGlowEnd),
                            start = Offset(0f, constraints.maxHeight.toFloat()),
                            end = Offset(widthPx, 0f)
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(outerShape)
                .background(StationCardInner)
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = station.iconUrl?.takeIf { it.isNotBlank() },
                contentDescription = station.name,
                placeholder = painterResource(id = R.drawable.radio),
                error = painterResource(id = R.drawable.radio),
                fallback = painterResource(id = R.drawable.radio),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Text(
                text = station.name,
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )
        }
    }
}

@Composable
fun NowPlayingBar(
    state: NowPlayingState,
    enablePlayingGif: Boolean,
    logMessage: String,
    enableLogWindow: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.isError) {
                Image(
                    painter = painterResource(id = android.R.drawable.ic_delete),
                    contentDescription = "Error",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(88.dp)
                )
            } else {
                AsyncImage(
                    model = state.iconUrl?.takeIf { it.isNotBlank() },
                    contentDescription = state.stationName,
                    placeholder = painterResource(id = R.drawable.radio),
                    error = painterResource(id = R.drawable.radio),
                    fallback = painterResource(id = R.drawable.radio),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(88.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.Center
            ) {
                MarqueeInfoRow(
                    emoji = "\uD83D\uDCBF", // 💿
                    text = state.title,
                    fontSize = 18.sp,
                    selectable = true
                )
                MarqueeInfoRow(
                    emoji = "\uD83D\uDC64", // 👤
                    text = state.artist,
                    fontSize = 18.sp,
                    selectable = true
                )
                MarqueeInfoRow(
                    emoji = "\uD83D\uDCFB", // 📻
                    text = state.stationName,
                    fontSize = 16.sp,
                    selectable = false
                )
                QualityInfoRow(state = state)
            }

            if (enablePlayingGif) {
                PlayingNotesAnimation(
                    isPlaying = state.isPlaying,
                    modifier = Modifier.size(90.dp)
                )
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = DividerWhite
        )

        if (enableLogWindow) {
            Text(
                text = logMessage,
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppBackground)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarqueeInfoRow(
    emoji: String,
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    selectable: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            fontSize = 18.sp,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val textContent: @Composable () -> Unit = {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = fontSize,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee()
                )
            }
            if (selectable) {
                SelectionContainer { textContent() }
            } else {
                textContent()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QualityInfoRow(state: NowPlayingState) {
    val qualityText = remember(state.codec, state.bitrate, state.channels, state.qualityStatusOverride) {
        if (state.qualityStatusOverride != null) {
            state.qualityStatusOverride
        } else {
            buildString {
                if (!state.codec.isNullOrEmpty()) {
                    append("Codec:${state.codec} | ")
                }
                if (state.bitrate > 0) {
                    append("Bitrate:${state.bitrate}kbps | ")
                }
                if (state.channels > 0) {
                    when (state.channels) {
                        1 -> append("Channels:1 (Mono)")
                        2 -> append("Channels:2 (Stereo)")
                        else -> append("Channels:${state.channels}")
                    }
                }
            }.ifEmpty { "Quality Info" }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = " \u2699\uFE0F", // ⚙️
            fontSize = 12.sp,
            maxLines = 1
        )
        Text(
            text = qualityText,
            color = QualityCyan,
            fontSize = 12.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .basicMarquee()
        )
    }
}

@Composable
private fun PlayingNotesAnimation(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = System.nanoTime()
        while (isActive) {
            androidx.compose.runtime.withFrameNanos { now ->
                val dtMs = (now - lastNanos) / 1_000_000f
                lastNanos = now
                phase = (phase + dtMs / 1000f) % 1f
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.clip(RoundedCornerShape(4.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val offset1 = (-widthPx) + (phase * widthPx)
        val offset2 = phase * widthPx

        Image(
            painter = painterResource(id = R.drawable.playing),
            contentDescription = "Playback status",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offset1.roundToInt(), 0) }
        )
        Image(
            painter = painterResource(id = R.drawable.playing),
            contentDescription = "Playback status",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offset2.roundToInt(), 0) }
        )
    }
}
