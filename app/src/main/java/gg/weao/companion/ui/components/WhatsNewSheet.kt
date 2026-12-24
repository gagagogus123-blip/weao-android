package gg.weao.companion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.BuildConfig
import gg.weao.companion.R
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.motionAwareFloat
import kotlinx.coroutines.delay

private data class VersionLog(
    val version: String,
    val taglineRes: Int,
    val bodyRes: Int,
    val icon: ImageVector
)

private val versionLogs = listOf(
    VersionLog(
        "1.10.33",
        R.string.log_1_10_33_tagline,
        R.string.log_1_10_33_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.32",
        R.string.log_1_10_32_tagline,
        R.string.log_1_10_32_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.31",
        R.string.log_1_10_31_tagline,
        R.string.log_1_10_31_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.30",
        R.string.log_1_10_30_tagline,
        R.string.log_1_10_30_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.29",
        R.string.log_1_10_29_tagline,
        R.string.log_1_10_29_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.28",
        R.string.log_1_10_28_tagline,
        R.string.log_1_10_28_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.27",
        R.string.log_1_10_27_tagline,
        R.string.log_1_10_27_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.26",
        R.string.log_1_10_26_tagline,
        R.string.log_1_10_26_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.25",
        R.string.log_1_10_25_tagline,
        R.string.log_1_10_25_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.24",
        R.string.log_1_10_24_tagline,
        R.string.log_1_10_24_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.23",
        R.string.log_1_10_23_tagline,
        R.string.log_1_10_23_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.22",
        R.string.log_1_10_22_tagline,
        R.string.log_1_10_22_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.21",
        R.string.log_1_10_21_tagline,
        R.string.log_1_10_21_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.20",
        R.string.log_1_10_20_tagline,
        R.string.log_1_10_20_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.19",
        R.string.log_1_10_19_tagline,
        R.string.log_1_10_19_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.18",
        R.string.log_1_10_18_tagline,
        R.string.log_1_10_18_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.17",
        R.string.log_1_10_17_tagline,
        R.string.log_1_10_17_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.16",
        R.string.log_1_10_16_tagline,
        R.string.log_1_10_16_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.15",
        R.string.log_1_10_15_tagline,
        R.string.log_1_10_15_body,
        Icons.Rounded.TextFields
    ),
    VersionLog(
        "1.10.14",
        R.string.log_1_10_14_tagline,
        R.string.log_1_10_14_body,
        Icons.Rounded.Language
    ),
    VersionLog(
        "1.10.13",
        R.string.log_1_10_13_tagline,
        R.string.log_1_10_13_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.12",
        R.string.log_1_10_12_tagline,
        R.string.log_1_10_12_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.11",
        R.string.log_1_10_11_tagline,
        R.string.log_1_10_11_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.10",
        R.string.log_1_10_10_tagline,
        R.string.log_1_10_10_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.9",
        R.string.log_1_10_9_tagline,
        R.string.log_1_10_9_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.8",
        R.string.log_1_10_8_tagline,
        R.string.log_1_10_8_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.7",
        R.string.log_1_10_7_tagline,
        R.string.log_1_10_7_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.6",
        R.string.log_1_10_6_tagline,
        R.string.log_1_10_6_body,
        Icons.Rounded.Language
    ),
    VersionLog(
        "1.10.5",
        R.string.log_1_10_5_tagline,
        R.string.log_1_10_5_body,
        Icons.Rounded.Language
    ),
    VersionLog(
        "1.10.4",
        R.string.log_1_10_4_tagline,
        R.string.log_1_10_4_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.10.3",
        R.string.log_1_10_3_tagline,
        R.string.log_1_10_3_body,
        Icons.Rounded.Tune
    ),
    VersionLog(
        "1.10.2",
        R.string.log_1_10_2_tagline,
        R.string.log_1_10_2_body,
        Icons.Rounded.Tune
    ),
    VersionLog(
        "1.10.1",
        R.string.log_1_10_1_tagline,
        R.string.log_1_10_1_body,
        Icons.Rounded.Tune
    ),
    VersionLog(
        "1.10.0",
        R.string.log_1_10_0_tagline,
        R.string.log_1_10_0_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.9.9",
        R.string.log_1_9_9_tagline,
        R.string.log_1_9_9_body,
        Icons.Rounded.AutoAwesome
    ),
    VersionLog(
        "1.9.8",
        R.string.log_1_9_8_tagline,
        R.string.log_1_9_8_body,
        Icons.Rounded.TouchApp
    ),
    VersionLog(
        "1.9.7",
        R.string.log_1_9_7_tagline,
        R.string.log_1_9_7_body,
        Icons.Rounded.TouchApp
    ),
    VersionLog(
        "1.9.6",
        R.string.log_1_9_6_tagline,
        R.string.log_1_9_6_body,
        Icons.Rounded.TouchApp
    ),
    VersionLog(
        "1.9.5",
        R.string.log_1_9_5_tagline,
        R.string.log_1_9_5_body,
        Icons.Rounded.SystemUpdateAlt
    ),
    VersionLog(
        "1.9.4",
        R.string.log_1_9_4_tagline,
        R.string.log_1_9_4_body,
        Icons.Rounded.SystemUpdateAlt
    ),
    VersionLog("1.9.3", R.string.log_1_9_3_tagline, R.string.log_1_9_3_body, Icons.Rounded.TouchApp),
    VersionLog("1.9.2", R.string.log_1_9_2_tagline, R.string.log_1_9_2_body, Icons.Rounded.TouchApp),
    VersionLog("1.9.1", R.string.log_1_9_1_tagline, R.string.log_1_9_1_body, Icons.Rounded.TouchApp),
    VersionLog("1.9.0", R.string.log_1_9_0_tagline, R.string.log_1_9_0_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.8.9", R.string.log_1_8_9_tagline, R.string.log_1_8_9_body, Icons.Rounded.EditNote),
    VersionLog("1.8.8", R.string.log_1_8_8_tagline, R.string.log_1_8_8_body, Icons.Rounded.Insights),
    VersionLog("1.8.7", R.string.log_1_8_7_tagline, R.string.log_1_8_7_body, Icons.Rounded.Percent),
    VersionLog("1.8.6", R.string.log_1_8_6_tagline, R.string.log_1_8_6_body, Icons.Rounded.Percent),
    VersionLog("1.8.5", R.string.log_1_8_5_tagline, R.string.log_1_8_5_body, Icons.Rounded.Percent),
    VersionLog(
        "1.8.4",
        R.string.log_1_8_4_tagline,
        R.string.log_1_8_4_body,
        Icons.AutoMirrored.Rounded.CompareArrows
    ),
    VersionLog("1.8.3", R.string.log_1_8_3_tagline, R.string.log_1_8_3_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.8.2", R.string.log_1_8_2_tagline, R.string.log_1_8_2_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.8.1", R.string.log_1_8_1_tagline, R.string.log_1_8_1_body, Icons.Rounded.TouchApp),
    VersionLog("1.8.0", R.string.log_1_8_0_tagline, R.string.log_1_8_0_body, Icons.Rounded.SystemUpdateAlt),
    VersionLog("1.7.0", R.string.log_1_7_0_tagline, R.string.log_1_7_0_body, Icons.Rounded.Code),
    VersionLog("1.6.0", R.string.log_1_6_0_tagline, R.string.log_1_6_0_body, Icons.Rounded.Storefront),
    VersionLog("1.5.0", R.string.log_1_5_0_tagline, R.string.log_1_5_0_body, Icons.Rounded.Storefront),
    VersionLog("1.4.0", R.string.log_1_4_0_tagline, R.string.log_1_4_0_body, Icons.Rounded.Storefront),
    VersionLog("1.3.0", R.string.log_1_3_0_tagline, R.string.log_1_3_0_body, Icons.Rounded.TouchApp),
    VersionLog("1.2.3", R.string.log_1_2_3_tagline, R.string.log_1_2_3_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.2.2", R.string.log_1_2_2_tagline, R.string.log_1_2_2_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.2.1", R.string.log_1_2_1_tagline, R.string.log_1_2_1_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.2.0", R.string.log_1_2_0_tagline, R.string.log_1_2_0_body, Icons.Rounded.AutoAwesome),
    VersionLog("1.1.0", R.string.log_1_1_0_tagline, R.string.log_1_1_0_body, Icons.Rounded.AutoAwesome)
)

@Composable
fun WhatsNewSheet(onDismiss: () -> Unit) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var revealed by remember { mutableStateOf(false) }
    val reduceMotion = LocalReduceMotion.current
    LaunchedEffect(Unit) { revealed = true }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = WeaoSheetShape,
        containerColor = weaoSheetContainerColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = weaoSheetScrimColor()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 2.dp,
                    bottom = 8.dp
                )
            ) {
                item(key = "header") {
                    AnimatedVisibility(
                        visible = revealed,
                        enter = if (reduceMotion) EnterTransition.None else fadeIn(tween(320, easing = IosMotion.Decelerate)) +
                            slideInVertically(
                                initialOffsetY = { -it / 5 },
                                animationSpec = tween(380, easing = IosMotion.Decelerate)
                            )
                    ) {
                        HistoryHeader()
                    }
                }
                itemsIndexed(versionLogs, key = { _, log -> log.version }) { index, log ->
                    VersionLogItem(
                        log = log,
                        isCurrent = log.version == BuildConfig.VERSION_NAME,
                        isLast = index == versionLogs.lastIndex,
                        index = index
                    )
                }
                item(key = "footer") {
                    HistoryFooter()
                }
            }

            AnimatedVisibility(
                visible = revealed,
                enter = if (reduceMotion) EnterTransition.None else fadeIn(tween(260, delayMillis = 180)) +
                    slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = tween(360, easing = FastOutSlowInEasing)
                    )
            ) {
                PinnedContinueBar(onDismiss = onDismiss)
            }
        }
    }
}

