package gg.weao.companion.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CurrencyRuble
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import gg.weao.companion.ui.components.glass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import gg.weao.companion.BuildConfig
import gg.weao.companion.R
import gg.weao.companion.UpdateUiState
import gg.weao.companion.data.AppLanguage
import gg.weao.companion.data.AppTextSize
import gg.weao.companion.ui.components.BrandMark
import gg.weao.companion.ui.components.CardDivider
import gg.weao.companion.ui.components.InfoCard
import gg.weao.companion.ui.components.LinkRow
import gg.weao.companion.ui.components.WeaoSwitch
import gg.weao.companion.ui.theme.AppTheme
import gg.weao.companion.ui.theme.AppAccent
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.iosPressScale
import gg.weao.companion.ui.theme.isLightTheme
import gg.weao.companion.util.openUrl
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(
    dockPadding: androidx.compose.ui.unit.Dp,
    theme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    accent: AppAccent,
    onAccentChange: (AppAccent) -> Unit,
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    textSize: AppTextSize,
    onTextSizeChange: (AppTextSize) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    simpleMode: Boolean,
    onFullModeChange: (Boolean) -> Unit,
    onRandomExploit: () -> Unit,
    onOpenSwipeDeck: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenKeyMarkets: () -> Unit,
    autoUpdate: Boolean,
    updateState: UpdateUiState,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onClearCache: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenLaunchPreview: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val linkError = stringResource(R.string.open_link_error)
    var languageDialog by remember { mutableStateOf(false) }
    val languageLabel = if (appLanguage.isSystem) {
        stringResource(R.string.language_system)
    } else {
        appLanguage.nativeName
    }

    fun selectTheme(option: AppTheme) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onThemeChange(option)
    }

    fun selectAccent(option: AppAccent) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onAccentChange(option)
    }

    fun open(url: String) {
        openUrl(context, url) {
            scope.launch { snackbarHostState.showSnackbar(linkError) }
        }
    }

    val updateStatus = when {
        updateState.isChecking -> stringResource(R.string.update_checking)
        updateState.error -> stringResource(R.string.update_error_title)
        updateState.available && updateState.info != null ->
            stringResource(R.string.update_new_version, updateState.info.versionName)
        updateState.checkCompleted -> stringResource(R.string.update_up_to_date)
        else -> stringResource(R.string.update_current, BuildConfig.VERSION_NAME)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = dockPadding + 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.more_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.unofficial) + " · v" + BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(Modifier.size(50.dp).glass(), contentAlignment = Alignment.Center) { BrandMark(size = 38.dp) }
            }
        }

        item(key = "ui_mode") {
            InfoCard(title = stringResource(R.string.ui_mode_title)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                        .clickable { onFullModeChange(simpleMode) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ui_mode_full_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (simpleMode) R.string.ui_mode_full_sub
                                else R.string.ui_mode_full_on_sub
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    WeaoSwitch(
                        checked = !simpleMode,
                        onCheckedChange = onFullModeChange
                    )
                }
            }
        }

        item(key = "language") {
            InfoCard(
                title = stringResource(R.string.language_title),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { languageDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = languageLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.language_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        item(key = "text_size") {
            InfoCard(
                title = stringResource(R.string.text_size_title),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.text_size_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                val light = isLightTheme()
                val sizeEntries = AppTextSize.entries
                val selectedSizeIdx = sizeEntries.indexOf(textSize).coerceAtLeast(0)
                Box(Modifier.fillMaxWidth().glass(CircleShape)) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        val segWidth = maxWidth / sizeEntries.size
                        val indicatorOffset by animateDpAsState(
                            targetValue = segWidth * selectedSizeIdx,
                            animationSpec = if (reduceMotion) snap() else IosMotion.snappySpring(),
                            label = "textSizeLensOffset"
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(segWidth)
                                .height(46.dp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = CircleShape,
                                    clip = false,
                                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    spotColor = Color.Black.copy(alpha = if (light) 0.10f else 0.28f)
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (light) 0.68f else 0.16f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = if (light) 0.15f else 0.28f)
                                        )
                                    )
                                )
                                .border(
                                    0.85.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (light) 0.96f else 0.50f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        )
                                    ),
                                    CircleShape
                                )
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            sizeEntries.forEach { option ->
                                val selected = textSize == option
                                val labelColor by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    animationSpec = if (reduceMotion) snap() else tween(180, easing = IosMotion.Smooth),
                                    label = "textSizeLabel_${option.key}"
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(CircleShape)
                                        .clickable(interactionSource = null, indication = null) {
                                            if (!selected) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onTextSizeChange(option)
                                            }
                                        },
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(option.labelRes()),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = labelColor,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${(option.scale * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "reduce_motion") {
            InfoCard(
                title = stringResource(R.string.reduce_motion_title),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.reduce_motion_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    WeaoSwitch(
                        checked = reduceMotion,
                        onCheckedChange = onReduceMotionChange
                    )
                }
            }
        }

        if (!simpleMode) {
            item(key = "appearance") {
                InfoCard(
                    title = stringResource(R.string.appearance),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                AppTheme.entries.forEachIndexed { index, option ->
                    if (index > 0) CardDivider()
                    val selected = theme == option
                    val rowBackground by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else androidx.compose.ui.graphics.Color.Transparent,
                        animationSpec = if (reduceMotion) snap() else tween(200),
                        label = "themeRowBackground"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(rowBackground)
                            .clickable { selectTheme(option) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemePreview(option = option, selected = selected)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(option.labelRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = selected,
                            onClick = { selectTheme(option) }
                        )
                    }
                }
            }
            }
            item(key = "accent") {
                InfoCard(
                    title = stringResource(R.string.accent_title),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.accent_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedContent(
                            targetState = accent,
                            transitionSpec = {
                                if (reduceMotion) {
                                    androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                                } else {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                }
                            },
                            label = "accentName"
                        ) { option ->
                            Text(
                                text = stringResource(option.labelRes),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf(accent.color, accent.secondary, accent.tertiary).forEach { dot ->
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dot)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppAccent.entries.forEach { option ->
                            val selected = accent == option
                            val swatchInteraction = remember(option.key) { MutableInteractionSource() }
                            val scale by animateFloatAsState(
                                targetValue = if (selected && !reduceMotion) 1.12f else 1f,
                                animationSpec = if (reduceMotion) snap() else IosMotion.bouncySpring(),
                                label = "accentScale_${option.key}"
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .iosPressScale(swatchInteraction, pressedScale = 0.88f, label = "accentPress_${option.key}")
                                    .clickable(
                                        interactionSource = swatchInteraction,
                                        indication = null,
                                        onClickLabel = stringResource(option.labelRes)
                                    ) { selectAccent(option) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        option.color.copy(alpha = 0.34f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .shadow(
                                            elevation = if (selected) 5.dp else 1.dp,
                                            shape = CircleShape,
                                            clip = false,
                                            ambientColor = option.color.copy(alpha = 0.45f),
                                            spotColor = option.color.copy(alpha = 0.55f)
                                        )
                                        .clip(CircleShape)
                                        .background(option.color)
                                        .drawBehind {
                                            val glintCenter = Offset(size.width * 0.34f, size.height * 0.28f)
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = 0.42f),
                                                        Color.Transparent
                                                    ),
                                                    center = glintCenter,
                                                    radius = size.width * 0.56f
                                                ),
                                                radius = size.width * 0.56f,
                                                center = glintCenter
                                            )
                                            val shadeCenter = Offset(size.width * 0.72f, size.height * 0.80f)
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color.Black.copy(alpha = 0.20f),
                                                        Color.Transparent
                                                    ),
                                                    center = shadeCenter,
                                                    radius = size.width * 0.62f
                                                ),
                                                radius = size.width * 0.62f,
                                                center = shadeCenter
                                            )
                                        }
                                        .border(
                                            width = if (selected) 1.5.dp else 0.9.dp,
                                            brush = Brush.linearGradient(
                                                listOf(
                                                    Color.White.copy(alpha = if (selected) 0.95f else 0.55f),
                                                    Color.White.copy(alpha = 0.18f)
                                                )
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (option.color.luminance() > 0.6f) {
                                                Color.Black
                                            } else {
                                                Color.White
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        item(key = "discover") {
            InfoCard(
                title = stringResource(R.string.discover),
                contentPadding = PaddingValues(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .clickable(onClick = onRandomExploit)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.random_exploit),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.random_exploit_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                CardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .clickable(onClick = onOpenSwipeDeck)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.swipe_deck_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.swipe_deck_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                CardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .clickable(onClick = onOpenCompare)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.compare_more),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.compare_more_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                CardDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(19.dp))
                        .clickable(onClick = onOpenKeyMarkets)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyRuble,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.key_markets_more_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.key_markets_more_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        }

        item(key = "updates") {
            InfoCard(
                title = stringResource(R.string.updates_title),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.update_auto),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.update_auto_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    WeaoSwitch(
                        checked = autoUpdate,
                        onCheckedChange = onToggleAutoUpdate
                    )
                }
                CardDivider()
                LinkRow(
                    icon = Icons.Rounded.SystemUpdateAlt,
                    title = stringResource(R.string.update_check),
                    subtitle = updateStatus,
                    onClick = onCheckUpdates
                )
            }
        }

        if (!simpleMode) {
            item(key = "links") {
                InfoCard(
                    title = stringResource(R.string.links),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                val links = remember {
                    listOf(
                        Triple(R.string.link_website, "https://weao.gg", Icons.Rounded.Language),
                        Triple(R.string.link_status, "https://status.whatexpsare.online", Icons.Rounded.Speed),
                        Triple(R.string.link_api, "https://docs.weao.xyz", Icons.AutoMirrored.Rounded.MenuBook),
                        Triple(R.string.link_discord, "https://discord.gg/weaoxyz", Icons.Rounded.Forum),
                        Triple(R.string.link_bloxproducts, "https://bloxproducts.com", Icons.Rounded.Storefront),
                        Triple(R.string.link_rdd, "https://rdd.weao.gg", Icons.Rounded.Download),
                        Triple(R.string.link_privacy, "https://weao.gg/legal/privacy", Icons.Rounded.PrivacyTip),
                        Triple(R.string.link_terms, "https://weao.gg/legal/terms", Icons.Rounded.Gavel)
                    )
                }
                links.forEachIndexed { index, (labelRes, url, icon) ->
                    if (index > 0) CardDivider()
                    LinkRow(
                        icon = icon,
                        title = stringResource(labelRes),
                        onClick = { open(url) }
                    )
                }
            }
        }

        item(key = "data_source") {
            InfoCard(title = stringResource(R.string.data_source)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.data_source_text),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "WhatExpsAre.Online",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { open("https://weao.gg") }
                        .padding(vertical = 2.dp)
                )
            }
        }
        }

        item(key = "about") {
            InfoCard(title = stringResource(R.string.about_app)) {
                Text(
                    text = stringResource(R.string.about_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.app_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenLaunchPreview,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.launch_preview),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenChangelog,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.whats_new_title),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                if (!simpleMode) {
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = {
                                onClearCache()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        resources.getString(R.string.cache_cleared)
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.clear_cache),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        item(key = "footer") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.made_with),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            }
        }
    }

    if (languageDialog) {
        AlertDialog(
            onDismissRequest = { languageDialog = false },
            title = { Text(stringResource(R.string.language_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AppLanguage.options.forEach { option ->
                        val selected = option.tag == appLanguage.tag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    languageDialog = false
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onLanguageChange(option)
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (option.isSystem) {
                                    stringResource(R.string.language_system)
                                } else {
                                    option.nativeName
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun ThemePreview(option: AppTheme, selected: Boolean) {
    val shape = RoundedCornerShape(9.dp)
    val background = when (option) {
        AppTheme.SYSTEM -> Brush.linearGradient(
            listOf(Color(0xFF171A1A), Color(0xFFF6F7F9))
        )
        AppTheme.DARK -> Brush.linearGradient(
            listOf(Color(0xFF1A1A1A), Color(0xFF292C2D))
        )
        AppTheme.LIGHT -> Brush.linearGradient(
            listOf(Color(0xFFF6F7F9), Color.White)
        )
        AppTheme.AMOLED -> Brush.linearGradient(
            listOf(Color.Black, Color(0xFF101212))
        )
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(shape)
            .background(background)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(15.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF9CA3AF))
            )
        }
    }
}

private fun AppTheme.labelRes(): Int = when (this) {
    AppTheme.SYSTEM -> R.string.theme_system
    AppTheme.DARK -> R.string.theme_dark
    AppTheme.LIGHT -> R.string.theme_light
    AppTheme.AMOLED -> R.string.theme_amoled
}

private fun AppTextSize.labelRes(): Int = when (this) {
    AppTextSize.SMALL -> R.string.text_size_small
    AppTextSize.DEFAULT -> R.string.text_size_default
    AppTextSize.LARGE -> R.string.text_size_large
}
