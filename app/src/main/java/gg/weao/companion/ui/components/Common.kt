package gg.weao.companion.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import gg.weao.companion.data.LightLogoTransformation
import gg.weao.companion.R
import gg.weao.companion.data.Exploit
import gg.weao.companion.data.ExploitSection
import gg.weao.companion.data.categoryRecommendationScore
import gg.weao.companion.data.isIdealRecommendation
import gg.weao.companion.data.recommendationScore
import gg.weao.companion.ui.theme.MontserratFamily
import gg.weao.companion.ui.theme.PoppinsFamily
import gg.weao.companion.ui.theme.WEAOAmber
import gg.weao.companion.ui.theme.WEAOBlue
import gg.weao.companion.ui.theme.WEAOGreen
import gg.weao.companion.ui.theme.WEAORed
import gg.weao.companion.ui.theme.motionAwareFloat
import gg.weao.companion.ui.theme.isLightTheme
import gg.weao.companion.ui.theme.StatusBlue
import gg.weao.companion.ui.theme.StatusGreen
import gg.weao.companion.ui.theme.StatusRed
import gg.weao.companion.util.WeaoDates
import kotlin.math.absoluteValue

@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 17.sp
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("What") }
            withStyle(SpanStyle(color = WEAOGreen)) { append("Exps") }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("Are.") }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append("Online") }
        },
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = fontSize,
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
fun LivePill(modifier: Modifier = Modifier, offline: Boolean = false) {
    val transition = rememberInfiniteTransition(label = "live")
    val dotAlpha by transition.motionAwareFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveDot"
    )
    val halo by transition.motionAwareFloat(
        initialValue = 0.65f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveHalo"
    )
    val accent = if (offline) WEAOAmber else WEAOGreen
    val dotColor = if (offline) WEAOAmber else WEAOGreen
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(12.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(12.dp)
                    .graphicsLayer {
                        scaleX = halo
                        scaleY = halo
                        alpha = ((1.45f - halo) / 0.8f * 0.30f).coerceIn(0f, 0.30f)
                    }
                    .border(1.dp, dotColor, CircleShape)
            )
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = dotAlpha))
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (offline) stringResource(R.string.offline).uppercase()
            else stringResource(R.string.live),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun StatusPill(updated: Boolean, modifier: Modifier = Modifier) {
    val background = if (updated) StatusGreen else StatusRed
    val label = stringResource(if (updated) R.string.badge_updated else R.string.badge_outdated)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun BadgeTint(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun BadgeSolid(
    text: String,
    background: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    val haptic = LocalHapticFeedback.current
    val scale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(isFavorite) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        if (isFavorite) {
            scale.animateTo(1.35f, tween(120))
            scale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            scale.animateTo(0.85f, tween(100))
            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
        }
    }
    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggle()
        },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            contentDescription = stringResource(
                if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites
            ),
            tint = if (isFavorite) WEAOAmber
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
        )
    }
}

@Composable
fun QuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val haptic = LocalHapticFeedback.current
    val background by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180),
        label = "quickChipBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(180),
        label = "quickChipBorder"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "quickChipContent"
    )
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .border(1.dp, borderColor, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun LogoThumb(
    url: String?,
    title: String,
    size: Dp,
    modifier: Modifier = Modifier,
    @DrawableRes localRes: Int? = null
) {
    val shape = RoundedCornerShape(size * 0.24f)
    val logoShape = RoundedCornerShape(size * 0.19f)
    val light = isLightTheme()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(size * 0.08f),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank() && localRes == null) {
            Monogram(title, size)
        } else {
            val request = ImageRequest.Builder(LocalContext.current)
                .data(localRes ?: url)
                .crossfade(180)
                .apply {
                    if (light) {
                        transformations(listOf(LightLogoTransformation))
                    }
                }
                .build()
            SubcomposeAsyncImage(
                model = request,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(logoShape),
                contentScale = ContentScale.Fit,
                loading = { Monogram(title, size) },
                error = { Monogram(title, size) }
            )
        }
    }
}

@Composable
private fun Monogram(title: String, size: Dp) {
    val basePalette = listOf(WEAOGreen, WEAOAmber, Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6))
    val palette = if (isLightTheme()) {
        basePalette.map { lerp(it, Color.Black, 0.28f) }
    } else {
        basePalette
    }
    val color = palette[title.hashCode().absoluteValue % palette.size]
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(size * 0.18f))
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.firstOrNull()?.uppercase() ?: "?",
            color = color,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val light = isLightTheme()
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (light) Color(0xFF171717) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.weao_logo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

fun Modifier.brandGlow(drift: Float, intensity: Float = 1f): Modifier = drawBehind {
    val greenCenter = Offset(size.width * (0.82f + drift * 0.06f), size.height * 0.10f)
    val greenRadius = size.width * 0.72f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(WEAOGreen.copy(alpha = 0.10f * intensity), Color.Transparent),
            center = greenCenter,
            radius = greenRadius
        ),
        radius = greenRadius,
        center = greenCenter
    )
    val blueCenter = Offset(size.width * (0.12f - drift * 0.05f), size.height * 0.92f)
    val blueRadius = size.width * 0.60f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(WEAOBlue.copy(alpha = 0.07f * intensity), Color.Transparent),
            center = blueCenter,
            radius = blueRadius
        ),
        radius = blueRadius,
        center = blueCenter
    )
}

