package com.jay.onlinetvradio.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.jay.onlinetvradio.R
import com.jay.onlinetvradio.ui.theme.DividerWhite
import com.jay.onlinetvradio.ui.theme.InfoDialogBorder
import com.jay.onlinetvradio.ui.theme.InfoDialogGradientCenter
import com.jay.onlinetvradio.ui.theme.InfoDialogGradientStart
import com.jay.onlinetvradio.ui.theme.SearchBarBackground
import com.jay.onlinetvradio.ui.theme.SearchBarFocused
import com.jay.onlinetvradio.ui.theme.SearchDialogGradientEnd
import com.jay.onlinetvradio.ui.theme.SearchPlaceholderText
import com.jay.onlinetvradio.ui.theme.SectionBorder
import com.jay.onlinetvradio.ui.theme.SectionGradientStart
import com.jay.onlinetvradio.ui.theme.SectionHeadingText
import com.jay.onlinetvradio.ui.theme.StationBorderFocused
import com.jay.onlinetvradio.ui.theme.StationBorderUnfocused
import com.jay.onlinetvradio.ui.theme.StationCardInner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

@Composable
fun StationContextDialog(
    station: RadioStation,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = station.name,
                color = SectionHeadingText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)
            DialogActionItem(label = "Play", onClick = {
                onPlay()
                onDismiss()
            })
            DialogActionItem(label = "Delete", onClick = {
                onDelete()
                onDismiss()
            })
            DialogActionItem(label = "Info", onClick = {
                onDismiss()
                onInfo()
            })
        }
    }
}

@Composable
fun ConfigStationContextDialog(
    group: ConfigStationGroup,
    selectedIndex: Int,
    onPlay: () -> Unit,
    onChangeServer: () -> Unit,
    onInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = group.displayName(selectedIndex),
                color = SectionHeadingText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)
            DialogActionItem(label = "Play", onClick = {
                onPlay()
                onDismiss()
            })
            if (group.servers.size > 1) {
                DialogActionItem(label = "Change Server", onClick = {
                    onDismiss()
                    onChangeServer()
                })
            }
            DialogActionItem(label = "Info", onClick = {
                onDismiss()
                onInfo()
            })
        }
    }
}

