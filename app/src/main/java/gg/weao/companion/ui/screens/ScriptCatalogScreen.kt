package gg.weao.companion.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import gg.weao.companion.R
import gg.weao.companion.ScriptCatalogUiState
import gg.weao.companion.data.CatalogFilters
import gg.weao.companion.data.CatalogKeyFilter
import gg.weao.companion.data.CatalogModeFilter
import gg.weao.companion.data.CatalogOrder
import gg.weao.companion.data.CatalogPatchFilter
import gg.weao.companion.data.CatalogScopeFilter
import gg.weao.companion.data.CatalogScript
import gg.weao.companion.data.CatalogSort
import gg.weao.companion.data.PopularGameSuggestions
import gg.weao.companion.ui.components.BadgeTint
import gg.weao.companion.ui.components.EmptyState
import gg.weao.companion.ui.components.ErrorBanner
import gg.weao.companion.ui.components.QuickChip
import gg.weao.companion.ui.components.SkeletonCard
import gg.weao.companion.ui.components.WeaoSheetShape
import gg.weao.companion.ui.components.WeaoSwitch
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.weaoSheetContainerColor
import gg.weao.companion.ui.components.weaoSheetScrimColor
import gg.weao.companion.ui.theme.LocalThemeSpec
import gg.weao.companion.ui.theme.iosPressScale
import gg.weao.companion.util.copyToClipboard
import gg.weao.companion.util.openUrl
import gg.weao.companion.util.shareText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.absoluteValue