@Composable
private fun HistoryHeader() {
    Column(Modifier.padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMark(size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name) + " " + BuildConfig.VERSION_NAME,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.whats_new_history_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.whats_new_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.whats_new_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.whats_new_history_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = stringResource(
                    R.string.whats_new_history_summary,
                    versionLogs.size,
                    versionLogs.last().version,
                    versionLogs.first().version
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun VersionLogItem(
    log: VersionLog,
    isCurrent: Boolean,
    isLast: Boolean,
    index: Int
) {
    var visible by remember(log.version) { mutableStateOf(false) }
    LaunchedEffect(log.version) {
        delay(if (isCurrent) 80L else (index * 32L).coerceAtMost(380L))
        visible = true
    }

    val reduceMotion = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) EnterTransition.None else fadeIn(tween(260, easing = IosMotion.Decelerate)) +
            slideInVertically(
                initialOffsetY = { it / 6 },
                animationSpec = tween(360, easing = IosMotion.Decelerate)
            ) +
            scaleIn(
                initialScale = 0.975f,
                animationSpec = tween(360, easing = IosMotion.Decelerate)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            TimelineRail(
                icon = log.icon,
                isCurrent = isCurrent,
                isLast = isLast,
                modifier = Modifier
                    .width(36.dp)
                    .fillMaxHeight()
            )
            Spacer(Modifier.width(10.dp))
            VersionCard(
                log = log,
                isCurrent = isCurrent,
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun TimelineRail(
    icon: ImageVector,
    isCurrent: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrent) {
                val glow = rememberInfiniteTransition(label = "versionGlow")
                val glowAlpha by glow.motionAwareFloat(
                    initialValue = 0.2f,
                    targetValue = 0.65f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "versionGlowAlpha"
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .border(1.dp, primary.copy(alpha = glowAlpha), CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                    .border(
                        1.dp,
                        if (isCurrent) primary.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isCurrent) primary else muted.copy(alpha = 0.48f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        if (!isLast) {
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(
                        if (isCurrent) {
                            Brush.verticalGradient(
                                listOf(primary.copy(alpha = 0.45f), primary.copy(alpha = 0.1f))
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)
                                )
                            )
                        }
                    )
            )
        }
    }
}

@Composable
private fun VersionCard(
    log: VersionLog,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = if (isCurrent) primary else MaterialTheme.colorScheme.onSurfaceVariant
    val titleColor = if (isCurrent) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    val bodyColor = if (isCurrent) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    Column(
        modifier = modifier
            .glass(MaterialTheme.shapes.medium, tint = if (isCurrent) primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "v" + log.version,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            if (isCurrent) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.14f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.whats_new_current_version),
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = log.icon,
                contentDescription = null,
                tint = accent.copy(alpha = if (isCurrent) 0.6f else 0.32f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(log.taglineRes),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))
        stringResource(log.bodyRes)
            .split("\n")
            .filter { it.isNotBlank() }
            .forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (isCurrent) 0.75f else 0.38f))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = bodyColor
                    )
                }
            }
    }
}

@Composable
private fun HistoryFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandMark(size = 28.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.whats_new_history_end),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PinnedContinueBar(onDismiss: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, MaterialTheme.colorScheme.surface)
                    )
                )
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = androidx.compose.foundation.shape.CircleShape
                ) {
                    Text(stringResource(R.string.whats_new_continue))
                }
            }
        }
    }
}
