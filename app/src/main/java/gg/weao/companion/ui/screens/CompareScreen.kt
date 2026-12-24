package gg.weao.companion.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import gg.weao.companion.R
import gg.weao.companion.ui.components.WeaoSheetShape
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.weaoSheetContainerColor
import gg.weao.companion.ui.components.weaoSheetScrimColor
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.iosPressScale
import gg.weao.companion.ui.theme.motionAwareFloat
import gg.weao.companion.data.Exploit
import gg.weao.companion.data.ExploitKind
import gg.weao.companion.data.ExploitSection
import gg.weao.companion.data.bestRecommendationBySection
import gg.weao.companion.data.categoryRecommendationScore
import gg.weao.companion.data.parsePriceInfo
import gg.weao.companion.data.recommendationScore
import gg.weao.companion.ui.components.CardDivider
import gg.weao.companion.ui.components.InfoCard
import gg.weao.companion.ui.components.LogoThumb
import gg.weao.companion.ui.components.localExploitLogo
import gg.weao.companion.ui.components.titleRes
import gg.weao.companion.util.WeaoDates
import kotlin.math.max

private enum class CompareSide { LEFT, RIGHT }

@Composable
fun CompareScreen(
    exploits: List<Exploit>,
    initialLeftId: String?,
    initialRightId: String?,
    onBack: () -> Unit,
    onOpenExploit: (Exploit) -> Unit
) {
    var leftId by rememberSaveable(initialLeftId) {
        mutableStateOf(initialLeftId?.takeIf { id -> exploits.any { it.id == id } })
    }
    var rightId by rememberSaveable(initialRightId) {
        mutableStateOf(
            initialRightId
                ?.takeIf { id -> exploits.any { it.id == id } }
                ?.takeIf { it != initialLeftId }
        )
    }
    var selectingSide by remember { mutableStateOf<CompareSide?>(null) }
    var selectorQuery by remember { mutableStateOf("") }

    val left = exploits.firstOrNull { it.id == leftId }
    val right = exploits.firstOrNull { it.id == rightId }
    val bestBySection = remember(exploits) {
        bestRecommendationBySection(exploits)
    }
    val leftScore = left?.let {
        categoryRecommendationScore(
            rawScore = recommendationScore(it),
            bestRawScore = bestBySection[it.section] ?: 0
        )
    }
    val rightScore = right?.let {
        categoryRecommendationScore(
            rawScore = recommendationScore(it),
            bestRawScore = bestBySection[it.section] ?: 0
        )
    }
    val vsTransition = rememberInfiniteTransition(label = "compareVs")
    val vsPulse by vsTransition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "compareVsPulse"
    )
    val reduceMotion = LocalReduceMotion.current
    val vsScale by animateFloatAsState(
        targetValue = if (left != null && right != null && !reduceMotion) 1.12f else 1f,
        animationSpec = if (reduceMotion) snap() else IosMotion.bouncySpring(),
        label = "compareVsScale"
    )

    fun pick(side: CompareSide, exploit: Exploit) {
        if (side == CompareSide.LEFT) {
            if (rightId == exploit.id) rightId = null
            leftId = exploit.id
        } else {
            if (leftId == exploit.id) leftId = null
            rightId = exploit.id
        }
        selectingSide = null
        selectorQuery = ""
    }

    fun randomPair() {
        if (exploits.size < 2) return
        val shuffled = exploits.shuffled()
        leftId = shuffled[0].id
        rightId = shuffled[1].id
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.compare_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp).glass()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    if (exploits.size >= 2) {
                        IconButton(onClick = { randomPair() }, modifier = Modifier.padding(end = 8.dp).glass()) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = stringResource(R.string.compare_random)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "selectors") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        CompareSelector(
                            exploit = left,
                            sideLabel = stringResource(R.string.compare_left),
                            score = leftScore,
                            isLeader = leftScore != null && rightScore != null && leftScore > rightScore,
                            onSelect = {
                                selectorQuery = ""
                                selectingSide = CompareSide.LEFT
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CompareSelector(
                            exploit = right,
                            sideLabel = stringResource(R.string.compare_right),
                            score = rightScore,
                            isLeader = leftScore != null && rightScore != null && rightScore > leftScore,
                            onSelect = {
                                selectorQuery = ""
                                selectingSide = CompareSide.RIGHT
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    val bothSelected = left != null && right != null
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(42.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(
                                            alpha = 0.08f + vsPulse * 0.07f
                                        ),
                                        Color.Transparent
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    scaleX = vsScale
                                    scaleY = vsScale
                                },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (bothSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                }
                            ),
                            shadowElevation = if (bothSelected) 5.dp else 2.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "VS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (bothSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (left != null && right != null) {
                item(key = "swap") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val swapInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .iosPressScale(swapInteraction, pressedScale = 0.94f, label = "compareSwapPress")
                                .glass(elevation = 4.dp)
                                .clickable(
                                    interactionSource = swapInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    val oldLeft = leftId
                                    leftId = rightId
                                    rightId = oldLeft
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.compare_swap),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                item(key = "comparison") {
                    ComparisonTable(
                        left = left,
                        right = right,
                        bestBySection = bestBySection
                    )
                }
                item(key = "open") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExploit(left) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.compare_open_named, left.title),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenExploit(right) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.compare_open_named, right.title),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (exploits.isEmpty()) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                item(key = "hint") {
                    InfoCard(title = stringResource(R.string.compare_hint_title)) {
                        Text(
                            text = stringResource(R.string.compare_hint_text),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (exploits.size >= 2) {
                    item(key = "random_pair") {
                        OutlinedButton(
                            onClick = { randomPair() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(stringResource(R.string.compare_random))
                        }
                    }
                }
            }
        }
    }

    selectingSide?.let { side ->
        val excludedId = if (side == CompareSide.LEFT) rightId else leftId
        val candidates = remember(exploits, selectorQuery, excludedId, side) {
            val query = selectorQuery.trim()
            exploits
                .filter { it.id != excludedId }
                .filter { exploit ->
                    query.isBlank() ||
                        exploit.title.contains(query, ignoreCase = true) ||
                        exploit.owner?.contains(query, ignoreCase = true) == true
                }
        }
        val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
        ModalBottomSheet(
            onDismissRequest = {
                selectingSide = null
                selectorQuery = ""
            },
            sheetState = sheetState,
            shape = WeaoSheetShape,
            containerColor = weaoSheetContainerColor(),
            contentColor = MaterialTheme.colorScheme.onSurface,
            scrimColor = weaoSheetScrimColor()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = stringResource(
                        if (side == CompareSide.LEFT) R.string.compare_choose_left
                        else R.string.compare_choose_right
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = selectorQuery,
                    onValueChange = { selectorQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text(stringResource(R.string.compare_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    items(candidates, key = { it.id }) { exploit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { pick(side, exploit) }
                                .padding(vertical = 9.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LogoThumb(
                                url = exploit.logo,
                                title = exploit.title,
                                size = 34.dp,
                                localRes = localExploitLogo(exploit)
                            )
                            Spacer(Modifier.width(10.dp))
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = stringResource(exploit.section.titleRes()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareSelector(
    exploit: Exploit?,
    sideLabel: String,
    score: Int?,
    isLeader: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.large
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .iosPressScale(interaction, pressedScale = 0.962f, label = "compareSelectorPress")
            .glass(
                shape = shape,
                tint = if (isLeader) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent,
                elevation = if (isLeader) 5.dp else 3.dp
            )
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onSelect
            ),
        shape = shape,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLeader) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = sideLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLeader) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            if (exploit == null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.height(9.dp))
                Text(
                    text = stringResource(R.string.compare_choose),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            } else {
                LogoThumb(
                    url = exploit.logo,
                    title = exploit.title,
                    size = 50.dp,
                    localRes = localExploitLogo(exploit)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = exploit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = exploit.version,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        4.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    score?.let {
                        CompareBadge(
                            text = "$it%",
                            color = if (isLeader) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CompareBadge(
                        text = if (exploit.free) {
                            stringResource(R.string.badge_free)
                        } else {
                            exploit.cost ?: stringResource(R.string.filter_paid)
                        },
                        color = if (exploit.free) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                    if (exploit.keysystem) {
                        CompareBadge(
                            text = stringResource(R.string.badge_key),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun ComparisonTable(
    left: Exploit,
    right: Exploit,
    bestBySection: Map<ExploitSection, Int>
) {
    val leftPlatform = exploitPlatform(left)
    val rightPlatform = exploitPlatform(right)
    val leftUpdated = WeaoDates.relative(left.updatedAt)
        ?: stringResource(R.string.version_unknown)
    val rightUpdated = WeaoDates.relative(right.updatedAt)
        ?: stringResource(R.string.version_unknown)
    val leftType = stringResource(
        if (left.kind == ExploitKind.EXTERNAL) R.string.type_external else R.string.type_script
    )
    val rightType = stringResource(
        if (right.kind == ExploitKind.EXTERNAL) R.string.type_external else R.string.type_script
    )
    val leftPrice = if (left.free) {
        stringResource(R.string.badge_free)
    } else {
        left.cost ?: stringResource(R.string.filter_paid)
    }
    val rightPrice = if (right.free) {
        stringResource(R.string.badge_free)
    } else {
        right.cost ?: stringResource(R.string.filter_paid)
    }
    val leftScore = categoryRecommendationScore(
        rawScore = recommendationScore(left),
        bestRawScore = bestBySection[left.section] ?: 0
    )
    val rightScore = categoryRecommendationScore(
        rawScore = recommendationScore(right),
        bestRawScore = bestBySection[right.section] ?: 0
    )
    val leftPricePerDay = pricePerDayLabel(left)
    val rightPricePerDay = pricePerDayLabel(right)

    InfoCard(title = stringResource(R.string.compare_table_title)) {
        ComparisonRow(
            label = stringResource(R.string.recommendation_title),
            icon = Icons.Rounded.AutoAwesome,
            left = "$leftScore%",
            right = "$rightScore%",
            leftBetter = leftScore > rightScore,
            rightBetter = rightScore > leftScore
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_platform),
            icon = Icons.Rounded.Devices,
            left = leftPlatform,
            right = rightPlatform
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_type),
            icon = Icons.Rounded.Category,
            left = leftType,
            right = rightType
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_price),
            icon = Icons.Rounded.LocalOffer,
            left = leftPrice,
            right = rightPrice,
            leftBetter = left.free && !right.free,
            rightBetter = right.free && !left.free
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_price_per_day),
            icon = Icons.Rounded.Today,
            left = leftPricePerDay,
            right = rightPricePerDay
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_updated),
            icon = Icons.Rounded.Update,
            left = leftUpdated,
            right = rightUpdated,
            leftBetter = left.updateStatus && !right.updateStatus,
            rightBetter = right.updateStatus && !left.updateStatus
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_detected),
            icon = Icons.Rounded.Shield,
            left = stringResource(if (left.detected) R.string.detected else R.string.undetected),
            right = stringResource(if (right.detected) R.string.detected else R.string.undetected),
            leftBetter = !left.detected && right.detected,
            rightBetter = !right.detected && left.detected
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.compare_key),
            icon = Icons.Rounded.Key,
            left = stringResource(if (left.keysystem) R.string.compare_yes else R.string.compare_no),
            right = stringResource(if (right.keysystem) R.string.compare_yes else R.string.compare_no),
            leftBetter = !left.keysystem && right.keysystem,
            rightBetter = !right.keysystem && left.keysystem
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.unc_title),
            icon = Icons.Rounded.VerifiedUser,
            left = left.uncPercentage?.let { "$it%" } ?: stringResource(R.string.score_unavailable),
            right = right.uncPercentage?.let { "$it%" } ?: stringResource(R.string.score_unavailable),
            leftBetter = (left.uncPercentage ?: -1) > (right.uncPercentage ?: -1),
            rightBetter = (right.uncPercentage ?: -1) > (left.uncPercentage ?: -1)
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.sunc_title),
            icon = Icons.Rounded.Speed,
            left = left.suncPercentage?.let { "$it%" } ?: stringResource(R.string.score_unavailable),
            right = right.suncPercentage?.let { "$it%" } ?: stringResource(R.string.score_unavailable),
            leftBetter = (left.suncPercentage ?: -1) > (right.suncPercentage ?: -1),
            rightBetter = (right.suncPercentage ?: -1) > (left.suncPercentage ?: -1)
        )
        CardDivider()
        ComparisonRow(
            label = stringResource(R.string.features),
            icon = Icons.Rounded.Tune,
            left = featureSummary(left),
            right = featureSummary(right)
        )
        CardDivider()
        Text(
            text = stringResource(R.string.compare_recommendation_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun pricePerDayLabel(exploit: Exploit): String {
    if (exploit.free) return stringResource(R.string.badge_free)
    val info = parsePriceInfo(exploit.cost)
    val perDay = info?.formattedPerDay()
    return when {
        info?.lifetime == true -> stringResource(R.string.price_lifetime_hint)
        perDay != null -> stringResource(R.string.price_per_day_hint, perDay)
        else -> stringResource(R.string.compare_none)
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    icon: ImageVector,
    left: String,
    right: String,
    leftBetter: Boolean = false,
    rightBetter: Boolean = false
) {
    Column(Modifier.padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompareValue(
                text = left,
                better = leftBetter,
                alignEnd = false,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            CompareValue(
                text = right,
                better = rightBetter,
                alignEnd = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CompareValue(
    text: String,
    better: Boolean,
    alignEnd: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!alignEnd && better) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(3.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (better) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (better) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
        )
        if (alignEnd && better) {
            Spacer(Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun exploitPlatform(exploit: Exploit): String = stringResource(
    when (exploit.platform.lowercase()) {
        "windows" -> R.string.platform_windows
        "mac" -> R.string.platform_mac
        "android" -> R.string.platform_android
        "ios" -> R.string.platform_ios
        else -> R.string.platform_windows
    }
)

@Composable
private fun featureSummary(exploit: Exploit): String {
    val labels = listOfNotNull(
        stringResource(R.string.feature_unc).takeIf { exploit.uncStatus },
        stringResource(R.string.feature_decompiler).takeIf { exploit.decompiler },
        stringResource(R.string.feature_multi_instance).takeIf { exploit.multiInject },
        stringResource(R.string.feature_raknet).takeIf { exploit.raknet },
        stringResource(R.string.feature_client_mods).takeIf { exploit.clientMods },
        stringResource(R.string.feature_beta).takeIf { exploit.beta },
        stringResource(R.string.feature_certified).takeIf { exploit.certified }
    )
    return if (labels.isEmpty()) {
        stringResource(R.string.compare_none)
    } else {
        labels.joinToString(" · ")
    }
}