@Composable
fun ScriptCatalogScreen(
    state: ScriptCatalogUiState,
    savedIds: Set<String>,
    onSearch: (String) -> Unit,
    onFiltersChange: (CatalogFilters) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSaveScript: (CatalogScript) -> Boolean,
    onFetchCode: suspend (String) -> String?,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val spec = LocalThemeSpec.current
    val listState = rememberLazyListState()

    var filterSheetOpen by remember { mutableStateOf(false) }
    var previewScript by remember { mutableStateOf<CatalogScript?>(null) }

    val searchState = rememberTextFieldState(state.query)
    LaunchedEffect(state.query) {
        if (searchState.text.toString() != state.query) {
            searchState.setTextAndPlaceCursorAtEnd(state.query)
        }
    }

    LaunchedEffect(Unit) {
        if (state.items.isEmpty() && !state.isLoading && state.error == null) {
            onRefresh()
        }
    }

    // Trigger pagination when approaching bottom
    val shouldLoadMore by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 4
        }
    }
    LaunchedEffect(shouldLoadMore, state.hasMore, state.isLoading, state.isLoadingMore) {
        if (shouldLoadMore && state.hasMore && !state.isLoading && !state.isLoadingMore && state.error == null) {
            onLoadMore()
        }
    }

    fun notify(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun submitQuery(raw: String) {
        focusManager.clearFocus()
        onSearch(raw.trim())
    }

    val filters = state.filters
    val activeCount = filters.activeFilterCount

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val backInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .iosPressScale(backInteraction, pressedScale = 0.90f, label = "catBack")
                            .glass(CircleShape, elevation = 3.dp)
                            .clickable(
                                interactionSource = backInteraction,
                                indication = LocalIndication.current,
                                onClick = onBack
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.catalog_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.catalog_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.catalog_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    val filterInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .iosPressScale(filterInteraction, pressedScale = 0.90f, label = "catFilterBtn")
                            .glass(
                                CircleShape,
                                tint = if (activeCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                else Color.Transparent,
                                elevation = 3.dp
                            )
                            .clickable(
                                interactionSource = filterInteraction,
                                indication = LocalIndication.current,
                                onClick = { filterSheetOpen = true }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.catalog_filters_title),
                            tint = if (activeCount > 0) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        if (activeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(2.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = activeCount.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            item(key = "search_bar") {
                val barShape = CircleShape
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(barShape, elevation = 4.dp)
                        .padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchState.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.catalog_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            state = searchState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            onKeyboardAction = { submitQuery(searchState.text.toString()) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchState.text.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchState.setTextAndPlaceCursorAtEnd("")
                                onSearch("")
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.clear_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { submitQuery(searchState.text.toString()) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.catalog_search_btn),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            item(key = "game_suggestions") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.catalog_popular_games).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        PopularGameSuggestions.forEach { game ->
                            val selected = state.query.equals(game, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        else spec.glassBase.copy(alpha = if (spec.isDark) 0.42f else 0.72f)
                                    )
                                    .border(
                                        width = if (spec.isDark) 0.7.dp else 0.9.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (selected) {
                                            searchState.setTextAndPlaceCursorAtEnd("")
                                            onSearch("")
                                        } else {
                                            searchState.setTextAndPlaceCursorAtEnd(game)
                                            submitQuery(game)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = game,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item(key = "quick_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.query.isBlank()) {
                            QuickChip(
                                label = stringResource(R.string.catalog_trending),
                                selected = filters.trendingOnly,
                                onClick = {
                                    onFiltersChange(filters.copy(trendingOnly = !filters.trendingOnly))
                                },
                                icon = Icons.Rounded.LocalFireDepartment
                            )
                        }
                        QuickChip(
                            label = stringResource(R.string.catalog_filter_working),
                            selected = filters.patchFilter == CatalogPatchFilter.WORKING,
                            onClick = {
                                val next = if (filters.patchFilter == CatalogPatchFilter.WORKING) {
                                    CatalogPatchFilter.ALL
                                } else CatalogPatchFilter.WORKING
                                onFiltersChange(filters.copy(trendingOnly = false, patchFilter = next))
                            },
                            icon = Icons.Rounded.Check
                        )
                        QuickChip(
                            label = stringResource(R.string.catalog_filter_keyless),
                            selected = filters.keyFilter == CatalogKeyFilter.KEYLESS,
                            onClick = {
                                val next = if (filters.keyFilter == CatalogKeyFilter.KEYLESS) {
                                    CatalogKeyFilter.ALL
                                } else CatalogKeyFilter.KEYLESS
                                onFiltersChange(filters.copy(trendingOnly = false, keyFilter = next))
                            },
                            icon = Icons.Rounded.Key
                        )
                        QuickChip(
                            label = stringResource(R.string.catalog_filter_verified),
                            selected = filters.verifiedOnly,
                            onClick = {
                                onFiltersChange(filters.copy(trendingOnly = false, verifiedOnly = !filters.verifiedOnly))
                            },
                            icon = Icons.Rounded.Verified
                        )
                        QuickChip(
                            label = stringResource(R.string.badge_free),
                            selected = filters.mode == CatalogModeFilter.FREE,
                            onClick = {
                                val next = if (filters.mode == CatalogModeFilter.FREE) {
                                    CatalogModeFilter.ALL
                                } else CatalogModeFilter.FREE
                                onFiltersChange(filters.copy(trendingOnly = false, mode = next))
                            }
                        )
                        QuickChip(
                            label = stringResource(R.string.catalog_filter_universal),
                            selected = filters.scopeFilter == CatalogScopeFilter.UNIVERSAL,
                            onClick = {
                                val next = if (filters.scopeFilter == CatalogScopeFilter.UNIVERSAL) {
                                    CatalogScopeFilter.ALL
                                } else CatalogScopeFilter.UNIVERSAL
                                onFiltersChange(filters.copy(trendingOnly = false, scopeFilter = next))
                            },
                            icon = Icons.Rounded.Public
                        )
                        QuickChip(
                            label = stringResource(R.string.catalog_filter_hubs),
                            selected = filters.hubOnly,
                            onClick = {
                                onFiltersChange(filters.copy(hubOnly = !filters.hubOnly))
                            },
                            icon = Icons.Rounded.Hub
                        )
                    }

                    // Sort + order bar
                    if (!filters.trendingOnly || state.query.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CatalogSort.entries.forEach { option ->
                                val active = filters.sortBy == option
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onFiltersChange(filters.copy(trendingOnly = false, sortBy = option))
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = stringResource(option.labelRes()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            }
                            val asc = filters.order == CatalogOrder.ASC
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (spec.isDark) 0.45f else 0.78f))
                                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onFiltersChange(
                                            filters.copy(
                                                order = if (asc) CatalogOrder.DESC else CatalogOrder.ASC
                                            )
                                        )
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (asc) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            if (activeCount > 0) {
                                TextButton(
                                    onClick = onResetFilters,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.clear_filters),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.items.isNotEmpty() && !state.isLoading) {
                item(key = "count") {
                    Text(
                        text = if (filters.trendingOnly && state.query.isBlank()) {
                            stringResource(R.string.catalog_showing_trending, state.items.size)
                        } else {
                            stringResource(R.string.catalog_showing_page, state.items.size, state.page, state.totalPages)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            state.error?.let { err ->
                item(key = "error") {
                    ErrorBanner(message = err, onRetry = onRefresh)
                }
            }

            if (state.isLoading && state.items.isEmpty()) {
                items(5, key = { "skeleton_$it" }) {
                    SkeletonCard()
                }
            } else if (state.items.isEmpty() && state.error == null) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.catalog_empty_title),
                        message = stringResource(R.string.catalog_empty_message),
                        actionLabel = if (activeCount > 0 || state.query.isNotBlank()) {
                            stringResource(R.string.clear_filters)
                        } else null,
                        onAction = {
                            searchState.setTextAndPlaceCursorAtEnd("")
                            onResetFilters()
                        },
                        icon = Icons.Rounded.Search
                    )
                }
            } else {
                items(state.items, key = { "${it.id}_${it.slug}" }) { item ->
                    val saved = "sb_${item.id}" in savedIds
                    CatalogScriptCard(
                        script = item,
                        saved = saved,
                        onOpen = { previewScript = item },
                        onSave = {
                            val added = onSaveScript(item)
                            notify(
                                resources.getString(
                                    if (added) R.string.catalog_saved_msg
                                    else R.string.catalog_already_saved_msg
                                )
                            )
                        },
                        onCopy = {
                            if (item.code.isNotBlank()) {
                                copyToClipboard(context, item.title, item.code)
                                notify(resources.getString(R.string.copied))
                            } else {
                                previewScript = item
                            }
                        }
                    )
                }

                if (state.isLoadingMore) {
                    item(key = "loading_more") {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.4.dp
                            )
                        }
                    }
                } else if (state.hasMore) {
                    item(key = "load_more") {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = onLoadMore,
                                shape = CircleShape
                            ) {
                                Text(stringResource(R.string.catalog_load_more))
                            }
                        }
                    }
                }
            }
        }
    }

    if (filterSheetOpen) {
        CatalogFilterSheet(
            initial = filters,
            hasQuery = state.query.isNotBlank(),
            onDismiss = { filterSheetOpen = false },
            onApply = { next ->
                filterSheetOpen = false
                onFiltersChange(next)
            },
            onReset = {
                filterSheetOpen = false
                onResetFilters()
            }
        )
    }

    previewScript?.let { item ->
        CatalogPreviewSheet(
            script = item,
            saved = "sb_${item.id}" in savedIds,
            onFetchCode = onFetchCode,
            onSave = { codeOverride ->
                val resolved = if (codeOverride.isNotBlank()) item.copy(code = codeOverride) else item
                val added = onSaveScript(resolved)
                notify(
                    resources.getString(
                        if (added) R.string.catalog_saved_msg
                        else R.string.catalog_already_saved_msg
                    )
                )
            },
            onCopy = { codeText ->
                copyToClipboard(context, item.title, codeText)
                notify(resources.getString(R.string.copied))
            },
            onShare = { codeText ->
                shareText(context, item.title, "${item.title} (${item.gameName})\n${item.webUrl}\n\n$codeText")
            },
            onOpenWeb = {
                openUrl(context, item.webUrl) {
                    notify(resources.getString(R.string.open_link_error))
                }
            },
            onDismiss = { previewScript = null }
        )
    }
}

@Composable
private fun CatalogScriptCard(
    script: CatalogScript,
    saved: Boolean,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit
) {
    val spec = LocalThemeSpec.current
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    var justCopied by remember { mutableStateOf(false) }
    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1400)
            justCopied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressScale(interaction, pressedScale = 0.975f, label = "catalogCardPress")
            .glass(MaterialTheme.shapes.large, elevation = 4.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onOpen
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            CatalogThumb(url = script.imageUrl, title = script.gameName, size = 56.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = script.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(script.gameName)
                        if (script.credits.isNotEmpty()) {
                            append(" · ")
                            append(script.credits.first())
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            BadgeTint(
                text = stringResource(
                    if (script.isPatched) R.string.catalog_badge_patched
                    else R.string.catalog_badge_working
                ),
                color = if (script.isPatched) spec.statusOutdated else spec.statusUpdated
            )
            BadgeTint(
                text = stringResource(
                    if (script.isFree) R.string.badge_free else R.string.filter_paid
                ),
                color = if (script.isFree) colors.primary else spec.statusKey
            )
            BadgeTint(
                text = stringResource(
                    if (script.isKeyless) R.string.catalog_filter_keyless
                    else R.string.badge_key
                ),
                color = if (script.isKeyless) spec.statusUpdated else spec.statusKey
            )
            if (script.verified) {
                BadgeTint(
                    text = stringResource(R.string.catalog_filter_verified),
                    color = colors.secondary
                )
            }
            if (script.isUniversal) {
                BadgeTint(
                    text = stringResource(R.string.catalog_filter_universal),
                    color = colors.tertiary
                )
            }
            if (script.isHub) {
                BadgeTint(
                    text = stringResource(R.string.catalog_badge_hub),
                    color = colors.primary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricPill(Icons.Rounded.Visibility, formatCompactCount(script.views))
            if (script.likeCount > 0) {
                MetricPill(Icons.Rounded.ThumbUp, formatCompactCount(script.likeCount.toLong()))
            }
            if (script.executes > 0) {
                MetricPill(Icons.Rounded.PlayArrow, formatCompactCount(script.executes))
            }
            Spacer(Modifier.weight(1f))
            // One-tap copy
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (justCopied) spec.statusUpdated.copy(alpha = 0.16f)
                        else colors.primary.copy(alpha = 0.12f)
                    )
                    .border(
                        0.8.dp,
                        if (justCopied) spec.statusUpdated.copy(alpha = 0.40f)
                        else colors.primary.copy(alpha = 0.30f),
                        CircleShape
                    )
                    .clickable {
                        justCopied = true
                        onCopy()
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = justCopied,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(initialScale = 0.7f)) togetherWith
                            (fadeOut(tween(100)) + scaleOut(targetScale = 0.7f))
                    },
                    label = "catCopyIcon"
                ) { done ->
                    Icon(
                        imageVector = if (done) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (done) spec.statusUpdated else colors.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (justCopied) stringResource(R.string.copied)
                    else stringResource(R.string.scripts_copy_short),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (justCopied) spec.statusUpdated else colors.primary
                )
            }
            // Save to local library
            IconButton(
                onClick = onSave,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (saved) spec.statusUpdated.copy(alpha = 0.14f)
                        else colors.onSurface.copy(alpha = 0.06f)
                    )
            ) {
                Icon(
                    imageVector = if (saved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                    contentDescription = stringResource(R.string.catalog_save_btn),
                    tint = if (saved) spec.statusUpdated else colors.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CatalogThumb(url: String?, title: String, size: androidx.compose.ui.unit.Dp) {
    val shape = RoundedCornerShape(14.dp)
    val palette = listOf(Color(0xFF4F46E5), Color(0xFF0284C7), Color(0xFF059669), Color(0xFFD97706), Color(0xFFBE185D))
    val fallbackColor = palette[title.hashCode().absoluteValue % palette.size]
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(fallbackColor.copy(alpha = 0.18f))
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = fallbackColor,
                modifier = Modifier.size(size * 0.45f)
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(160)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = fallbackColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(size * 0.4f)
                    )
                },
                error = {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = fallbackColor,
                        modifier = Modifier.size(size * 0.42f)
                    )
                }
            )
        }
    }
}

