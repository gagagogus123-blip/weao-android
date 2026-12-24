package gg.weao.companion.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.data.Exploit
import gg.weao.companion.data.ExploitKind
import gg.weao.companion.data.bestRecommendationBySection
import gg.weao.companion.data.categoryRecommendationScore
import gg.weao.companion.data.isIdealRecommendation
import gg.weao.companion.data.recommendationScore
import gg.weao.companion.ui.components.BadgeSolid
import gg.weao.companion.ui.components.BadgeTint
import gg.weao.companion.ui.components.LogoThumb
import gg.weao.companion.ui.components.StatusPill
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.icon
import gg.weao.companion.ui.components.localExploitLogo
import gg.weao.companion.ui.components.recommendationColor
import gg.weao.companion.ui.components.scoreColor
import gg.weao.companion.ui.theme.StatusBlue
import gg.weao.companion.ui.theme.StatusGreen
import gg.weao.companion.ui.theme.WEAOAmber
import gg.weao.companion.ui.theme.WEAOGreen
import gg.weao.companion.ui.theme.WEAORed
import gg.weao.companion.ui.theme.motionAwareFloat
import gg.weao.companion.util.Haptics
import gg.weao.companion.util.WeaoDates
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class UndoEntry(
    val index: Int,
    val id: String,
    val favorited: Boolean,
    val wasFavorite: Boolean
)

private const val SWIPE_THRESHOLD = 320f

