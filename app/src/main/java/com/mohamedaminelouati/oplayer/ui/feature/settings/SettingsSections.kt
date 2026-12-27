package com.mohamedaminelouati.oplayer.ui.feature.settings

import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.mohamedaminelouati.oplayer.data.AppIconStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.data.AppTheme
import com.mohamedaminelouati.oplayer.data.MediaSortOrder
import com.mohamedaminelouati.oplayer.data.PlaybackSpeedScope
import com.mohamedaminelouati.oplayer.data.BrightnessScope
import com.mohamedaminelouati.oplayer.data.SearchScope
import com.mohamedaminelouati.oplayer.data.TextTruncationMode
import com.mohamedaminelouati.oplayer.ui.feature.player.PlaybackSpeedSlider
import com.mohamedaminelouati.oplayer.ui.feature.player.MIN_PLAYBACK_SPEED
import com.mohamedaminelouati.oplayer.ui.feature.player.MAX_PLAYBACK_SPEED
import com.mohamedaminelouati.oplayer.ui.theme.PresetThemeColors
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.viewmodel.ThemeViewModel
import com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel
import com.mohamedaminelouati.oplayer.viewmodel.VideoViewModel
import kotlin.math.abs
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSegmentedRow(
    modifier: Modifier = Modifier,
    content: @Composable SingleChoiceSegmentedButtonRowScope.() -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleChoiceSegmentedButtonRowScope.SettingsSegmentedButton(
    selected: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
    textStyle: androidx.compose.ui.text.TextStyle = if (count >= 4) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium
) {
    SegmentedButton(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight(),
        selected = selected,
        onClick = onClick,
        shape = SegmentedButtonDefaults.itemShape(index = index, count = count),
        contentPadding = PaddingValues(horizontal = if (count >= 4) 2.dp else 4.dp, vertical = 6.dp),
        icon = {},
        label = {
            Text(
                text = label,
                style = textStyle,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

@Composable
fun SettingIcon(
    imageVector: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = tint.copy(alpha = 0.1f)
) {
    Surface(
        modifier = modifier.size(SpotyRipTokens.IconSize),
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun SettingHeader(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        verticalAlignment = if (subtitle.isNullOrBlank()) Alignment.CenterVertically else Alignment.Top,
        modifier = modifier.fillMaxWidth()
    ) {
        SettingIcon(imageVector = icon)
        Spacer(modifier = Modifier.width(SpotyRipTokens.SpaceLg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SpotyRipTokens.CardTitle,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(SpotyRipTokens.SpaceXs))
                Text(
                    text = subtitle,
                    style = SpotyRipTokens.Meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppearanceSection(
    themeViewModel: ThemeViewModel,
    onNavigateToAppIcon: () -> Unit = {}
) {
    val currentTheme by themeViewModel.theme.collectAsState()
    val dynamicColorEnabled by themeViewModel.dynamicColor.collectAsState()
    val artworkColorEnabled by themeViewModel.artworkColor.collectAsState()
    val folderFlattenThreshold by themeViewModel.folderFlattenThreshold.collectAsState()
    val textTruncationMode by themeViewModel.textTruncationMode.collectAsState()
    val navBarLabels by themeViewModel.navBarLabels.collectAsState()
    val navBarFloating by themeViewModel.navBarFloating.collectAsState()
    val hapticsEnabled by themeViewModel.hapticsEnabled.collectAsState()
    val lyricsRespectPerformer by themeViewModel.lyricsRespectPerformer.collectAsState()
    val lyricsFont by themeViewModel.lyricsFont.collectAsState()
    var lyricsFontDraft by remember(lyricsFont) { mutableStateOf(lyricsFont) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SettingHeader(
                title = stringResource(R.string.app_theme),
                icon = Icons.Default.Palette
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingsSegmentedRow {
                AppTheme.entries.forEachIndexed { index, theme ->
                    val themeLabel = when (theme) {
                        AppTheme.SYSTEM -> stringResource(R.string.theme_system)
                        AppTheme.LIGHT -> stringResource(R.string.theme_light)
                        AppTheme.DARK -> stringResource(R.string.theme_dark)
                    }
                    SettingsSegmentedButton(
                        selected = currentTheme == theme,
                        onClick = { themeViewModel.setTheme(theme) },
                        index = index,
                        count = AppTheme.entries.size,
                        label = themeLabel
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))
                ListItem(
                    headlineContent = { Text(stringResource(R.string.dynamic_color), fontWeight = FontWeight.Medium) },
                    supportingContent = { Text(stringResource(R.string.dynamic_color_sub)) },
                    leadingContent = { SettingIcon(Icons.Default.AutoAwesome) },
                    trailingContent = {
                        Switch(
                            checked = dynamicColorEnabled,
                            onCheckedChange = { themeViewModel.setDynamicColor(it) }
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))
            ListItem(
                headlineContent = { Text(stringResource(R.string.artwork_color), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.artwork_color_sub)) },
                leadingContent = { SettingIcon(Icons.Default.Image) },
                trailingContent = {
                    Switch(
                        checked = artworkColorEnabled,
                        onCheckedChange = { themeViewModel.setArtworkColor(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    ThemeColorsCard(themeViewModel = themeViewModel)

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val iconPrimary by themeViewModel.appIconPrimaryColor.collectAsState()
            val iconSecondary by themeViewModel.appIconSecondaryColor.collectAsState()
            ListItem(
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(iconSecondary), Color(iconPrimary))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                },
                headlineContent = {
                    Text(
                        stringResource(R.string.section_app_icon),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                supportingContent = {
                    Text(
                        stringResource(R.string.settings_app_icon_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onNavigateToAppIcon() },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SettingHeader(
                title = stringResource(R.string.setting_text_truncation),
                subtitle = stringResource(R.string.setting_text_truncation_sub),
                icon = Icons.AutoMirrored.Filled.ShortText
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingsSegmentedRow {
                val truncationOptions = listOf(
                    TextTruncationMode.ONE_LINE to stringResource(R.string.text_truncation_one),
                    TextTruncationMode.TWO_LINES to stringResource(R.string.text_truncation_two),
                    TextTruncationMode.THREE_LINES to stringResource(R.string.text_truncation_three),
                    TextTruncationMode.FULL_NAME to stringResource(R.string.text_truncation_full)
                )
                truncationOptions.forEachIndexed { index, (mode, label) ->
                    SettingsSegmentedButton(
                        selected = textTruncationMode == mode,
                        onClick = { themeViewModel.setTextTruncationMode(mode) },
                        index = index,
                        count = truncationOptions.size,
                        label = label
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            SettingHeader(
                title = stringResource(R.string.setting_folder_flatten_threshold),
                subtitle = stringResource(R.string.setting_folder_flatten_threshold_sub),
                icon = Icons.Default.AccountTree
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                @OptIn(ExperimentalMaterial3Api::class)
                Slider(
                    value = folderFlattenThreshold.toFloat(),
                    onValueChange = { themeViewModel.setFolderFlattenThreshold(it.toInt()) },
                    valueRange = 1f..15f,
                    steps = 13,
                    modifier = Modifier.weight(1f),
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                    },
                    track = { sliderState ->
                        SliderDefaults.Track(
                            colors = SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
                            ),
                            sliderState = sliderState,
                            modifier = Modifier.height(2.dp)
                        )
                    }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = folderFlattenThreshold.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(24.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column {
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_nav_bar_labels), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_nav_bar_labels_sub)) },
                leadingContent = { SettingIcon(Icons.AutoMirrored.Filled.ShortText) },
                trailingContent = {
                    Switch(
                        checked = navBarLabels,
                        onCheckedChange = { themeViewModel.setNavBarLabels(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_nav_bar_floating), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_nav_bar_floating_sub)) },
                leadingContent = { SettingIcon(Icons.Default.Layers) },
                trailingContent = {
                    Switch(
                        checked = navBarFloating,
                        onCheckedChange = { themeViewModel.setNavBarFloating(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_haptics), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_haptics_sub)) },
                leadingContent = { SettingIcon(Icons.Default.Vibration) },
                trailingContent = {
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { themeViewModel.setHapticsEnabled(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_lyrics_respect_performer), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_lyrics_respect_performer_sub)) },
                leadingContent = { SettingIcon(Icons.Default.RecordVoiceOver) },
                trailingContent = {
                    Switch(
                        checked = lyricsRespectPerformer,
                        onCheckedChange = { themeViewModel.setLyricsRespectPerformer(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))
            SettingHeader(
                title = stringResource(R.string.setting_lyrics_font),
                subtitle = stringResource(R.string.setting_lyrics_font_sub),
                icon = Icons.Default.TextFields
            )
            Spacer(modifier = Modifier.height(12.dp))
            val fontPresets = listOf(
                "" to stringResource(R.string.lyrics_font_system),
                "serif" to stringResource(R.string.lyrics_font_serif),
                "monospace" to stringResource(R.string.lyrics_font_monospace),
                "cursive" to stringResource(R.string.lyrics_font_cursive),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                fontPresets.forEach { (key, label) ->
                    FilterChip(
                        selected = lyricsFont == key,
                        onClick = {
                            lyricsFontDraft = key
                            themeViewModel.setLyricsFont(key)
                        },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = lyricsFontDraft,
                onValueChange = { lyricsFontDraft = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.setting_lyrics_font_custom)) },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = { themeViewModel.setLyricsFont(lyricsFontDraft.trim()) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.action_apply))
            }
        }
    }
}

data class LanguageItem(
    val tag: String,
    val nameRes: Int,
    val iconRes: Int
)

val AppLanguages = listOf(
    LanguageItem("", R.string.language_system_default, R.drawable.ic_lang_system),
    LanguageItem("de", R.string.language_de, R.drawable.ic_flag_de),
    LanguageItem("zh", R.string.language_zh, R.drawable.ic_flag_zh),
    LanguageItem("en", R.string.language_en, R.drawable.ic_flag_en),
    LanguageItem("es", R.string.language_es, R.drawable.ic_flag_es),
    LanguageItem("fr", R.string.language_fr, R.drawable.ic_flag_fr),
    LanguageItem("pt", R.string.language_pt, R.drawable.ic_flag_pt),
    LanguageItem("ru", R.string.language_ru, R.drawable.ic_flag_ru),
    LanguageItem("ar", R.string.language_ar, R.drawable.ic_flag_ar)
)

@Composable
fun SettingsLanguageSection(themeViewModel: ThemeViewModel) {
    val currentTag by themeViewModel.appLanguage.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppLanguages.forEachIndexed { index, item ->
                val isSelected = (currentTag == item.tag) || (item.tag.isEmpty() && currentTag.isEmpty())
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (currentTag != item.tag) {
                                themeViewModel.setAppLanguage(item.tag)
                                val locales = if (item.tag.isEmpty()) {
                                    LocaleListCompat.getEmptyLocaleList()
                                } else {
                                    LocaleListCompat.forLanguageTags(item.tag)
                                }
                                AppCompatDelegate.setApplicationLocales(locales)
                            }
                        },
                    leadingContent = {
                        if (item.tag.isEmpty()) {
                            Box(
                                modifier = Modifier.size(width = 30.dp, height = 22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Image(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(width = 30.dp, height = 22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    },
                    headlineContent = {
                        Text(
                            text = stringResource(item.nameRes),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingContent = {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent
                    )
                )

                if (index < AppLanguages.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }

    if (com.mohamedaminelouati.oplayer.util.LocaleHelper.isArabic(currentTag)) {
        Spacer(modifier = Modifier.height(16.dp))
        NumeralSystemCard(themeViewModel = themeViewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumeralSystemCard(themeViewModel: ThemeViewModel) {
    val useIndianNumerals by themeViewModel.useIndianNumerals.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SettingHeader(
                title = stringResource(R.string.setting_numeral_system),
                subtitle = stringResource(R.string.setting_numeral_system_sub),
                icon = Icons.Default.FormatListNumbered
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingsSegmentedRow {
                SettingsSegmentedButton(
                    selected = !useIndianNumerals,
                    onClick = { themeViewModel.setUseIndianNumerals(false) },
                    index = 0,
                    count = 2,
                    label = stringResource(R.string.numeral_arabic)
                )
                SettingsSegmentedButton(
                    selected = useIndianNumerals,
                    onClick = { themeViewModel.setUseIndianNumerals(true) },
                    index = 1,
                    count = 2,
                    label = stringResource(R.string.numeral_indian)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeColorsCard(themeViewModel: ThemeViewModel) {
    val dynamicColorEnabled by themeViewModel.dynamicColor.collectAsState()
    val darkPrimary by themeViewModel.darkPrimaryColor.collectAsState()
    val darkSecondary by themeViewModel.darkSecondaryColor.collectAsState()
    val lightPrimary by themeViewModel.lightPrimaryColor.collectAsState()
    val lightSecondary by themeViewModel.lightSecondaryColor.collectAsState()

    var selectedModeIndex by remember { mutableIntStateOf(0) }
    var colorPaletteDialogFor by remember { mutableStateOf<String?>(null) }

    val isDark = selectedModeIndex == 0
    val activePrimary = if (isDark) darkPrimary else lightPrimary
    val activeSecondary = if (isDark) darkSecondary else lightSecondary

    if (colorPaletteDialogFor != null) {
        val targetColor = when (colorPaletteDialogFor) {
            "dark_primary" -> darkPrimary
            "dark_secondary" -> darkSecondary
            "light_primary" -> lightPrimary
            "light_secondary" -> lightSecondary
            else -> darkPrimary
        }
        ColorDegreePaletteDialog(
            initialColor = targetColor,
            onColorSelected = { colorInt ->
                if (dynamicColorEnabled) {
                    themeViewModel.setDynamicColor(false)
                }
                when (colorPaletteDialogFor) {
                    "dark_primary" -> themeViewModel.setDarkPrimaryColor(colorInt)
                    "dark_secondary" -> themeViewModel.setDarkSecondaryColor(colorInt)
                    "light_primary" -> themeViewModel.setLightPrimaryColor(colorInt)
                    "light_secondary" -> themeViewModel.setLightSecondaryColor(colorInt)
                }
            },
            onDismiss = { colorPaletteDialogFor = null }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SettingHeader(
                title = stringResource(R.string.theme_colors),
                subtitle = stringResource(R.string.theme_colors_sub),
                icon = Icons.Default.ColorLens
            )
            Spacer(modifier = Modifier.height(16.dp))

            SettingsSegmentedRow {
                val modes = listOf(
                    stringResource(R.string.mode_dark),
                    stringResource(R.string.mode_light)
                )
                modes.forEachIndexed { index, title ->
                    SettingsSegmentedButton(
                        selected = selectedModeIndex == index,
                        onClick = { selectedModeIndex = index },
                        index = index,
                        count = modes.size,
                        label = title
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.primary_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorSwatchRow(
                selectedColor = activePrimary,
                onColorSelected = { colorInt ->
                    if (dynamicColorEnabled) {
                        themeViewModel.setDynamicColor(false)
                    }
                    if (isDark) {
                        themeViewModel.setDarkPrimaryColor(colorInt)
                    } else {
                        themeViewModel.setLightPrimaryColor(colorInt)
                    }
                },
                onCustomClicked = {
                    colorPaletteDialogFor = if (isDark) "dark_primary" else "light_primary"
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.secondary_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorSwatchRow(
                selectedColor = activeSecondary,
                onColorSelected = { colorInt ->
                    if (dynamicColorEnabled) {
                        themeViewModel.setDynamicColor(false)
                    }
                    if (isDark) {
                        themeViewModel.setDarkSecondaryColor(colorInt)
                    } else {
                        themeViewModel.setLightSecondaryColor(colorInt)
                    }
                },
                onCustomClicked = {
                    colorPaletteDialogFor = if (isDark) "dark_secondary" else "light_secondary"
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { themeViewModel.resetThemeColors() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Restore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.reset_default_colors))
            }
        }
    }
}

@Composable
fun ColorDegreePaletteDialog(
    initialColor: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor, it) }
    }
    var currentHue by remember { mutableFloatStateOf(initialHsv[0]) }
    var currentSaturation by remember { mutableFloatStateOf(if (initialHsv[1] < 0.1f) 0.85f else initialHsv[1]) }
    var currentValue by remember { mutableFloatStateOf(if (initialHsv[2] < 0.1f) 0.85f else initialHsv[2]) }

    val baseHues = remember {
        listOf(
            16f to Color(0xFFFF5500),
            35f to Color(0xFFF59E0B),
            48f to Color(0xFFEAB308),
            84f to Color(0xFF84CC16),
            142f to Color(0xFF10B981),
            174f to Color(0xFF14B8A6),
            199f to Color(0xFF0EA5E9),
            217f to Color(0xFF3B82F6),
            239f to Color(0xFF6366F1),
            271f to Color(0xFF8B5CF6),
            330f to Color(0xFFEC4899),
            350f to Color(0xFFEF4444)
        )
    }

    val currentColorInt = remember(currentHue, currentSaturation, currentValue) {
        android.graphics.Color.HSVToColor(floatArrayOf(currentHue, currentSaturation, currentValue))
    }
    val currentColor = Color(currentColorInt)

    val degreeValues = remember { listOf(0.98f, 0.88f, 0.76f, 0.64f, 0.52f, 0.40f, 0.28f, 0.18f) }
    val degreeSaturations = remember { listOf(0.35f, 0.55f, 0.75f, 0.90f, 0.96f, 1.0f, 1.0f, 1.0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(R.string.color_degree_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColor)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (currentColor.luminance() > 0.5f) Color.Black else Color.White
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.color_family_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(baseHues.size) { index ->
                        val (hue, col) = baseHues[index]
                        val isHueSelected = kotlin.math.abs(currentHue - hue) < 10f

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(col)
                                .clickable {
                                    currentHue = hue
                                }
                                .then(
                                    if (isHueSelected) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isHueSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (col.luminance() > 0.5f) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.color_degrees_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(degreeValues.size) { index ->
                        val v = degreeValues[index]
                        val s = degreeSaturations[index]
                        val degreeColorInt = android.graphics.Color.HSVToColor(floatArrayOf(currentHue, s, v))
                        val degreeColor = Color(degreeColorInt)
                        val isDegreeSelected = kotlin.math.abs(currentValue - v) < 0.08f && kotlin.math.abs(currentSaturation - s) < 0.15f

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(degreeColor)
                                .clickable {
                                    currentSaturation = s
                                    currentValue = v
                                }
                                .then(
                                    if (isDegreeSelected) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDegreeSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (degreeColor.luminance() > 0.5f) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.color_degree_slider),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(currentValue * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = currentValue,
                        onValueChange = { currentValue = it },
                        valueRange = 0.15f..1.0f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.color_saturation_slider),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(currentSaturation * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = currentSaturation,
                        onValueChange = { currentSaturation = it },
                        valueRange = 0.15f..1.0f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onColorSelected(currentColorInt)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text(stringResource(R.string.action_set), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = AlertDialogDefaults.containerColor
    )
}

@Composable
private fun ColorSwatchRow(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit,
    onCustomClicked: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(PresetThemeColors.size) { index ->
            val color = PresetThemeColors[index]
            val colorInt = color.toArgb()
            val isSelected = selectedColor == colorInt

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onColorSelected(colorInt) }
                    .then(
                        if (isSelected) {
                            Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable { onCustomClicked() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = stringResource(R.string.color_degree_palette),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsPrivacySection(videoViewModel: VideoViewModel) {
    val isHistoryPaused by videoViewModel.isHistoryPaused.collectAsStateWithLifecycle()
    val showRecentHistoryOnHome by videoViewModel.showRecentHistoryOnHome.collectAsStateWithLifecycle()
    val showHistoryTab by videoViewModel.showHistoryTab.collectAsStateWithLifecycle()
    val showHistoryDate by videoViewModel.showHistoryDate.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column {
            ListItem(
                headlineContent = { Text(stringResource(R.string.watch_history_setting), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(if (isHistoryPaused) stringResource(R.string.history_paused_sub) else stringResource(R.string.history_active_sub)) },
                leadingContent = { SettingIcon(Icons.Default.History) },
                trailingContent = {
                    Switch(
                        checked = !isHistoryPaused,
                        onCheckedChange = { videoViewModel.toggleHistoryPause(!it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_show_recent_history), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_show_recent_history_sub)) },
                leadingContent = { SettingIcon(Icons.Default.ViewCarousel) },
                trailingContent = {
                    Switch(
                        checked = showRecentHistoryOnHome,
                        onCheckedChange = { videoViewModel.toggleShowRecentHistoryOnHome(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_show_history_tab), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_show_history_tab_sub)) },
                leadingContent = { SettingIcon(Icons.Default.Tab) },
                trailingContent = {
                    Switch(
                        checked = showHistoryTab,
                        onCheckedChange = { videoViewModel.toggleShowHistoryTab(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_show_history_date), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_show_history_date_sub)) },
                leadingContent = { SettingIcon(Icons.Default.AccessTime) },
                trailingContent = {
                    Switch(
                        checked = showHistoryDate,
                        onCheckedChange = { videoViewModel.toggleShowHistoryDate(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPlaybackSection(
    themeViewModel: ThemeViewModel,
    videoViewModel: VideoViewModel,
    audioViewModel: AudioViewModel,
) {
    val seekBarStyle by audioViewModel.seekBarStyle.collectAsStateWithLifecycle()
    val playerOrientation by themeViewModel.playerOrientation.collectAsState()
    val upNextFullyExpanded by themeViewModel.upNextFullyExpanded.collectAsState()
    val controlsTimeout by themeViewModel.controlsTimeout.collectAsState()
    val seekIncrement by themeViewModel.seekIncrement.collectAsState()
    val autoPlayNext by videoViewModel.autoPlayNext.collectAsStateWithLifecycle()
    val volumeBoostEnabled by videoViewModel.volumeBoostEnabled.collectAsStateWithLifecycle()
    val audioNormalizationEnabled by videoViewModel.audioNormalizationEnabled.collectAsStateWithLifecycle()
    val audioNormalizationDb by videoViewModel.audioNormalizationDb.collectAsStateWithLifecycle()
    val autoPip by videoViewModel.autoPip.collectAsStateWithLifecycle()
    val speedScope by videoViewModel.speedScope.collectAsStateWithLifecycle()
    val brightnessScope by videoViewModel.brightnessScope.collectAsStateWithLifecycle()
    val keepScreenOnWhenPaused by videoViewModel.keepScreenOnWhenPaused.collectAsStateWithLifecycle()
    val savePositionOnQuit by videoViewModel.savePositionOnQuit.collectAsStateWithLifecycle()
    val closeAfterQueueEnds by videoViewModel.closeAfterQueueEnds.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = { Icon(Icons.Default.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.dialog_reset_playback_positions_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.dialog_reset_playback_positions_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        videoViewModel.resetAllPlaybackPositions()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.action_reset), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = AlertDialogDefaults.containerColor
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingHeader(
                    title = stringResource(R.string.setting_player_orientation),
                    icon = Icons.Default.ScreenRotation
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    val options = listOf(
                        stringResource(R.string.orientation_auto),
                        stringResource(R.string.orientation_sensor),
                        stringResource(R.string.orientation_fixed)
                    )
                    options.forEachIndexed { index, option ->
                        SettingsSegmentedButton(
                            selected = playerOrientation == index,
                            onClick = { themeViewModel.setPlayerOrientation(index) },
                            index = index,
                            count = options.size,
                            label = option
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_auto_play_next), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_auto_play_next_sub)) },
                leadingContent = { SettingIcon(Icons.Default.SkipNext) },
                trailingContent = {
                    Switch(
                        checked = autoPlayNext,
                        onCheckedChange = { videoViewModel.setAutoPlayNext(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_volume_boost), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_volume_boost_sub)) },
                leadingContent = { SettingIcon(Icons.AutoMirrored.Filled.VolumeUp) },
                trailingContent = {
                    Switch(
                        checked = volumeBoostEnabled,
                        onCheckedChange = { videoViewModel.toggleVolumeBoost(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_audio_normalization), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_audio_normalization_sub)) },
                leadingContent = { SettingIcon(Icons.Default.GraphicEq) },
                trailingContent = {
                    Switch(
                        checked = audioNormalizationEnabled,
                        onCheckedChange = { videoViewModel.toggleAudioNormalization(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            AnimatedVisibility(
                visible = audioNormalizationEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.setting_normalization_level),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "+${audioNormalizationDb.toInt()} dB",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = stringResource(R.string.setting_normalization_level_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "0 dB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = audioNormalizationDb,
                            onValueChange = { videoViewModel.setAudioNormalizationDb(round(it)) },
                            valueRange = 0f..15f,
                            steps = 14,
                            modifier = Modifier.weight(1f),
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
                                    ),
                                    sliderState = sliderState,
                                    modifier = Modifier.height(2.dp)
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+15 dB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_auto_pip), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_auto_pip_sub)) },
                leadingContent = { SettingIcon(Icons.Default.PictureInPictureAlt) },
                trailingContent = {
                    Switch(
                        checked = autoPip,
                        onCheckedChange = { videoViewModel.setAutoPip(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_up_next_expanded), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_up_next_expanded_sub)) },
                leadingContent = { SettingIcon(Icons.AutoMirrored.Filled.QueueMusic) },
                trailingContent = {
                    Switch(
                        checked = upNextFullyExpanded,
                        onCheckedChange = { themeViewModel.setUpNextFullyExpanded(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_save_position_on_quit), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_save_position_on_quit_sub)) },
                leadingContent = { SettingIcon(Icons.Default.Bookmark) },
                trailingContent = {
                    Switch(
                        checked = savePositionOnQuit,
                        onCheckedChange = { videoViewModel.setSavePositionOnQuit(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                modifier = Modifier.clickable { showResetDialog = true },
                headlineContent = { Text(stringResource(R.string.setting_reset_playback_positions), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_reset_playback_positions_sub)) },
                leadingContent = { SettingIcon(Icons.Default.RestartAlt) },
                trailingContent = {
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.setting_reset_playback_positions),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_close_after_queue_ends), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_close_after_queue_ends_sub)) },
                leadingContent = { SettingIcon(Icons.Default.PowerSettingsNew) },
                trailingContent = {
                    Switch(
                        checked = closeAfterQueueEnds,
                        onCheckedChange = { videoViewModel.setCloseAfterQueueEnds(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            CrossfadeSetting()

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            AudioOnlySetting()

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_keep_screen_on_when_paused), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(stringResource(R.string.setting_keep_screen_on_when_paused_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingContent = { SettingIcon(Icons.Default.WbSunny) },
                trailingContent = {
                    Switch(
                        checked = keepScreenOnWhenPaused,
                        onCheckedChange = { videoViewModel.setKeepScreenOnWhenPaused(it) }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Column(modifier = Modifier.padding(16.dp)) {
                SettingHeader(
                    title = stringResource(R.string.setting_speed_scope),
                    subtitle = stringResource(R.string.setting_speed_scope_sub),
                    icon = Icons.Default.Speed
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    PlaybackSpeedScope.entries.forEachIndexed { index, scope ->
                        val label = when (scope) {
                            PlaybackSpeedScope.GLOBAL -> stringResource(R.string.speed_scope_global)
                            PlaybackSpeedScope.PER_FOLDER -> stringResource(R.string.speed_scope_per_folder)
                        }
                        SettingsSegmentedButton(
                            selected = speedScope == scope,
                            onClick = { videoViewModel.setSpeedScope(scope) },
                            index = index,
                            count = PlaybackSpeedScope.entries.size,
                            label = label
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                SettingHeader(
                    title = stringResource(R.string.setting_brightness_scope),
                    subtitle = stringResource(R.string.setting_brightness_scope_sub),
                    icon = Icons.Default.BrightnessMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    BrightnessScope.entries.forEachIndexed { index, scope ->
                        val label = when (scope) {
                            BrightnessScope.NONE -> stringResource(R.string.brightness_scope_none)
                            BrightnessScope.GLOBAL -> stringResource(R.string.brightness_scope_global)
                            BrightnessScope.PER_FOLDER -> stringResource(R.string.brightness_scope_per_folder)
                        }
                        SettingsSegmentedButton(
                            selected = brightnessScope == scope,
                            onClick = { videoViewModel.setBrightnessScope(scope) },
                            index = index,
                            count = BrightnessScope.entries.size,
                            label = label
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                SettingHeader(
                    title = stringResource(R.string.setting_controls_timeout),
                    subtitle = stringResource(R.string.setting_controls_timeout_sub),
                    icon = Icons.Default.Timer
                )
                Spacer(modifier = Modifier.height(12.dp))
                val timeoutOptions = listOf(0, 3, 5, 10)
                SettingsSegmentedRow {
                    timeoutOptions.forEachIndexed { index, option ->
                        val label = if (option == 0) stringResource(R.string.controls_manual) else stringResource(R.string.controls_sec, option)
                        SettingsSegmentedButton(
                            selected = controlsTimeout == option,
                            onClick = { themeViewModel.setControlsTimeout(option) },
                            index = index,
                            count = timeoutOptions.size,
                            label = label
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                SettingHeader(
                    title = stringResource(R.string.setting_seek_increment),
                    subtitle = stringResource(R.string.setting_seek_increment_sub),
                    icon = Icons.Default.FastForward
                )
                Spacer(modifier = Modifier.height(12.dp))
                val seekOptions = listOf(5, 10, 15, 30)
                SettingsSegmentedRow {
                    seekOptions.forEachIndexed { index, option ->
                        SettingsSegmentedButton(
                            selected = seekIncrement == option,
                            onClick = { themeViewModel.setSeekIncrement(option) },
                            index = index,
                            count = seekOptions.size,
                            label = stringResource(R.string.controls_sec, option)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                // VT-426: selector con vista previa. Los cinco efectos se animan
                // solo mientras suena la musica (VT-425).
                SettingHeader(
                    title = "Estilo de la barra de progreso",
                    subtitle = "La vista previa se mueve igual que en el reproductor",
                    icon = Icons.Default.Timeline
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.seek_bar_group_new),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { option ->
                                FilterChip(
                                    selected = seekBarStyle == option.key,
                                    onClick = { audioViewModel.setSeekBarStyleKey(option.key) },
                                    label = { Text(seekBarPresetLabel(option)) },
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.seek_bar_group_classic),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { option ->
                                FilterChip(
                                    selected = seekBarStyle == option.key,
                                    onClick = { audioViewModel.setSeekBarStyle(option) },
                                    label = { Text(seekBarStyleLabel(option)) },
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                com.mohamedaminelouati.oplayer.ui.common.UnifiedSeekBar(
                    positionMs = 45_000L,
                    durationMs = 100_000L,
                    onSeek = {},
                    showTimes = false,
                    activeColor = MaterialTheme.colorScheme.primary,
                    style = seekBarStyle,
                    animate = true,
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                // VT-509: forma de la caratula.
                val artworkShape by audioViewModel.artworkShape.collectAsStateWithLifecycle()
                SettingHeader(
                    title = "Forma de la carátula",
                    subtitle = "Se aplica en el reproductor y en el mini reproductor",
                    icon = Icons.Default.CropSquare
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    val shapes = listOf(
                        "square" to "Cuadrada",
                        "rounded" to "Redondeada",
                        "circle" to "Circular",
                        "vinyl" to "Vinilo",
                    )
                    shapes.forEachIndexed { index, (key, label) ->
                        SettingsSegmentedButton(
                            selected = artworkShape == key,
                            onClick = { audioViewModel.setArtworkShape(key) },
                            index = index,
                            count = shapes.size,
                            label = label
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                // VT-510: estilo de los controles.
                val controlsStyle by audioViewModel.controlsStyle.collectAsStateWithLifecycle()
                SettingHeader(
                    title = "Estilo de los controles",
                    subtitle = "Clásico o compacto",
                    icon = Icons.Default.Tune
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    val styles = listOf(
                        "classic" to "Clásico",
                        "compact" to "Compacto",
                    )
                    styles.forEachIndexed { index, (key, label) ->
                        SettingsSegmentedButton(
                            selected = controlsStyle == key,
                            onClick = { audioViewModel.setControlsStyle(key) },
                            index = index,
                            count = styles.size,
                            label = label
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                // SOL-2026-12-12-020: piel del reproductor con vista previa en vivo.
                val playerSkin by audioViewModel.playerSkin.collectAsStateWithLifecycle()
                SettingHeader(
                    title = "Piel del reproductor",
                    subtitle = "Glass, Editorial o Swiss; se aplica al tocar",
                    icon = Icons.Default.Tune
                )
                Spacer(modifier = Modifier.height(12.dp))
                com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinSelector(
                    selected = playerSkin,
                    onSelect = { audioViewModel.setPlayerSkin(it) },
                    horizontal = false,
                )

                Spacer(modifier = Modifier.height(20.dp))
                val settingsContext = androidx.compose.ui.platform.LocalContext.current
                val hiddenMedia by com.mohamedaminelouati.oplayer.data.HiddenMediaStore.hidden
                    .collectAsStateWithLifecycle()
                SettingHeader(
                    title = "Archivos ocultos",
                    subtitle = if (hiddenMedia.isEmpty()) {
                        "No hay archivos ocultos"
                    } else {
                        "${hiddenMedia.size} elementos ocultos"
                    },
                    icon = Icons.Default.Lock,
                )
                Spacer(modifier = Modifier.height(8.dp))
                hiddenMedia.forEach { hiddenUri ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = hiddenUri.substringAfterLast('/'),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                com.mohamedaminelouati.oplayer.data.HiddenMediaStore.restore(
                                    settingsContext,
                                    hiddenUri,
                                )
                            },
                        ) { Text("Restaurar") }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                val trashedMedia by com.mohamedaminelouati.oplayer.data.TrashStore.trashed
                    .collectAsStateWithLifecycle()
                SettingHeader(
                    title = "Papelera",
                    subtitle = if (trashedMedia.isEmpty()) "Vacía" else "${trashedMedia.size} elementos",
                    icon = Icons.Default.Delete,
                )
                if (trashedMedia.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            com.mohamedaminelouati.oplayer.data.TrashStore.empty(settingsContext)
                        },
                    ) { Text("Vaciar papelera") }
                }
                trashedMedia.forEach { trashedUri ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = trashedUri.substringAfterLast('/'),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                com.mohamedaminelouati.oplayer.data.TrashStore.restore(
                                    settingsContext,
                                    trashedUri,
                                )
                            },
                        ) { Text("Restaurar") }
                    }
                }
            }
        }
    }
}

private fun seekBarStyleLabel(style: com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle): String =
    when (style) {
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.LINE -> "Línea"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.DOTS -> "Puntos"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.WAVE -> "Onda"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.WATER -> "Agua"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.FIRE -> "Fuego"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.ELECTRIC -> "Electricidad"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.GAS -> "Gases"
        com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.SMOKE -> "Humo"
    }

@Composable
private fun seekBarPresetLabel(preset: com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset): String =
    when (preset) {
        com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.STANDARD -> stringResource(R.string.seek_bar_preset_standard)
        com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.BUFFER -> stringResource(R.string.seek_bar_preset_buffer)
        com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.WAVY -> stringResource(R.string.seek_bar_preset_wavy)
        com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.THIN -> stringResource(R.string.seek_bar_preset_thin)
        com.mohamedaminelouati.oplayer.ui.common.SeekBarPreset.ONDULATED -> stringResource(R.string.seek_bar_preset_ondulated)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDefaultsSection(videoViewModel: VideoViewModel, onOpenSortOrderDialog: () -> Unit) {
    val defaultSpeed by videoViewModel.defaultPlaybackSpeed.collectAsStateWithLifecycle()
    val defaultViewMode by videoViewModel.defaultViewMode.collectAsStateWithLifecycle()
    val defaultSortOrder by videoViewModel.defaultSortOrder.collectAsStateWithLifecycle()
    val defaultSearchScope by videoViewModel.defaultSearchScope.collectAsStateWithLifecycle()
    var currentSpeed by remember(defaultSpeed) {
        mutableFloatStateOf(round(defaultSpeed.coerceIn(MIN_PLAYBACK_SPEED, MAX_PLAYBACK_SPEED) * 100f) / 100f)
    }
    var showResetDialog by remember { mutableStateOf(false) }
    var clearFolderCustomizations by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingHeader(
                    title = stringResource(R.string.setting_default_speed),
                    subtitle = stringResource(R.string.setting_default_speed_sub),
                    icon = Icons.Default.Speed,
                    trailing = {
                        if (abs(currentSpeed - 1.0f) > 0.001f) {
                            IconButton(
                                onClick = {
                                    currentSpeed = 1.0f
                                    videoViewModel.setDefaultPlaybackSpeed(1.0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = stringResource(R.string.reset_to_default),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PlaybackSpeedSlider(
                        speed = currentSpeed,
                        onSpeedChange = {
                            currentSpeed = it
                            videoViewModel.setDefaultPlaybackSpeed(it)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = String.format(java.util.Locale.US, "%.2fx", currentSpeed),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(56.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Column(modifier = Modifier.padding(16.dp)) {
                SettingHeader(
                    title = stringResource(R.string.setting_default_view_mode),
                    subtitle = stringResource(R.string.setting_default_view_mode_sub),
                    icon = Icons.Default.GridView,
                    trailing = {
                        if (defaultViewMode != 0) {
                            IconButton(
                                onClick = { videoViewModel.setDefaultViewMode(0) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = stringResource(R.string.reset_to_default),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    val modes = listOf(
                        0 to stringResource(R.string.view_mode_list),
                        1 to stringResource(R.string.view_mode_grid),
                        2 to stringResource(R.string.view_mode_card)
                    )
                    modes.forEachIndexed { index, (mode, label) ->
                        SettingsSegmentedButton(
                            selected = defaultViewMode == mode,
                            onClick = { videoViewModel.setDefaultViewMode(mode) },
                            index = index,
                            count = modes.size,
                            label = label
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            val currentOrder = MediaSortOrder.values().firstOrNull { it.name == defaultSortOrder }
            val currentSortLabel = currentOrder?.let { stringResource(it.labelRes) } ?: defaultSortOrder
            val isDefaultSort = defaultSortOrder == MediaSortOrder.DATE_DESC.name

            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_default_sort_order), fontWeight = FontWeight.Medium) },
                supportingContent = { Text(currentSortLabel) },
                leadingContent = { SettingIcon(Icons.AutoMirrored.Filled.Sort) },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isDefaultSort) {
                            IconButton(
                                onClick = { videoViewModel.setDefaultSortOrder(MediaSortOrder.DATE_DESC.name) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = stringResource(R.string.reset_to_default),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        TextButton(onClick = { onOpenSortOrderDialog() }) {
                            Text(stringResource(R.string.action_filter))
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Column(modifier = Modifier.padding(16.dp)) {
                SettingHeader(
                    title = stringResource(R.string.setting_default_search_scope),
                    subtitle = stringResource(R.string.setting_default_search_scope_sub),
                    icon = Icons.Default.Search,
                    trailing = {
                        if (defaultSearchScope != SearchScope.CURRENT_TYPE) {
                            IconButton(
                                onClick = { videoViewModel.setDefaultSearchScope(SearchScope.CURRENT_TYPE) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = stringResource(R.string.reset_to_default),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsSegmentedRow {
                    val scopes = listOf(
                        SearchScope.CURRENT_FOLDER to stringResource(R.string.search_scope_current_folder),
                        SearchScope.CURRENT_TYPE to stringResource(R.string.search_scope_all_tab),
                        SearchScope.ALL_MEDIA to stringResource(R.string.search_scope_all_media)
                    )
                    scopes.forEachIndexed { index, (scope, label) ->
                        SettingsSegmentedButton(
                            selected = defaultSearchScope == scope,
                            onClick = { videoViewModel.setDefaultSearchScope(scope) },
                            index = index,
                            count = scopes.size,
                            label = label,
                            textStyle = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.reset_defaults_button))
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.reset_defaults_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reset_defaults_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { clearFolderCustomizations = !clearFolderCustomizations }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = clearFolderCustomizations,
                            onCheckedChange = { clearFolderCustomizations = it }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.reset_defaults_clear_folders),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        videoViewModel.resetDefaultPreferences(clearFolderCustomizations)
                        currentSpeed = 1.0f
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_reset),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun SettingsAppIconSection(themeViewModel: ThemeViewModel) {
    val context = LocalContext.current
    val savedPrimary by themeViewModel.appIconPrimaryColor.collectAsState()
    val savedSecondary by themeViewModel.appIconSecondaryColor.collectAsState()

    var draftPrimary by remember(savedPrimary) { mutableIntStateOf(savedPrimary) }
    var draftSecondary by remember(savedSecondary) { mutableIntStateOf(savedSecondary) }
    var colorPaletteDialogFor by remember { mutableStateOf<String?>(null) }

    if (colorPaletteDialogFor != null) {
        val targetColor = if (colorPaletteDialogFor == "primary") draftPrimary else draftSecondary
        ColorDegreePaletteDialog(
            initialColor = targetColor,
            onColorSelected = { colorInt ->
                if (colorPaletteDialogFor == "primary") {
                    draftPrimary = colorInt
                } else {
                    draftSecondary = colorInt
                }
            },
            onDismiss = { colorPaletteDialogFor = null }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_icon_preview_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(draftSecondary), Color(draftPrimary))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.primary_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorSwatchRow(
                selectedColor = draftPrimary,
                onColorSelected = { colorInt ->
                    draftPrimary = colorInt
                },
                onCustomClicked = {
                    colorPaletteDialogFor = "primary"
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.secondary_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorSwatchRow(
                selectedColor = draftSecondary,
                onColorSelected = { colorInt ->
                    draftSecondary = colorInt
                },
                onCustomClicked = {
                    colorPaletteDialogFor = "secondary"
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    draftPrimary = com.mohamedaminelouati.oplayer.ui.theme.DefaultDarkPrimaryInt
                    draftSecondary = com.mohamedaminelouati.oplayer.ui.theme.DefaultDarkSecondaryInt
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Restore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.reset_default_colors))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    themeViewModel.saveAppIconColors(context, draftPrimary, draftSecondary)
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.app_icon_saved),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.app_icon_save))
            }
        }
    }
}

@Composable
private fun AudioOnlySetting() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(context) }
    val scope = rememberCoroutineScope()
    val enabled by prefs.audioOnlyVideos.collectAsStateWithLifecycle(initialValue = false)
    ListItem(
        headlineContent = { Text("Reproducir vídeos de YouTube solo con audio", fontWeight = FontWeight.Medium) },
        supportingContent = {
            Text(
                "Ahorra datos y permite escuchar con la pantalla apagada.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingContent = { SettingIcon(Icons.Default.Headphones) },
        trailingContent = {
            Switch(
                checked = enabled,
                onCheckedChange = { value -> scope.launch { prefs.saveAudioOnlyVideos(value) } },
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun CrossfadeSetting() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(context) }
    val scope = rememberCoroutineScope()
    val current by prefs.crossfadeSeconds.collectAsStateWithLifecycle(initialValue = 0)
    ListItem(
        headlineContent = { Text("Fundido entre canciones", fontWeight = FontWeight.Medium) },
        supportingContent = {
            Text(
                if (current == 0) "Desactivado" else "Baja el volumen los últimos ${current} s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingContent = { SettingIcon(Icons.Default.Timer) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf(0, 3, 6, 9, 12).forEach { seconds ->
            androidx.compose.material3.FilterChip(
                selected = current == seconds,
                onClick = { scope.launch { prefs.saveCrossfadeSeconds(seconds) } },
                label = { Text(if (seconds == 0) "Off" else "${seconds}s") },
            )
        }
    }
}

/**
 * Guia para que el sistema no mate el servicio de reproduccion en segundo plano.
 * MIUI y otras capas cierran procesos de forma agresiva, y sin el ajuste manual la
 * musica se corta aunque el foreground service este activo (VT-209).
 */
@Composable
fun SettingsBatteryGuideSection(context: android.content.Context) {
    // Bloque 7: comprobaciones en vivo del estado de reproduccion en segundo plano.
    val checks = remember { mutableStateOf<List<Triple<String, Boolean, String>>>(emptyList()) }
    LaunchedEffect(Unit) {
        val pm = context.getSystemService(android.content.Context.POWER_SERVICE)
            as? android.os.PowerManager
        val ignoringBattery = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        val notifications = androidx.core.app.NotificationManagerCompat
            .from(context).areNotificationsEnabled()
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE)
            as? android.net.ConnectivityManager
        val dataSaver = cm?.restrictBackgroundStatus ==
            android.net.ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED
        checks.value = listOf(
            Triple(
                "Sin restriccion de bateria",
                ignoringBattery,
                "Sin esto el sistema puede cortar la musica con la pantalla apagada.",
            ),
            Triple(
                "Notificaciones permitidas",
                notifications,
                "La notificacion de reproduccion y los controles del bloqueo la necesitan.",
            ),
            Triple(
                "Ahorro de datos desactivado",
                !dataSaver,
                "El ahorro de datos puede cortar el streaming de YouTube.",
            ),
        )
    }

    val brands = listOf(
        "Xiaomi / Redmi / POCO" to
            "Ajustes > Bateria y rendimiento > Ahorro de bateria > Sin restricciones. " +
            "Ademas activa Inicio automatico para SpotyRip.",
        "Samsung" to
            "Ajustes > Bateria > Limites de uso en segundo plano. " +
            "Quita SpotyRip de las apps que el sistema suspende.",
        "Huawei / Honor" to
            "Ajustes > Bateria > Inicio de aplicaciones > SpotyRip > " +
            "Administrar manualmente: activa todos los permisos.",
        "OPPO / Realme / OnePlus" to
            "Ajustes > Bateria > Optimizacion de bateria > SpotyRip > No optimizar.",
        "Vivo / iQOO" to
            "Ajustes > Bateria > Consumo elevado en segundo plano. " +
            "Permite que SpotyRip siga activo.",
        "Android puro" to
            "Ajustes > Apps > SpotyRip > Bateria > Sin restricciones.",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column {
            ListItem(
                headlineContent = {
                    Text("Estado de la reproduccion", fontWeight = FontWeight.Medium)
                },
                supportingContent = {
                    Text("Comprobaciones hechas ahora mismo en tu telefono.")
                },
                leadingContent = { SettingIcon(Icons.Default.BatteryAlert) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
            checks.value.forEach { (label, ok, hint) ->
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                )
                ListItem(
                    headlineContent = { Text(label, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text(if (ok) "Correcto" else hint) },
                    leadingContent = {
                        Icon(
                            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (ok) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error,
                        )
                    },
                    trailingContent = {
                        if (!ok) {
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    // 7.2: abre el ajuste del sistema correspondiente.
                                    val intent = when (label) {
                                        "Notificaciones permitidas" ->
                                            android.content.Intent(
                                                android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                                            ).putExtra(
                                                android.provider.Settings.EXTRA_APP_PACKAGE,
                                                context.packageName,
                                            )
                                        "Ahorro de datos desactivado" ->
                                            android.content.Intent(
                                                android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS,
                                            )
                                        else ->
                                            android.content.Intent(
                                                android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
                                            )
                                    }.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(intent) }
                                },
                            ) { Text("Resolver") }
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column {
            ListItem(
                headlineContent = {
                    Text("Si la musica se corta sola", fontWeight = FontWeight.Medium)
                },
                supportingContent = {
                    Text(
                        "Muchos telefonos cierran la reproduccion en segundo plano. " +
                            "Estos ajustes lo evitan y van por marca.",
                    )
                },
                leadingContent = { SettingIcon(Icons.Default.BatteryAlert) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )

            brands.forEach { (brand, steps) ->
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                )
                ListItem(
                    headlineContent = { Text(brand, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text(steps) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            )
            ListItem(
                headlineContent = {
                    Text("Abrir los ajustes de bateria", fontWeight = FontWeight.Medium)
                },
                supportingContent = {
                    Text("Abre la pantalla del sistema para quitar la restriccion.")
                },
                leadingContent = { SettingIcon(Icons.Default.Settings) },
                modifier = Modifier.clickable {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                        .onFailure {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.provider.Settings.ACTION_SETTINGS,
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                        }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}