@Composable
private fun MetricPill(icon: ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CatalogFilterSheet(
    initial: CatalogFilters,
    hasQuery: Boolean,
    onDismiss: () -> Unit,
    onApply: (CatalogFilters) -> Unit,
    onReset: () -> Unit
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var draft by remember(initial) { mutableStateOf(initial) }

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
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.catalog_filters_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onReset) {
                    Text(stringResource(R.string.clear_filters))
                }
            }

            if (!hasQuery) {
                FilterSwitchRow(
                    title = stringResource(R.string.catalog_trending),
                    checked = draft.trendingOnly,
                    onCheckedChange = { draft = draft.copy(trendingOnly = it) }
                )
            }

            FilterSection(stringResource(R.string.catalog_section_price)) {
                QuickChip(
                    label = stringResource(R.string.filter_all),
                    selected = draft.mode == CatalogModeFilter.ALL,
                    onClick = { draft = draft.copy(trendingOnly = false, mode = CatalogModeFilter.ALL) }
                )
                QuickChip(
                    label = stringResource(R.string.badge_free),
                    selected = draft.mode == CatalogModeFilter.FREE,
                    onClick = { draft = draft.copy(trendingOnly = false, mode = CatalogModeFilter.FREE) }
                )
                QuickChip(
                    label = stringResource(R.string.filter_paid),
                    selected = draft.mode == CatalogModeFilter.PAID,
                    onClick = { draft = draft.copy(trendingOnly = false, mode = CatalogModeFilter.PAID) }
                )
            }

            FilterSection(stringResource(R.string.catalog_section_key)) {
                QuickChip(
                    label = stringResource(R.string.filter_all),
                    selected = draft.keyFilter == CatalogKeyFilter.ALL,
                    onClick = { draft = draft.copy(trendingOnly = false, keyFilter = CatalogKeyFilter.ALL) }
                )
                QuickChip(
                    label = stringResource(R.string.catalog_filter_keyless),
                    selected = draft.keyFilter == CatalogKeyFilter.KEYLESS,
                    onClick = { draft = draft.copy(trendingOnly = false, keyFilter = CatalogKeyFilter.KEYLESS) }
                )
                QuickChip(
                    label = stringResource(R.string.badge_key),
                    selected = draft.keyFilter == CatalogKeyFilter.KEY_REQUIRED,
                    onClick = { draft = draft.copy(trendingOnly = false, keyFilter = CatalogKeyFilter.KEY_REQUIRED) }
                )
            }

            FilterSection(stringResource(R.string.catalog_section_status)) {
                QuickChip(
                    label = stringResource(R.string.filter_all),
                    selected = draft.patchFilter == CatalogPatchFilter.ALL,
                    onClick = { draft = draft.copy(trendingOnly = false, patchFilter = CatalogPatchFilter.ALL) }
                )
                QuickChip(
                    label = stringResource(R.string.catalog_filter_working),
                    selected = draft.patchFilter == CatalogPatchFilter.WORKING,
                    onClick = { draft = draft.copy(trendingOnly = false, patchFilter = CatalogPatchFilter.WORKING) }
                )
                QuickChip(
                    label = stringResource(R.string.catalog_badge_patched),
                    selected = draft.patchFilter == CatalogPatchFilter.PATCHED,
                    onClick = { draft = draft.copy(trendingOnly = false, patchFilter = CatalogPatchFilter.PATCHED) }
                )
            }

            FilterSection(stringResource(R.string.catalog_section_scope)) {
                QuickChip(
                    label = stringResource(R.string.filter_all),
                    selected = draft.scopeFilter == CatalogScopeFilter.ALL,
                    onClick = { draft = draft.copy(trendingOnly = false, scopeFilter = CatalogScopeFilter.ALL) }
                )
                QuickChip(
                    label = stringResource(R.string.catalog_filter_universal),
                    selected = draft.scopeFilter == CatalogScopeFilter.UNIVERSAL,
                    onClick = { draft = draft.copy(trendingOnly = false, scopeFilter = CatalogScopeFilter.UNIVERSAL) }
                )
                QuickChip(
                    label = stringResource(R.string.catalog_filter_game_only),
                    selected = draft.scopeFilter == CatalogScopeFilter.GAME_ONLY,
                    onClick = { draft = draft.copy(trendingOnly = false, scopeFilter = CatalogScopeFilter.GAME_ONLY) }
                )
            }

            FilterSwitchRow(
                title = stringResource(R.string.catalog_filter_verified),
                checked = draft.verifiedOnly,
                onCheckedChange = { draft = draft.copy(trendingOnly = false, verifiedOnly = it) }
            )
            FilterSwitchRow(
                title = stringResource(R.string.catalog_filter_hubs),
                checked = draft.hubOnly,
                onCheckedChange = { draft = draft.copy(hubOnly = it) }
            )

            FilterSection(stringResource(R.string.catalog_section_sort)) {
                CatalogSort.entries.forEach { option ->
                    QuickChip(
                        label = stringResource(option.labelRes()),
                        selected = draft.sortBy == option,
                        onClick = { draft = draft.copy(trendingOnly = false, sortBy = option) }
                    )
                }
            }

            FilterSection(stringResource(R.string.catalog_section_order)) {
                QuickChip(
                    label = stringResource(R.string.catalog_order_desc),
                    selected = draft.order == CatalogOrder.DESC,
                    onClick = { draft = draft.copy(trendingOnly = false, order = CatalogOrder.DESC) },
                    icon = Icons.Rounded.ArrowDownward
                )
                QuickChip(
                    label = stringResource(R.string.catalog_order_asc),
                    selected = draft.order == CatalogOrder.ASC,
                    onClick = { draft = draft.copy(trendingOnly = false, order = CatalogOrder.ASC) },
                    icon = Icons.Rounded.ArrowUpward
                )
            }

            Button(
                onClick = { onApply(draft) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.catalog_apply),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun FilterSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        WeaoSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CatalogPreviewSheet(
    script: CatalogScript,
    saved: Boolean,
    onFetchCode: suspend (String) -> String?,
    onSave: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onOpenWeb: () -> Unit,
    onDismiss: () -> Unit
) {
    val spec = LocalThemeSpec.current
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var resolvedCode by remember(script.id) { mutableStateOf(script.code) }
    var loadingCode by remember(script.id) { mutableStateOf(script.code.isBlank()) }
    var wrapText by remember { mutableStateOf(true) }

    LaunchedEffect(script.slug) {
        if (resolvedCode.isBlank()) {
            loadingCode = true
            val fetched = onFetchCode(script.slug)
            if (!fetched.isNullOrBlank()) resolvedCode = fetched
            loadingCode = false
        }
    }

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
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                CatalogThumb(url = script.imageUrl, title = script.gameName, size = 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = script.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            append(script.gameName)
                            if (script.credits.isNotEmpty()) append(" · ${script.credits.joinToString(", ")}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgeTint(
                    text = stringResource(if (script.isPatched) R.string.catalog_badge_patched else R.string.catalog_badge_working),
                    color = if (script.isPatched) spec.statusOutdated else spec.statusUpdated
                )
                BadgeTint(
                    text = stringResource(if (script.isFree) R.string.badge_free else R.string.filter_paid),
                    color = if (script.isFree) MaterialTheme.colorScheme.primary else spec.statusKey
                )
                BadgeTint(
                    text = stringResource(if (script.isKeyless) R.string.catalog_filter_keyless else R.string.badge_key),
                    color = if (script.isKeyless) spec.statusUpdated else spec.statusKey
                )
                if (script.verified) BadgeTint(stringResource(R.string.catalog_filter_verified), MaterialTheme.colorScheme.secondary)
                if (script.isUniversal) BadgeTint(stringResource(R.string.catalog_filter_universal), MaterialTheme.colorScheme.tertiary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricPill(Icons.Rounded.Visibility, formatCompactCount(script.views))
                MetricPill(Icons.Rounded.ThumbUp, formatCompactCount(script.likeCount.toLong()))
                MetricPill(Icons.Rounded.PlayArrow, formatCompactCount(script.executes))
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (wrapText) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )
                        .clickable { wrapText = !wrapText }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.WrapText,
                        contentDescription = null,
                        tint = if (wrapText) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.scripts_wrap),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (wrapText) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (loadingCode) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.6.dp)
                }
            } else {
                LuaCodeBox(
                    code = resolvedCode.ifBlank { "-- ${script.webUrl}" },
                    maxLines = 22,
                    fontSizeSp = 11.5f,
                    showLineNumbers = true,
                    softWrap = wrapText
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(spec.statusKey.copy(alpha = 0.10f))
                    .border(0.7.dp, spec.statusKey.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = spec.statusKey,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.catalog_safety_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onCopy(resolvedCode.ifBlank { script.webUrl }) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.scripts_copy_short), maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onSave(resolvedCode) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (saved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(if (saved) R.string.catalog_saved_short else R.string.catalog_save_btn),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onShare(resolvedCode.ifBlank { script.webUrl }) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.scripts_share), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenWeb,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.catalog_open_site), maxLines = 1)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

private fun CatalogSort.labelRes(): Int = when (this) {
    CatalogSort.VIEWS -> R.string.catalog_sort_views
    CatalogSort.LIKES -> R.string.catalog_sort_likes
    CatalogSort.NEWEST -> R.string.catalog_sort_newest
    CatalogSort.UPDATED -> R.string.catalog_sort_updated
}

private fun formatCompactCount(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0).replace(".0M", "M")
    value >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0).replace(".0K", "K")
    else -> value.toString()
}