@Composable
fun SwipeDeckScreen(
    exploits: List<Exploit>,
    favorites: Set<String>,
    loading: Boolean,
    onToggleFavorite: (String) -> Unit,
    onOpenDetails: (Exploit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val initialDeck = remember(exploits) { exploits.filter { !it.hidden }.shuffled() }
    var deck by remember(initialDeck) { mutableStateOf(initialDeck) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var favoriteCount by rememberSaveable { mutableIntStateOf(0) }
    var skipCount by rememberSaveable { mutableIntStateOf(0) }
    var undoEntry by remember { mutableStateOf<UndoEntry?>(null) }
    var animating by remember { mutableStateOf(false) }
    var burstToken by remember { mutableIntStateOf(0) }
    var burstDirection by remember { mutableIntStateOf(1) }
    val offset = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val currentFavorites by rememberUpdatedState(favorites)
    val bestBySection = remember(exploits) { bestRecommendationBySection(exploits) }

    val spec = gg.weao.companion.ui.theme.LocalThemeSpec.current
    val statusGood = spec.statusUpdated
    val statusBad = spec.statusOutdated
    val statusFav = spec.statusKey
    val current = deck.getOrNull(index)
    val next = deck.getOrNull(index + 1)
    val third = deck.getOrNull(index + 2)
    val progress = (abs(offset.value) / SWIPE_THRESHOLD).coerceIn(0f, 1f)
    val swipingFavorite = offset.value >= 0f
    val deckProgress by animateFloatAsState(
        targetValue = index.toFloat() / deck.size.coerceAtLeast(1),
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "deckProgress"
    )
    val ambient = rememberInfiniteTransition(label = "deckAmbient")
    val ambientAlpha by ambient.motionAwareFloat(
        initialValue = 0.04f,
        targetValue = 0.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "deckAmbientAlpha"
    )

    fun finishSwipe(direction: Int) {
        if (animating) return
        val exploit = deck.getOrNull(index) ?: return
        animating = true
        if (direction > 0) Haptics.favorite(context) else Haptics.skip(context)
        burstDirection = direction
        burstToken++
        scope.launch {
            try {
                exitAlpha.snapTo(1f)
                // Keep the outgoing card opaque while it moves away, then fade
                // it out only when it is mostly off-screen. This avoids the
                // "double exposure" over the next card.
                launch { exitAlpha.animateTo(0f, tween(90, delayMillis = 120)) }
                offset.animateTo(direction * 1600f, tween(230))
                val wasFavorite = exploit.id in currentFavorites
                if (direction > 0) {
                    if (!wasFavorite) onToggleFavorite(exploit.id)
                    favoriteCount++
                } else {
                    skipCount++
                }
                undoEntry = UndoEntry(index, exploit.id, direction > 0, wasFavorite)
                index++
                offset.snapTo(0f)
            } finally {
                exitAlpha.snapTo(1f)
                animating = false
            }
        }
    }

    fun undo() {
        if (animating) return
        val entry = undoEntry ?: return
        if (entry.favorited && !entry.wasFavorite) {
            onToggleFavorite(entry.id)
        }
        if (entry.favorited) {
            favoriteCount = (favoriteCount - 1).coerceAtLeast(0)
        } else {
            skipCount = (skipCount - 1).coerceAtLeast(0)
        }
        index = entry.index
        undoEntry = null
        Haptics.undo(context)
        scope.launch {
            offset.snapTo(0f)
            exitAlpha.snapTo(1f)
        }
    }

    fun restart() {
        if (animating) return
        deck = deck.shuffled()
        index = 0
        favoriteCount = 0
        skipCount = 0
        undoEntry = null
        Haptics.threshold(context)
        scope.launch {
            offset.snapTo(0f)
            exitAlpha.snapTo(1f)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.swipe_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp).glass()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            when {
                deck.isEmpty() && loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                deck.isEmpty() -> {
                    DeckEmptyState(
                        title = stringResource(R.string.swipe_empty_title),
                        message = stringResource(R.string.swipe_no_data),
                        actionLabel = null,
                        onAction = null
                    )
                }

                current == null -> {
                    DeckEmptyState(
                        title = stringResource(R.string.swipe_empty_title),
                        message = stringResource(R.string.swipe_empty_message),
                        actionLabel = stringResource(R.string.swipe_restart),
                        onAction = { restart() }
                    )
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.swipe_remaining, deck.size - index),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(deckProgress.coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    statusFav
                                                )
                                            )
                                        )
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeckCounter(
                                icon = Icons.Rounded.Favorite,
                                value = favoriteCount,
                                tint = statusFav
                            )
                            DeckCounter(
                                icon = Icons.Rounded.Close,
                                value = skipCount,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .fillMaxSize(0.9f)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = ambientAlpha),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .fillMaxSize(0.8f)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            statusFav.copy(alpha = ambientAlpha * 0.7f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        if (progress > 0.01f) {
                            val glowColor = if (swipingFavorite) statusGood else statusBad
                            Box(
                                modifier = Modifier
                                    .align(
                                        if (swipingFavorite) Alignment.TopStart
                                        else Alignment.TopEnd
                                    )
                                    .fillMaxSize(0.95f)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                glowColor.copy(alpha = 0.24f * progress),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }

                        if (third != null) {
                            DeckCard(
                                exploit = third,
                                isFavorite = third.id in favorites,
                                bestScore = bestBySection[third.section] ?: 0,
                                swipeOffset = 0f,
                                onClick = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp, vertical = 22.dp)
                                    .graphicsLayer {
                                        val depth = 0.88f + 0.05f * progress
                                        scaleX = depth
                                        scaleY = depth
                                        translationY = 40.dp.toPx() * (1f - progress)
                                        alpha = 0.22f + 0.4f * progress
                                    }
                            )
                        }
                        if (next != null) {
                            DeckCard(
                                exploit = next,
                                isFavorite = next.id in favorites,
                                bestScore = bestBySection[next.section] ?: 0,
                                swipeOffset = 0f,
                                onClick = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .graphicsLayer {
                                        val depth = 0.94f + 0.06f * progress
                                        scaleX = depth
                                        scaleY = depth
                                        translationY = 20.dp.toPx() * (1f - progress)
                                        alpha = 0.55f + 0.45f * progress
                                    }
                            )
                        }
                        DeckCard(
                            exploit = current,
                            isFavorite = current.id in favorites,
                            bestScore = bestBySection[current.section] ?: 0,
                            swipeOffset = offset.value,
                            onClick = { onOpenDetails(current) },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = offset.value
                                    rotationZ = offset.value / 55f
                                    alpha = exitAlpha.value
                                }
                                .pointerInput(index) {
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            val previous = offset.value
                                            val updated = previous + dragAmount
                                            if (abs(previous) < SWIPE_THRESHOLD &&
                                                abs(updated) >= SWIPE_THRESHOLD
                                            ) {
                                                Haptics.threshold(context)
                                            }
                                            scope.launch {
                                                offset.snapTo(updated)
                                            }
                                        },
                                        onDragEnd = {
                                            when {
                                                offset.value > SWIPE_THRESHOLD -> finishSwipe(1)
                                                offset.value < -SWIPE_THRESHOLD -> finishSwipe(-1)
                                                else -> scope.launch {
                                                    offset.animateTo(
                                                        0f,
                                                        spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMediumLow
                                                        )
                                                    )
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            scope.launch {
                                                offset.animateTo(
                                                    0f,
                                                    spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                        )
                        SwipeBurst(
                            direction = burstDirection,
                            token = burstToken,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                CircleShape
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = statusBad,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = stringResource(R.string.swipe_skip),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusBad
                        )
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = statusFav,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = stringResource(R.string.swipe_favorite),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusFav
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DeckActionButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.swipe_skip),
                            tint = statusBad,
                            size = 56.dp,
                            onClick = { finishSwipe(-1) }
                        )
                        Spacer(Modifier.width(20.dp))
                        DeckActionButton(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = stringResource(R.string.swipe_undo),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 42.dp,
                            enabled = undoEntry != null,
                            onClick = { undo() }
                        )
                        Spacer(Modifier.width(20.dp))
                        DeckActionButton(
                            icon = Icons.Rounded.Favorite,
                            contentDescription = stringResource(R.string.swipe_favorite),
                            tint = statusFav,
                            size = 62.dp,
                            emphasized = true,
                            onClick = { finishSwipe(1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
    enabled: Boolean = true,
    emphasized: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "actionScale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (emphasized) 0.2f else 0.1f,
        animationSpec = tween(300),
        label = "actionGlow"
    )
    val contentAlpha = if (enabled) 1f else 0.32f
    val shape = CircleShape

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) {
                    if (emphasized) 16.dp else 10.dp
                } else {
                    0.dp
                },
                shape = shape,
                ambientColor = tint.copy(alpha = 0.22f),
                spotColor = tint.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                    )
                )
            )
            .border(
                width = if (emphasized) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        tint.copy(alpha = 0.7f * contentAlpha),
                        tint.copy(alpha = 0.18f * contentAlpha),
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.74f)
                .background(
                    Brush.radialGradient(
                        listOf(
                            tint.copy(alpha = glowAlpha * contentAlpha),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .fillMaxWidth(0.55f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint.copy(alpha = contentAlpha),
            modifier = Modifier.size(size * 0.38f)
        )
    }
}

@Composable
private fun DeckCounter(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: Int,
    tint: Color
) {
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "deckCounter"
    )
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        tint.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .border(1.dp, tint.copy(alpha = 0.18f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = animated.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DeckCard(
    exploit: Exploit,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    bestScore: Int = 0,
    swipeOffset: Float,
    onClick: (() -> Unit)?,
) {
    val spec = gg.weao.companion.ui.theme.LocalThemeSpec.current
    val shape = RoundedCornerShape(26.dp)
    val accent = if (exploit.updateStatus) spec.statusUpdated else spec.statusOutdated
    val progress = (abs(swipeOffset) / SWIPE_THRESHOLD).coerceIn(0f, 1f)
    val swipingFavorite = swipeOffset >= 0f
    val rawScore = recommendationScore(exploit)
    val displayScore = if (bestScore > 0) {
        categoryRecommendationScore(rawScore, bestScore)
    } else {
        rawScore
    }
    val scoreTint = recommendationColor(rawScore)
    val ideal = isIdealRecommendation(exploit)
    val platformLabel = stringResource(
        when (exploit.platform.lowercase()) {
            "windows" -> R.string.platform_windows
            "mac" -> R.string.platform_mac
            "android" -> R.string.platform_android
            "ios" -> R.string.platform_ios
            else -> R.string.platform_windows
        }
    )
    val typeLabel = stringResource(
        if (exploit.kind == ExploitKind.EXTERNAL) R.string.type_external else R.string.type_script
    )
    val base = modifier
        .shadow(8.dp, shape)
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface)
        .background(
            Brush.verticalGradient(
                listOf(
                    accent.copy(alpha = 0.18f),
                    Color.Transparent,
                    accent.copy(alpha = 0.05f)
                )
            )
        )
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    val clickable = if (onClick != null) {
        base.clickable(onClick = onClick)
    } else {
        base
    }

    Box(modifier = clickable) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent,
                            accent.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = exploit.section.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = platformLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) spec.statusKey
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(Modifier.weight(0.45f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        scoreTint.copy(alpha = 0.2f),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                    )
                    LogoThumb(
                        url = exploit.logo,
                        title = exploit.title,
                        size = 104.dp,
                        localRes = localExploitLogo(exploit)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = exploit.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = exploit.version,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(exploit.updateStatus)
                    if (exploit.free) {
                        BadgeSolid(stringResource(R.string.badge_free), StatusGreen)
                    } else {
                        BadgeSolid(
                            exploit.cost ?: stringResource(R.string.filter_paid),
                            StatusBlue
                        )
                    }
                    if (exploit.uncStatus) {
                        BadgeTint(stringResource(R.string.badge_unc), MaterialTheme.colorScheme.primary)
                    }
                    exploit.suncPercentage?.let { score ->
                        BadgeTint(stringResource(R.string.badge_sunc, score), scoreColor(score))
                    }
                    if (exploit.keysystem) {
                        BadgeTint(stringResource(R.string.badge_key), MaterialTheme.colorScheme.tertiary)
                    }
                    BadgeTint(
                        text = stringResource(
                            if (ideal) R.string.recommendation_ideal_short
                            else R.string.recommendation_short
                        ) + " $displayScore%",
                        color = scoreTint
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            val description = exploit.description
                ?.replace("**", "")
                ?.replace(Regex("#+\\s*"), "")
                ?.replace("*", "•")
                ?.replace(Regex("\\s+"), " ")
                ?.trim()
                ?.takeIf { it.isNotBlank() }

            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val relativeUpdate = WeaoDates.relativeLower(exploit.updatedAt)
            val owner = exploit.owner?.takeIf { it.isNotBlank() }
            if (relativeUpdate != null || owner != null) {
                Spacer(Modifier.weight(0.4f))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (relativeUpdate != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.last_updated_short, relativeUpdate),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (owner != null) {
                        Text(
                            text = stringResource(R.string.owner_by, owner),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.weight(0.6f))
            } else {
                Spacer(Modifier.weight(1f))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = exploit.section.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.swipe_details),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        if (progress > 0.02f) {
            val overlayColor = if (swipingFavorite) spec.statusUpdated else spec.statusOutdated
            Box(
                modifier = Modifier
                    .align(if (swipingFavorite) Alignment.TopStart else Alignment.TopEnd)
                    .padding(22.dp)
                    .graphicsLayer {
                        alpha = progress
                        rotationZ = if (swipingFavorite) -10f else 10f
                        val stampScale = 0.82f + 0.18f * progress
                        scaleX = stampScale
                        scaleY = stampScale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(overlayColor.copy(alpha = 0.09f))
                    .border(3.dp, overlayColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(
                        if (swipingFavorite) R.string.swipe_badge_favorite else R.string.swipe_badge_skip
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = overlayColor,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
private fun SwipeBurst(
    direction: Int,
    token: Int,
    modifier: Modifier = Modifier
) {
    if (token <= 0) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(token) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(640, easing = FastOutSlowInEasing))
    }
    val color = if (direction > 0) WEAOAmber else WEAORed
    Canvas(modifier) {
        val p = progress.value
        val alpha = (1f - p).coerceIn(0f, 1f)
        val center = Offset(size.width / 2f, size.height * 0.45f)
        val count = 18
        val sweep = PI.toFloat() * 0.8f
        val start = if (direction > 0) -sweep / 2f else PI.toFloat() - sweep / 2f
        for (i in 0 until count) {
            val angle = start + (i.toFloat() / count) * sweep
            val distance = size.minDimension *
                (0.1f + 0.42f * p) *
                (0.65f + 0.55f * ((i % 4) / 3f))
            val position = center + Offset(cos(angle) * distance, sin(angle) * distance)
            val radius = (2.5f + 5f * (1f - p)) * (0.7f + 0.5f * ((i % 3) / 2f))
            drawCircle(
                color = color.copy(alpha = alpha * 0.85f),
                radius = radius,
                center = position
            )
        }
        drawCircle(
            color = color.copy(alpha = alpha * 0.3f),
            radius = size.minDimension * (0.08f + 0.38f * p),
            center = center,
            style = Stroke(width = 3f)
        )
    }
}

@Composable
private fun DeckEmptyState(
    title: String,
    message: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(actionLabel)
            }
        }
    }
}