@Composable
fun ChangeServerDialog(
    group: ConfigStationGroup,
    selectedIndex: Int,
    onSelectServer: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Change Server - ${group.name}",
                color = SectionHeadingText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)

            group.servers.forEachIndexed { index, server ->
                val baseLabel = server.subname.ifBlank { "Server ${index + 1}" }
                val details = listOf(server.language, server.country)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                val fullLabel = buildString {
                    append(baseLabel)
                    if (details.isNotEmpty()) append(" ($details)")
                    if (index == selectedIndex) append(" ✓")
                }
                DialogActionItem(
                    label = fullLabel,
                    onClick = {
                        onSelectServer(index)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun SectionSettingsDialog(
    isCustomSection: Boolean,
    sectionTitle: String,
    currentColumns: Int,
    swapSections: Boolean,
    onSelectColumns: (Int) -> Unit,
    onToggleSwap: (Boolean) -> Unit,
    onReimportConfig: (() -> Unit)? = null,
    onClearConfig: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 540.dp)
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$sectionTitle Settings",
                color = SectionHeadingText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)

            Text(
                text = "Column Count",
                color = SectionHeadingText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (isCustomSection) {
                DialogActionItem(
                    label = "Default (Config Rows)" + if (currentColumns <= 0) " ✓" else "",
                    onClick = { onSelectColumns(0) }
                )
            }
            (1..5).forEach { count ->
                DialogActionItem(
                    label = "$count Column" + if (currentColumns == count) " ✓" else "",
                    onClick = { onSelectColumns(count) }
                )
            }

            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)

            SettingSwitchRow(
                title = "Swap Section Position",
                summary = if (swapSections) "Custom section is below Favorites/Recents." else "Custom section is above Favorites/Recents.",
                checked = swapSections,
                onCheckedChange = onToggleSwap
            )

            if (isCustomSection) {
                HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)
                if (onReimportConfig != null) {
                    DialogActionItem(
                        label = "Import / Replace Config (.json)",
                        onClick = {
                            onDismiss()
                            onReimportConfig()
                        }
                    )
                }
                if (onClearConfig != null) {
                    DialogActionItem(
                        label = "Remove Imported Config",
                        onClick = {
                            onClearConfig()
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogActionItem(
    label: String,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) StationBorderFocused else StationCardInner)
            .border(1.dp, if (focused) Color.White else StationBorderUnfocused, shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 16.sp
        )
    }
}

@Composable
fun InfoDialog(
    station: JSONObject,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    val infoText = remember(station) {
        buildString {
            append("Name: ${station.optString("name")}\n")
            append("Country: ${station.optString("countrycode")}\n")
            append("Tags: ${station.optString("tags")}\n")
            append("Language: ${station.optString("languagecodes")}")
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart),
                        start = Offset.Zero,
                        end = Offset(800f, 800f)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = station.optString("favicon").takeIf { it.isNotBlank() },
                contentDescription = station.optString("name"),
                placeholder = painterResource(id = R.drawable.radio),
                error = painterResource(id = R.drawable.radio),
                fallback = painterResource(id = R.drawable.radio),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            SelectionContainer {
                Text(
                    text = infoText,
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SearchDialog(
    apiServer: String?,
    okHttpClient: OkHttpClient,
    onSelect: (JSONObject) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf(TextFieldValue("")) }
    var results by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var isResultFocused by remember { mutableStateOf(false) }
    val firstResultFocus = remember { FocusRequester() }
    val inputFocus = remember { FocusRequester() }
    val searchButtonFocus = remember { FocusRequester() }
    var requestFocusOnLoad by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            inputFocus.requestFocus()
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(results, requestFocusOnLoad) {
        if (requestFocusOnLoad && results.isNotEmpty()) {
            requestFocusOnLoad = false
            try {
                firstResultFocus.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    fun performSearch() {
        val trimmed = query.text.trim()
        if (trimmed.isBlank()) return
        val server = apiServer
        if (server == null) {
            Toast.makeText(context, "Search Failed", Toast.LENGTH_SHORT).show()
            return
        }
        isSearching = true
        scope.launch {
            try {
                val encodedQuery = withContext(Dispatchers.IO) {
                    URLEncoder.encode(trimmed, "UTF-8")
                }
                val url = "https://$server/json/stations/search?limit=10&name=$encodedQuery&hidebroken=true"
                val body = withContext(Dispatchers.IO) {
                    val response = okHttpClient.newCall(Request.Builder().url(url).build()).execute()
                    if (!response.isSuccessful) null else response.body.string()
                }
                if (body.isNullOrEmpty()) {
                    Toast.makeText(context, "Search Failed", Toast.LENGTH_SHORT).show()
                } else if (body == "[]") {
                    Toast.makeText(context, "No Result Found", Toast.LENGTH_SHORT).show()
                    results = emptyList()
                } else {
                    val arr = JSONArray(body)
                    val list = MutableList(arr.length()) { i -> arr.getJSONObject(i) }
                    results = list
                    requestFocusOnLoad = true
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isSearching = false
            }
        }
    }

    val dialogShape = RoundedCornerShape(25.dp)
    Dialog(
        onDismissRequest = {
            if (isResultFocused) {
                isResultFocused = false
                try {
                    inputFocus.requestFocus()
                } catch (_: Exception) {
                }
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 520.dp)
                .clip(dialogShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(SectionGradientStart, SearchDialogGradientEnd),
                        start = Offset.Zero,
                        end = Offset(1000f, 1000f)
                    )
                )
                .border(1.dp, SectionBorder, dialogShape)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SearchBarBackground)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_station_placeholder),
                            color = SearchPlaceholderText
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { performSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(inputFocus)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.Enter, Key.NumPadEnter -> {
                                        performSearch()
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        if (results.isNotEmpty()) {
                                            try {
                                                firstResultFocus.requestFocus()
                                            } catch (_: Exception) {
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    Key.DirectionRight -> {
                                        if (query.selection.collapsed && query.selection.end >= query.text.length) {
                                            try {
                                                searchButtonFocus.requestFocus()
                                            } catch (_: Exception) {
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                )

                Spacer(modifier = Modifier.width(6.dp))

                var btnFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .focusRequester(searchButtonFocus)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (btnFocused) SearchBarFocused else SearchBarBackground)
                        .onFocusChanged { btnFocused = it.isFocused }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown && results.isNotEmpty()) {
                                try {
                                    firstResultFocus.requestFocus()
                                } catch (_: Exception) {
                                }
                                true
                            } else {
                                false
                            }
                        }
                        .clickable(onClick = { performSearch() })
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.search),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isSearching) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isResultFocused = it.hasFocus },
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(results) { index, station ->
                    SearchStationRow(
                        station = station,
                        onClick = {
                            onSelect(station)
                            onDismiss()
                        },
                        modifier = Modifier
                            .then(if (index == 0) Modifier.focusRequester(firstResultFocus) else Modifier)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown) {
                                    when {
                                        event.key == Key.Back || event.key == Key.Escape -> {
                                            try {
                                                inputFocus.requestFocus()
                                            } catch (_: Exception) {
                                            }
                                            true
                                        }
                                        index == 0 && event.key == Key.DirectionUp -> {
                                            try {
                                                inputFocus.requestFocus()
                                            } catch (_: Exception) {
                                            }
                                            true
                                        }
                                        else -> false
                                    }
                                } else {
                                    false
                                }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchStationRow(
    station: JSONObject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(5.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) StationBorderFocused else StationBorderUnfocused)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = station.optString("favicon").takeIf { it.isNotBlank() },
            contentDescription = station.optString("name"),
            placeholder = painterResource(id = R.drawable.radio),
            error = painterResource(id = R.drawable.radio),
            fallback = painterResource(id = R.drawable.radio),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = station.optString("name"),
            color = Color.White,
            fontSize = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onUpdate: (AppSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    var showColumnsPicker by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(15.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 560.dp)
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(InfoDialogGradientStart, InfoDialogGradientCenter, InfoDialogGradientStart),
                        start = Offset.Zero,
                        end = Offset(800f, 800f)
                    )
                )
                .border(1.dp, InfoDialogBorder, shape)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Settings",
                color = SectionHeadingText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(color = DividerWhite, thickness = 0.5.dp)

            SettingSwitchRow(
                title = "Enable Custom Station Set Section",
                summary = "Show Import Station Set button / imported section above Favorites.",
                checked = settings.enableDefaultSection,
                onCheckedChange = { onUpdate(settings.copy(enableDefaultSection = it)) }
            )
            SettingSwitchRow(
                title = "Enable Playing gif in right of now playing",
                summary = "Show animated music notes while playing.",
                checked = settings.enablePlayingGif,
                onCheckedChange = { onUpdate(settings.copy(enablePlayingGif = it)) }
            )
            SettingClickRow(
                title = "Number of Favorite stations per row",
                summary = "${settings.favColumns} Column",
                onClick = { showColumnsPicker = true }
            )
            SettingSwitchRow(
                title = "Enable HTTP Traffic for Exoplayer",
                summary = "Allow ExoPlayer to load HTTP URLs.",
                checked = settings.enableHttp,
                onCheckedChange = { onUpdate(settings.copy(enableHttp = it)) }
            )
            SettingSwitchRow(
                title = "Enable HTTP Traffic for other resources",
                summary = "Allow other resources to be able to get loaded by HTTP URLs.",
                checked = settings.enableHttpOther,
                onCheckedChange = { onUpdate(settings.copy(enableHttpOther = it)) }
            )
            SettingSwitchRow(
                title = "Enable Log window",
                summary = "Enable Log window at the bottom of screen. (1 line space)",
                checked = settings.enableLogWindow,
                onCheckedChange = { onUpdate(settings.copy(enableLogWindow = it)) }
            )
            SettingClickRow(
                title = "Privacy Policy",
                summary = "Open Privacy Policy in browser",
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, privacyUrl.toUri())
                    context.startActivity(intent)
                }
            )
        }
    }

    if (showColumnsPicker) {
        val pickerShape = RoundedCornerShape(12.dp)
        Dialog(onDismissRequest = { showColumnsPicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(pickerShape)
                    .background(SectionGradientStart)
                    .border(1.dp, InfoDialogBorder, pickerShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Number of Favorite stations per row",
                    color = SectionHeadingText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                (1..5).forEach { count ->
                    DialogActionItem(
                        label = "$count Column" + if (settings.favColumns == count) " ✓" else "",
                        onClick = {
                            onUpdate(settings.copy(favColumns = count))
                            showColumnsPicker = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) StationBorderFocused.copy(alpha = 0.4f) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = summary, color = SearchPlaceholderText, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = StationBorderFocused
            )
        )
    }
}

@Composable
private fun SettingClickRow(
    title: String,
    summary: String,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) StationBorderFocused.copy(alpha = 0.4f) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(text = summary, color = SearchPlaceholderText, fontSize = 12.sp)
    }
}