@Composable
fun CompactExploitCard(
    exploit: Exploit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (exploit.updateStatus) WEAOGreen else WEAORed
    val shape = RoundedCornerShape(14.dp)
    val relative = WeaoDates.relativeLower(exploit.updatedAt)
    val light = isLightTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "compactCardScale"
    )
    Row(
        modifier = modifier
            .width(176.dp)
            .height(IntrinsicSize.Min)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (light) Color.Black.copy(alpha = 0.02f)
                        else Color.White.copy(alpha = 0.025f),
                        Color.Transparent
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accent)
        )
        Column(Modifier.padding(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoThumb(
                    url = exploit.logo,
                    title = exploit.title,
                    size = 27.dp,
                    localRes = localExploitLogo(exploit)
                )
                Spacer(Modifier.width(7.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = exploit.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = exploit.version,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = if (relative != null) {
                    stringResource(R.string.last_updated_short, relative)
                } else {
                    stringResource(R.string.version_unknown)
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun ExploitSection.titleRes(): Int = when (this) {
    ExploitSection.WINDOWS_SCRIPT -> R.string.section_windows_script
    ExploitSection.MAC_SCRIPT -> R.string.section_mac_script
    ExploitSection.ANDROID_SCRIPT -> R.string.section_android_script
    ExploitSection.IOS_SCRIPT -> R.string.section_ios_script
    ExploitSection.WINDOWS_EXTERNAL -> R.string.section_windows_external
}

fun ExploitSection.icon(): ImageVector = when (this) {
    ExploitSection.WINDOWS_SCRIPT -> Icons.Rounded.DesktopWindows
    ExploitSection.MAC_SCRIPT -> Icons.Rounded.LaptopMac
    ExploitSection.ANDROID_SCRIPT -> Icons.Rounded.PhoneAndroid
    ExploitSection.IOS_SCRIPT -> Icons.Rounded.PhoneIphone
    ExploitSection.WINDOWS_EXTERNAL -> Icons.Rounded.Extension
}

@Composable
fun SectionHeader(
    section: ExploitSection,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = section.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Text(
            text = stringResource(section.titleRes()),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .animateContentSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.8f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
                },
                label = "sectionCount"
            ) { value ->
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ExploitCard(
    exploit: Exploit,
    isFavorite: Boolean,
    bestScore: Int,
    modifier: Modifier = Modifier,
    simpleMode: Boolean = false,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val accent = if (exploit.updateStatus) WEAOGreen else WEAORed
    val rawScore = recommendationScore(exploit)
    val displayScore = categoryRecommendationScore(
        rawScore = rawScore,
        bestRawScore = bestScore
    )
    val isIdeal = isIdealRecommendation(exploit)
    val shape = MaterialTheme.shapes.medium
    val light = isLightTheme()
    val relativeUpdate = WeaoDates.relativeLower(exploit.updatedAt)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardScale"
    )
    val favoriteBorder by animateColorAsState(
        targetValue = if (isFavorite) WEAOAmber.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(220),
        label = "favoriteBorder"
    )
    val favoriteTint by animateColorAsState(
        targetValue = if (isFavorite) WEAOAmber.copy(alpha = 0.045f) else Color.Transparent,
        animationSpec = tween(220),
        label = "favoriteTint"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .background(favoriteTint)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (light) Color.Black.copy(alpha = 0.018f)
                        else Color.White.copy(alpha = 0.025f),
                        Color.Transparent
                    )
                )
            )
            .border(1.dp, favoriteBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accent)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            LogoThumb(
                url = exploit.logo,
                title = exploit.title,
                size = 42.dp,
                localRes = localExploitLogo(exploit)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exploit.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FavoriteButton(
                        isFavorite = isFavorite,
                        onToggle = onToggleFavorite,
                        modifier = Modifier.size(30.dp),
                        iconSize = 17.dp
                    )
                    Spacer(Modifier.width(3.dp))
                    StatusPill(exploit.updateStatus)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = exploit.version,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!simpleMode && exploit.uncStatus) {
                        BadgeTint(stringResource(R.string.badge_unc), MaterialTheme.colorScheme.primary)
                    }
                    if (!simpleMode) {
                        exploit.suncPercentage?.let { score ->
                            BadgeTint(stringResource(R.string.badge_sunc, score), scoreColor(score))
                        }
                    }
                    if (exploit.free) {
                        BadgeSolid(stringResource(R.string.badge_free), StatusGreen)
                    } else {
                        BadgeSolid(exploit.cost ?: stringResource(R.string.filter_paid), StatusBlue)
                    }
                    if (exploit.keysystem) {
                        BadgeTint(stringResource(R.string.badge_key), MaterialTheme.colorScheme.tertiary)
                    }
                }
                Spacer(Modifier.height(9.dp))
                RecommendationBar(
                    score = displayScore,
                    rawScore = rawScore,
                    isIdeal = isIdeal
                )
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (relativeUpdate != null) {
                            stringResource(R.string.last_updated_short, relativeUpdate)
                        } else {
                            stringResource(R.string.version_unknown)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (exploit.detected) WEAORed else WEAOGreen)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (exploit.detected) R.string.badge_detected else R.string.badge_undetected
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (exploit.detected) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun displayVersion(version: String): String {
    val trimmed = version.trim()
    return if (trimmed.startsWith("v", ignoreCase = true)) trimmed else "v$trimmed"
}

@Composable
fun recommendationColor(score: Int): Color {
    val light = isLightTheme()
    return when {
        score >= 85 -> if (light) StatusGreen else WEAOGreen
        score >= 70 -> if (light) StatusBlue else WEAOBlue
        score >= 55 -> if (light) Color(0xFFB45309) else WEAOAmber
        else -> if (light) StatusRed else WEAORed
    }
}

@Composable
fun recommendationLabel(rawScore: Int, isIdeal: Boolean): String = stringResource(
    when {
        isIdeal -> R.string.recommendation_ideal
        rawScore >= 85 -> R.string.recommendation_excellent
        rawScore >= 70 -> R.string.recommendation_good
        rawScore >= 55 -> R.string.recommendation_average
        else -> R.string.recommendation_poor
    }
)

@Composable
fun RecommendationBar(
    score: Int,
    modifier: Modifier = Modifier,
    rawScore: Int = score,
    isIdeal: Boolean = false,
) {
    val color = recommendationColor(rawScore)
    val target = score.coerceIn(0, 100)
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val progress by animateFloatAsState(
        targetValue = if (revealed) target / 100f else 0f,
        animationSpec = tween(720, easing = FastOutSlowInEasing),
        label = "recommendationProgress"
    )
    val shownScore by animateIntAsState(
        targetValue = if (revealed) target else 0,
        animationSpec = tween(720, easing = FastOutSlowInEasing),
        label = "recommendationValue"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(
                when {
                    isIdeal && target >= 100 -> R.string.recommendation_ideal_short
                    target >= 100 -> R.string.recommendation_best_short
                    else -> R.string.recommendation_short
                }
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.72f), color)
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        if (size.width > 0f) {
                            drawCircle(
                                color = color.copy(alpha = 0.30f),
                                radius = size.height * 1.9f,
                                center = Offset(size.width, size.height / 2f)
                            )
                        }
                    }
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$shownScore%",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
fun scoreColor(score: Int): Color {
    val light = isLightTheme()
    return when {
        score >= 90 -> if (light) StatusGreen else WEAOGreen
        score >= 60 -> if (light) Color(0xFFB45309) else WEAOAmber
        else -> if (light) StatusRed else WEAORed
    }
}

@Composable
fun ScoreBar(
    title: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    val color = scoreColor(score)
    val target = score.coerceIn(0, 100)
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val progress by animateFloatAsState(
        targetValue = if (revealed) target / 100f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "scoreProgress"
    )
    val animatedValue by animateIntAsState(
        targetValue = if (revealed) target else 0,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "scoreValue"
    )
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$animatedValue%",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier) {
        if (title != null) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
        }
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun FactTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    monospace: Boolean = false,
    icon: ImageVector? = null,
    hint: String? = null
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = if (monospace) FontFamily.Monospace else MontserratFamily,
            fontSize = if (monospace) 11.sp else 13.sp,
            color = valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (hint != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Text(stringResource(R.string.retry), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun CachedBanner(
    savedAt: Long?,
    modifier: Modifier = Modifier
) {
    if (savedAt == null) return
    val justNow = stringResource(R.string.just_now)
    val relative = if (System.currentTimeMillis() - savedAt < 60_000L) {
        justNow
    } else {
        WeaoDates.relative(savedAt) ?: return
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = WEAOAmber.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.saved_data, relative),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ClientModsNotice(
    onLearnMore: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = WEAOAmber
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.notice_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.notice_client_mods),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onLearnMore,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.notice_learn_more),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val floatTransition = rememberInfiniteTransition(label = "emptyFloat")
        val floatOffset by floatTransition.motionAwareFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "emptyFloatOffset"
        )
        Box(
            Modifier.graphicsLayer {
                translationY = floatOffset.dp.toPx()
            }
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                BrandMark(size = 52.dp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val shift by transition.motionAwareFloat(
        initialValue = -0.4f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeletonShift"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = lerp(base, MaterialTheme.colorScheme.onSurface, 0.10f)
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift * 900f - 450f, 0f),
        end = Offset(shift * 900f + 450f, 450f)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(brush)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(0.55f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth(0.3f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) {
                    Box(
                        Modifier
                            .width(54.dp)
                            .height(18.dp)
                            .clip(CircleShape)
                            .background(brush)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth(0.65f)
                    .height(9.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
        }
    }
}

@Composable
fun LinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "linkRowScale"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
fun CardDivider() {
    androidx.compose.material3.HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp
    )
}
