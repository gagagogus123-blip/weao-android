package gg.weao.companion.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import gg.weao.companion.ui.components.glass
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.VersionsUiState
import gg.weao.companion.data.RobloxPlatform
import gg.weao.companion.data.RobloxVersionEntry
import gg.weao.companion.data.RobloxVersions
import gg.weao.companion.ui.components.CachedBanner
import gg.weao.companion.ui.components.EmptyState
import gg.weao.companion.ui.components.ErrorBanner
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.MontserratFamily
import gg.weao.companion.ui.theme.WEAOAmber
import gg.weao.companion.ui.theme.WEAOBlue
import gg.weao.companion.ui.theme.WEAOGreen
import gg.weao.companion.ui.theme.WEAOPurple
import gg.weao.companion.ui.theme.isLightTheme
import gg.weao.companion.util.WeaoDates
import gg.weao.companion.util.copyToClipboard
import gg.weao.companion.util.openUrl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class VersionTab(val labelRes: Int, val noteRes: Int) {
    CURRENT(R.string.tab_current, R.string.current_note),
    FUTURE(R.string.tab_future, R.string.future_note),
    PAST(R.string.tab_past, R.string.past_note)
}

@Composable
fun VersionsScreen(
    dockPadding: androidx.compose.ui.unit.Dp,
    state: VersionsUiState,
    onRefresh: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val scope = rememberCoroutineScope()
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = remember { VersionTab.entries }
    val tab = tabs[tabIndex.coerceIn(tabs.indices)]
    val versions: RobloxVersions? = when (tab) {
        VersionTab.CURRENT -> state.current
        VersionTab.FUTURE -> state.future
        VersionTab.PAST -> state.past
    }
    val linkError = stringResource(R.string.open_link_error)
    val justNow = stringResource(R.string.just_now)
    val reduceMotion = LocalReduceMotion.current
    val syncText = state.lastSync?.let { timestamp ->
        val relative = if (System.currentTimeMillis() - timestamp < 60_000L) {
            justNow
        } else {
            WeaoDates.relative(timestamp)
        }
        relative?.let { stringResource(R.string.synced_ago, it) }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = dockPadding + 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.versions_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.versions_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onRefresh, enabled = !state.isRefreshing, modifier = Modifier.glass()) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.refresh),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item(key = "tabs") {
                VersionTabs(
                    selectedIndex = tabIndex,
                    tabs = tabs,
                    onSelect = { tabIndex = it }
                )
            }

            if (state.error != null) {
                item(key = "error") {
                    ErrorBanner(message = state.error, onRetry = onRefresh)
                }
            }

            if (state.fromCache && versions != null) {
                item(key = "cache") {
                    CachedBanner(savedAt = state.lastSync)
                }
            }

            item(key = "note") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(
                            RoundedCornerShape(16.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(tab.noteRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {
                versions == null && state.isLoading -> {
                    item(key = "loading") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.loading_versions),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                versions == null -> {
                    item(key = "empty") {
                        EmptyState(
                            title = stringResource(R.string.empty_title),
                            message = stringResource(R.string.versions_error),
                            actionLabel = stringResource(R.string.retry),
                            onAction = onRefresh
                        )
                    }
                }

                else -> {
                    val platforms = RobloxPlatform.entries.filter { versions.entries.containsKey(it) }
                    if (platforms.isEmpty()) {
                        item(key = "empty_platforms") {
                            EmptyState(
                                title = stringResource(R.string.empty_title),
                                message = stringResource(R.string.versions_error)
                            )
                        }
                    } else {
                        platforms.forEach { platform ->
                            item(key = "version_${tab.name}_${platform.name}") {
                                Box(
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = if (reduceMotion) snap() else tween(220, easing = IosMotion.Decelerate),
                                        placementSpec = if (reduceMotion) snap() else IosMotion.smoothSpring(),
                                        fadeOutSpec = if (reduceMotion) snap() else tween(140, easing = IosMotion.Smooth)
                                    )
                                ) {
                                    VersionCard(
                                        platform = platform,
                                        entry = versions.entries.getValue(platform),
                                        onCopy = { hash ->
                                            copyToClipboard(context, "version", hash)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    resources.getString(R.string.hash_copied)
                                                )
                                            }
                                        },
                                        onOpenRdd = { url ->
                                            openUrl(context, url) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(linkError)
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "hashes_note") {
                Text(
                    text = stringResource(R.string.versions_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)
                )
            }

            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (syncText != null) {
                        Text(
                            text = syncText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionTabs(
    selectedIndex: Int,
    tabs: List<VersionTab>,
    onSelect: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val reduceMotion = LocalReduceMotion.current
    val light = isLightTheme()
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    var dragging by remember { mutableStateOf(false) }
    var dragTarget by remember { mutableIntStateOf(selectedIndex) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var pressed by remember { mutableStateOf(false) }
    val motion = if (reduceMotion) snap<Float>() else IosMotion.snappySpring()

    Box(Modifier.glass(elevation = 4.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(4.dp)
                .fillMaxWidth()
                .height(40.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val step = with(density) { tabWidth.toPx() }
            val maxX = step * tabs.lastIndex
            val activeIndex = if (dragging) dragTarget else selectedIndex
            val targetX = if (dragging) dragX else selectedIndex * step
            val x by animateFloatAsState(
                targetValue = targetX,
                animationSpec = if (dragging) snap() else motion,
                label = "versionTabLensX"
            )
            val trailX by animateFloatAsState(
                targetValue = targetX,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = 0.72f,
                    stiffness = 300f
                ),
                label = "versionTabLensTrail"
            )
            val lift by animateFloatAsState(
                targetValue = if (pressed || dragging) 1f else 0f,
                animationSpec = motion,
                label = "versionTabLift"
            )
            val stretchPx = abs(x - trailX)
            val stretchRatio = if (step > 0f) (stretchPx / step).coerceIn(0f, 0.45f) else 0f
            val centerX = (x + trailX) * 0.5f
            val extraW = if (reduceMotion) 0f else stretchPx * 0.50f

            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            pressed = true
                            try { waitForUpOrCancellation() } finally { pressed = false }
                        }
                    }
                    .pointerInput(step, selectedIndex, tabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragging = true
                                dragTarget = selectedIndex
                                dragX = (it.x - step / 2f).coerceIn(0f, maxX)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragX = (change.position.x - step / 2f).coerceIn(0f, maxX)
                                val next = (dragX / step).roundToInt().coerceIn(tabs.indices)
                                if (next != dragTarget) {
                                    dragTarget = next
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragCancel = { dragging = false },
                            onDragEnd = {
                                dragging = false
                                onSelect(dragTarget)
                            }
                        )
                    }
            ) {
                // Sliding Liquid Glass bubble pill
                Box(
                    Modifier
                        .offset { IntOffset((centerX - extraW * 0.5f).roundToInt(), 0) }
                        .width(tabWidth + with(density) { extraW.toDp() })
                        .height(40.dp)
                        .graphicsLayer {
                            scaleX = 1f + 0.03f * lift + stretchRatio * 0.12f
                            scaleY = 1f + 0.07f * lift - stretchRatio * 0.05f
                        }
                        .shadow(
                            elevation = (2f + 4f * lift).dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = accent.copy(alpha = if (light) 0.16f else 0.30f),
                            spotColor = Color.Black.copy(alpha = if (light) 0.12f else 0.32f)
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (light) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.16f),
                                    accent.copy(alpha = if (light) 0.14f else 0.28f),
                                    accent.copy(alpha = if (light) 0.18f else 0.20f)
                                )
                            )
                        )
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (light) 0.36f else 0.22f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.35f, size.height * 0.10f),
                                    radius = size.width * 0.56f
                                ),
                                radius = size.width * 0.56f,
                                center = Offset(size.width * 0.35f, size.height * 0.10f)
                            )
                        }
                        .border(
                            width = if (light) 1.dp else 0.9.dp,
                            brush = Brush.linearGradient(
                                0f to if (light) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.56f),
                                0.5f to accent.copy(alpha = if (light) 0.28f else 0.24f),
                                1f to if (light) accent.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.38f)
                            ),
                            shape = CircleShape
                        )
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = index == activeIndex
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) colors.primary else colors.onSurfaceVariant,
                            animationSpec = if (reduceMotion) snap() else tween(180, easing = IosMotion.Smooth),
                            label = "versionTabColor"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(CircleShape)
                                .clickable(interactionSource = null, indication = null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = contentColor,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionCard(
    platform: RobloxPlatform,
    entry: RobloxVersionEntry,
    onCopy: (String) -> Unit,
    onOpenRdd: (String) -> Unit
) {
    val context = LocalContext.current
    var copied by remember(entry.hash) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1200)
            copied = false
        }
    }
    val human = entry.humanVersion?.takeIf { it.isNotBlank() && it != entry.hash }
    val updated = WeaoDates.relativeLower(entry.updatedAt)
    val absolute = WeaoDates.absolute(context, entry.updatedAt)
    val binaryType = when (platform) {
        RobloxPlatform.WINDOWS -> "WindowsPlayer"
        RobloxPlatform.MAC -> "MacPlayer"
        else -> null
    }
    val rddUrl = if (binaryType != null && entry.hash.startsWith("version-")) {
        "https://rdd.weao.gg/?channel=LIVE&binaryType=$binaryType&version=${entry.hash}"
    } else {
        null
    }
    val accent = platform.accent()

    Box(Modifier.glass(MaterialTheme.shapes.large, elevation = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = platform.icon(),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = platform.label(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.10f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
                IconButton(onClick = {
                    onCopy(entry.hash)
                    copied = true
                }) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = copied,
                            transitionSpec = {
                                (fadeIn(tween(140)) + scaleIn(initialScale = 0.7f)) togetherWith
                                    (fadeOut(tween(100)) + scaleOut(targetScale = 0.7f))
                            },
                            label = "hashCopyIcon"
                        ) { done ->
                            Icon(
                                imageVector = if (done) Icons.Rounded.Check
                                else Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(
                                    if (done) R.string.hash_copied else R.string.copy_hash
                                ),
                                tint = if (done) accent
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (human != null) {
                Text(
                    text = human,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = entry.hash,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                val isDeployHash = entry.hash.startsWith("version-")
                Text(
                    text = entry.hash,
                    fontFamily = if (isDeployHash) FontFamily.Monospace else MontserratFamily,
                    fontSize = if (isDeployHash) 17.sp else 22.sp,
                    fontWeight = if (isDeployHash) FontWeight.Medium else FontWeight.SemiBold,
                    letterSpacing = 0.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (updated != null) {
                            stringResource(R.string.deploy_date, updated)
                        } else {
                            stringResource(R.string.version_unknown)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (absolute != null) {
                        Text(
                            text = absolute,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (rddUrl != null) {
                    TextButton(
                        onClick = { onOpenRdd(rddUrl) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.deploy_history),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RobloxPlatform.label(): String = when (this) {
    RobloxPlatform.WINDOWS -> stringResource(R.string.platform_windows)
    RobloxPlatform.MAC -> stringResource(R.string.platform_mac)
    RobloxPlatform.ANDROID -> stringResource(R.string.platform_android)
    RobloxPlatform.IOS -> stringResource(R.string.platform_ios)
}

private fun RobloxPlatform.icon(): ImageVector = when (this) {
    RobloxPlatform.WINDOWS -> Icons.Rounded.DesktopWindows
    RobloxPlatform.MAC -> Icons.Rounded.LaptopMac
    RobloxPlatform.ANDROID -> Icons.Rounded.PhoneAndroid
    RobloxPlatform.IOS -> Icons.Rounded.PhoneIphone
}

@Composable
private fun RobloxPlatform.accent(): Color {
    val spec = gg.weao.companion.ui.theme.LocalThemeSpec.current
    return when (this) {
        RobloxPlatform.WINDOWS -> MaterialTheme.colorScheme.primary
        RobloxPlatform.MAC -> MaterialTheme.colorScheme.tertiary
        RobloxPlatform.ANDROID -> spec.statusUpdated
        RobloxPlatform.IOS -> spec.statusKey
    }
}
