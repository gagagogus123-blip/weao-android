package gg.weao.companion.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.data.ExploitFilters
import gg.weao.companion.data.ExploitKind
import gg.weao.companion.data.PriceFilter
import gg.weao.companion.data.SortMode
import gg.weao.companion.data.StatusFilter

@Composable
fun FilterSheet(
    filters: ExploitFilters,
    resultCount: Int,
    favoritesCount: Int,
    onFiltersChange: (ExploitFilters) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 800.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.filters),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (filters.activeCount > 0) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.active_filters,
                                        filters.activeCount
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.filter_sheet_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = { onFiltersChange(ExploitFilters(query = filters.query)) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.reset))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                FilterSection(
                    icon = Icons.Rounded.Devices,
                    title = stringResource(R.string.filter_platform)
                ) {
                    FilterChoiceChip(
                        text = stringResource(R.string.platform_windows),
                        selected = "Windows" in filters.platforms,
                        onClick = { togglePlatform(filters, "Windows", onFiltersChange) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.platform_mac),
                        selected = "Mac" in filters.platforms,
                        onClick = { togglePlatform(filters, "Mac", onFiltersChange) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.platform_android),
                        selected = "Android" in filters.platforms,
                        onClick = { togglePlatform(filters, "Android", onFiltersChange) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.platform_ios),
                        selected = "iOS" in filters.platforms,
                        onClick = { togglePlatform(filters, "iOS", onFiltersChange) }
                    )
                }

                FilterSection(
                    icon = Icons.Rounded.Category,
                    title = stringResource(R.string.filter_type)
                ) {
                    FilterChoiceChip(
                        text = stringResource(R.string.type_script),
                        selected = ExploitKind.SCRIPT in filters.kinds,
                        onClick = {
                            onFiltersChange(filters.copy(kinds = filters.kinds.toggle(ExploitKind.SCRIPT)))
                        }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.type_external),
                        selected = ExploitKind.EXTERNAL in filters.kinds,
                        onClick = {
                            onFiltersChange(filters.copy(kinds = filters.kinds.toggle(ExploitKind.EXTERNAL)))
                        }
                    )
                }

                FilterSection(
                    icon = Icons.Rounded.LocalOffer,
                    title = stringResource(R.string.filter_price)
                ) {
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_all),
                        selected = filters.price == PriceFilter.ALL,
                        onClick = { onFiltersChange(filters.copy(price = PriceFilter.ALL)) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_free),
                        selected = filters.price == PriceFilter.FREE,
                        onClick = { onFiltersChange(filters.copy(price = PriceFilter.FREE)) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_paid),
                        selected = filters.price == PriceFilter.PAID,
                        onClick = { onFiltersChange(filters.copy(price = PriceFilter.PAID)) }
                    )
                }

                FilterSection(
                    icon = Icons.Rounded.CheckCircle,
                    title = stringResource(R.string.filter_status)
                ) {
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_all),
                        selected = filters.status == StatusFilter.ALL,
                        onClick = { onFiltersChange(filters.copy(status = StatusFilter.ALL)) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_updated),
                        selected = filters.status == StatusFilter.UPDATED,
                        onClick = { onFiltersChange(filters.copy(status = StatusFilter.UPDATED)) }
                    )
                    FilterChoiceChip(
                        text = stringResource(R.string.filter_outdated),
                        selected = filters.status == StatusFilter.OUTDATED,
                        onClick = { onFiltersChange(filters.copy(status = StatusFilter.OUTDATED)) }
                    )
                }

                FilterSection(
                    icon = Icons.Rounded.Shield,
                    title = stringResource(R.string.filter_detection)
                ) {
                    FilterToggle(
                        icon = Icons.Rounded.Shield,
                        title = stringResource(R.string.filter_undetected),
                        checked = filters.undetectedOnly,
                        onCheckedChange = {
                            onFiltersChange(filters.copy(undetectedOnly = it))
                        }
                    )
                }

                FilterSection(
                    icon = Icons.Rounded.Star,
                    title = if (favoritesCount > 0) {
                        stringResource(R.string.favorites_count, favoritesCount)
                    } else {
                        stringResource(R.string.favorites)
                    }
                ) {
                    FilterToggle(
                        icon = Icons.Rounded.Star,
                        title = stringResource(R.string.filter_favorites_only),
                        checked = filters.favoritesOnly,
                        onCheckedChange = {
                            onFiltersChange(filters.copy(favoritesOnly = it))
                        }
                    )
                }

                FilterSection(
                    icon = Icons.AutoMirrored.Rounded.Sort,
                    title = stringResource(R.string.filter_sort)
                ) {
                    SortMode.entries.forEach { sort ->
                        FilterChoiceChip(
                            text = stringResource(sort.labelRes()),
                            selected = filters.sort == sort,
                            onClick = { onFiltersChange(filters.copy(sort = sort)) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            Surface(
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    )
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = stringResource(R.string.show_results_count, resultCount),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSection(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.padding(top = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(9.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun FilterChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            selectedLabelColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun FilterToggle(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable { onCheckedChange(!checked) },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

private fun togglePlatform(
    filters: ExploitFilters,
    platform: String,
    onFiltersChange: (ExploitFilters) -> Unit
) {
    onFiltersChange(filters.copy(platforms = filters.platforms.toggle(platform)))
}

private fun <T> Set<T>.toggle(value: T): Set<T> {
    return if (value in this) this - value else this + value
}

private fun SortMode.labelRes(): Int = when (this) {
    SortMode.RECOMMENDED -> R.string.sort_recommended
    SortMode.NAME -> R.string.sort_name
    SortMode.RECENT -> R.string.sort_recent
    SortMode.SUNC -> R.string.sort_sunc
    SortMode.PRICE -> R.string.sort_price
}
