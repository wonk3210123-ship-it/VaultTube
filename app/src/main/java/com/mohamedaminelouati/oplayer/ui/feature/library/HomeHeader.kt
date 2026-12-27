package com.mohamedaminelouati.oplayer.ui.feature.library

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedaminelouati.oplayer.data.Playlist
import com.mohamedaminelouati.oplayer.data.MediaSortOrder
import com.mohamedaminelouati.oplayer.data.SearchScope
import com.mohamedaminelouati.oplayer.ui.feature.library.components.*
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyBrandPill
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyScreenTitle
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotySectionHeader
import androidx.compose.foundation.pager.PagerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHeader(
    pagerState: PagerState,
    selectedTab: MediaTab,
    onTabSelected: (MediaTab) -> Unit,
    showHistoryTab: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchScope: SearchScope = SearchScope.CURRENT_TYPE,
    onSearchScopeChange: (SearchScope) -> Unit = {},
    isCurrentFolderOpen: Boolean,
    isNavPathOpen: Boolean,
    showFullHistoryScreen: Boolean,
    currentSelectedFolder: String?,
    selectedPlaylistForDetails: Playlist?,
    videoNavPath: String?,
    audioNavPath: String?,
    currentContextKey: String,
    currentSortOrder: MediaSortOrder,
    currentTabViewMode: Int,
    itemCount: Int,
    totalBytes: Long = 0L,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoClick: () -> Unit = {},
    onProfileClick: (() -> Unit)? = null,
    onImportClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    onFoldersClick: () -> Unit = {},
    onFiltersClick: () -> Unit = {},
    filtersActive: Boolean = false,
    defaultSearchScope: SearchScope = SearchScope.CURRENT_TYPE,
    onSortOrderSelected: (String, String) -> Unit = { _, _ -> },
    onViewModeSelected: (String, Int) -> Unit = { _, _ -> },
    onClearAllHistory: () -> Unit = {},
    isSelectionMode: Boolean = false,
    selectedCount: Int = 0,
    totalCount: Int = 0,
    onClearSelection: () -> Unit = {},
    onSelectAllToggle: () -> Unit = {},
    isAllSelected: Boolean = false,
    onNewPlaylistClick: (() -> Unit)? = null
) {
    var showFilterMenu by remember { mutableStateOf(false) }
    val isLibraryTab = selectedTab == MediaTab.PLAYLISTS || selectedTab == MediaTab.ALBUMS ||
        selectedTab == MediaTab.ARTISTS || selectedTab == MediaTab.FOLDERS || selectedTab == MediaTab.HISTORY
    Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)).statusBarsPadding()) {
        if (isSelectionMode) {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClearSelection) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = {
                    Text(
                        text = "$selectedCount/$totalCount",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    TextButton(onClick = onSelectAllToggle) {
                        Icon(
                            imageVector = if (isAllSelected) Icons.Default.Deselect else Icons.Default.SelectAll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (isAllSelected) R.string.action_deselect_all else R.string.action_select_all),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        } else {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    if (isCurrentFolderOpen || isNavPathOpen || showFullHistoryScreen) {
                        IconButton(modifier = Modifier.size(50.dp), onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp)) }
                        Spacer(modifier = Modifier.width(4.dp))
                        val folderName = if (showFullHistoryScreen) stringResource(R.string.tab_history) else {
                            currentSelectedFolder?.split("/")?.lastOrNull { it.isNotEmpty() }
                                ?: (if (selectedTab == MediaTab.VIDEOS) videoNavPath else audioNavPath)?.split("/")?.lastOrNull { it.isNotEmpty() }
                                ?: selectedPlaylistForDetails?.name
                                ?: ""
                        }
                        Text(text = folderName, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold))
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onLogoClick)
                                .padding(vertical = 4.dp, horizontal = 6.dp)
                        ) {
                            if (isLibraryTab) {
                                SpotyScreenTitle(title = stringResource(R.string.library_title))
                            } else {
                                ModernOmegaIcon()
                                Spacer(modifier = Modifier.width(10.dp))
                                SpotyBrandPill(label = stringResource(R.string.app_name))
                            }
                        }
                    }
                }
            },
            actions = {
                val profile by com.mohamedaminelouati.oplayer.data.UserProfilePreferences.state
                    .collectAsStateWithLifecycle()
                val isRootView = currentSelectedFolder == null && selectedPlaylistForDetails == null && !showFullHistoryScreen
                if (isRootView && isLibraryTab) {
                    HeaderRoundButton(
                        icon = Icons.Default.Mic,
                        contentDescription = null,
                        onClick = null,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    HeaderRoundButton(
                        icon = Icons.Default.Add,
                        contentDescription = stringResource(R.string.menu_new_playlist),
                        onClick = onNewPlaylistClick ?: onImportClick,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                } else if (isRootView) {
                    HeaderRoundButton(
                        icon = Icons.Default.Notifications,
                        contentDescription = null,
                        onClick = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                run {
                    val avatarModifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick ?: onSettingsClick)
                    if (profile.photoUri != null) {
                        coil.compose.AsyncImage(
                            model = profile.photoUri,
                            contentDescription = "Perfil",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = avatarModifier,
                        )
                    } else {
                        Box(
                            modifier = avatarModifier.background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (profile.name.isNotBlank()) {
                                Text(
                                    text = profile.name.take(1).uppercase(),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Perfil",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (currentSelectedFolder == null && selectedPlaylistForDetails == null && !showFullHistoryScreen) {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.nav_settings),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        if (currentSelectedFolder == null && selectedPlaylistForDetails == null && !showFullHistoryScreen) {
            HomeDashboard(pagerState = pagerState, selectedTab = selectedTab, onTabSelected = onTabSelected, showHistoryTab = showHistoryTab)
            if (!isLibraryTab) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = searchQuery, onValueChange = { onSearchQueryChange(it) }, modifier = Modifier.weight(1f), placeholder = { Text(stringResource(R.string.search_placeholder), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) }, trailingIcon = { if (searchQuery.isNotEmpty()) { IconButton(onClick = { onSearchQueryChange("") }) { Icon(Icons.Default.Close, null) } } }, shape = RoundedCornerShape(20.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = Color.Transparent, focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f), unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)), singleLine = true, textStyle = MaterialTheme.typography.bodyLarge)
            if ((selectedTab == MediaTab.VIDEOS || selectedTab == MediaTab.AUDIOS) && !showFullHistoryScreen) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onFiltersClick,
                    modifier = Modifier.background(
                        if (filtersActive) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                        CircleShape,
                    ),
                ) {
                    Icon(
                        Icons.Default.FilterAlt,
                        contentDescription = "Filtros",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                val isCustomSearchFilter = searchScope != defaultSearchScope
                var showSearchScopeMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        onClick = { showSearchScopeMenu = true },
                        modifier = Modifier.background(
                            if (isCustomSearchFilter) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            CircleShape
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.search_scope_title),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showSearchScopeMenu,
                        onDismissRequest = { showSearchScopeMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.search_scope_current_folder)) },
                            onClick = {
                                showSearchScopeMenu = false
                                onSearchScopeChange(SearchScope.CURRENT_FOLDER)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                if (searchScope == SearchScope.CURRENT_FOLDER) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        val tabMediaTitle = if (selectedTab == MediaTab.VIDEOS) {
                            stringResource(R.string.search_scope_all_videos)
                        } else {
                            stringResource(R.string.search_scope_all_audios)
                        }
                        val tabMediaIcon = if (selectedTab == MediaTab.VIDEOS) Icons.Default.Movie else Icons.Default.MusicNote
                        DropdownMenuItem(
                            text = { Text(tabMediaTitle) },
                            onClick = {
                                showSearchScopeMenu = false
                                onSearchScopeChange(SearchScope.CURRENT_TYPE)
                            },
                            leadingIcon = {
                                Icon(tabMediaIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                if (searchScope == SearchScope.CURRENT_TYPE) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.search_scope_all_media)) },
                            onClick = {
                                showSearchScopeMenu = false
                                onSearchScopeChange(SearchScope.ALL_MEDIA)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.PermMedia, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                if (searchScope == SearchScope.ALL_MEDIA) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box {
                IconButton(
                    onClick = { showFilterMenu = true },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.action_filter), tint = MaterialTheme.colorScheme.primary)
                }
                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { showFilterMenu = false }
                ) {
                    MediaSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(stringResource(order.labelRes)) },
                            onClick = {
                                showFilterMenu = false
                                onSortOrderSelected(currentContextKey, order.name)
                            },
                            trailingIcon = {
                                if (currentSortOrder == order) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = {
                    val nextMode = (currentTabViewMode + 1) % 3
                    onViewModeSelected(currentContextKey, nextMode)
                },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f), CircleShape)
            ) {
                Icon(
                    imageVector = when (currentTabViewMode) {
                        1 -> Icons.Default.GridView
                        2 -> Icons.Default.ViewAgenda
                        else -> Icons.AutoMirrored.Filled.ViewList
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (selectedTab == MediaTab.HISTORY || showFullHistoryScreen) {
                Spacer(modifier = Modifier.width(4.dp))
                var showClearConfirm by remember { mutableStateOf(false) }
                IconButton(
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = stringResource(R.string.clear_all), tint = MaterialTheme.colorScheme.primary)
                }

                if (showClearConfirm) {
                    AlertDialog(
                        onDismissRequest = { showClearConfirm = false },
                        title = { Text(stringResource(R.string.clear_all)) },
                        text = { Text(stringResource(R.string.clear_history_msg)) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    onClearAllHistory()
                                    showClearConfirm = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            ) { Text(stringResource(R.string.action_delete), color = Color.White) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showClearConfirm = false }) { Text(stringResource(android.R.string.cancel)) }
                        }
                    )
                }
            }
        }
        // SOL-2026-12-12-022: fila de acciones rapidas de la biblioteca.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuickActionPill("+ Importar", onImportClick, Modifier.weight(1f))
            QuickActionPill("Aleatorio", onShuffleClick, Modifier.weight(1f))
            QuickActionPill("Descargas", onOpenDownloads, Modifier.weight(1f))
            QuickActionPill("Carpetas", onFoldersClick, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            val sectionLabel = if (showFullHistoryScreen) {
                stringResource(R.string.tab_history)
            } else if (currentSelectedFolder == null && selectedPlaylistForDetails == null) {
                when (selectedTab) {
                    MediaTab.VIDEOS -> stringResource(R.string.tab_videos)
                    MediaTab.AUDIOS -> stringResource(R.string.tab_audios)
                    MediaTab.PLAYLISTS -> stringResource(R.string.tab_playlists)
                    MediaTab.FOLDERS -> "Carpetas"
                    MediaTab.ARTISTS -> "Artistas"
                    MediaTab.ALBUMS -> "Álbumes"
                    MediaTab.HISTORY -> stringResource(R.string.tab_history)
                }
            } else if (selectedPlaylistForDetails != null) stringResource(R.string.tab_playlists) else if (selectedTab == MediaTab.VIDEOS) stringResource(R.string.tab_videos) else stringResource(R.string.tab_audios)
            SpotySectionHeader(
                title = sectionLabel,
                count = if (totalBytes > 0) {
                    stringResource(R.string.items_count, itemCount) + " • " + formatBytesShort(totalBytes)
                } else {
                    stringResource(R.string.items_count, itemCount)
                },
                uppercase = false,
            )
        }
        }
    }
}

private fun formatBytesShort(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) "%.1f GB".format(mb / 1024.0) else "%.0f MB".format(mb)
}

/** Boton redondo de cabecera; [onClick] nulo lo deja como marca visual. */
@Composable
private fun HeaderRoundButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: (() -> Unit)?,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(10.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
    }
}

/** Accion rapida de la biblioteca, con borde como en la referencia. */
@Composable
private fun QuickActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
