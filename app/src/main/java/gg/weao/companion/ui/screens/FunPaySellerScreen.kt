package gg.weao.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.FunPaySellerState
import gg.weao.companion.R
import gg.weao.companion.data.FunPayLot
import gg.weao.companion.data.FunPayLotTerm
import gg.weao.companion.data.FunPaySeller
import gg.weao.companion.ui.components.CardDivider
import gg.weao.companion.ui.components.InfoCard
import gg.weao.companion.ui.components.glass
import gg.weao.companion.util.WeaoDates
import gg.weao.companion.util.openUrl
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val FunPayOrange = Color(0xFFFF7A00)

private data class SellerGroup(
    val key: String,
    val exploitTitle: String?,
    val lots: List<FunPayLot>
)

private fun termDays(term: FunPayLotTerm): Int? = when (term) {
    FunPayLotTerm.DAYS_7 -> 7
    FunPayLotTerm.DAYS_30 -> 30
    FunPayLotTerm.DAYS_60 -> 60
    else -> null
}

@Composable
fun FunPaySellerScreen(
    state: FunPaySellerState,
    initialExploitTitle: String?,
    onRefresh: (Boolean) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val sellerState = state
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val linkError = stringResource(R.string.open_link_error)
    var lotQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onRefresh(false)
    }

    val sellerLots = sellerState.lots
    val filteredLots = remember(sellerLots, lotQuery) {
        val query = lotQuery.trim()
        if (query.isBlank()) {
            sellerLots
        } else {
            sellerLots.filter { lot ->
                lot.displayName.contains(query, ignoreCase = true) ||
                    lot.exploitTitle?.contains(query, ignoreCase = true) == true ||
                    lot.platform?.contains(query, ignoreCase = true) == true
            }
        }
    }
    val groups = remember(filteredLots) {
        val grouped = linkedMapOf<String?, MutableList<FunPayLot>>()
        filteredLots.forEach { lot ->
            grouped.getOrPut(lot.exploitTitle) { mutableListOf() }.add(lot)
        }
        grouped.map { (title, lots) ->
            SellerGroup(key = title ?: "other", exploitTitle = title, lots = lots)
        }
    }
    val focus = initialExploitTitle?.trim().orEmpty()
    val orderedGroups = remember(groups, focus) {
        val preferredOrder = FunPaySeller.lots
            .mapNotNull { it.exploitTitle }
            .distinct()
        val sorted = groups.sortedWith(
            compareBy(
                { it.exploitTitle == null },
                { group ->
                    val index = preferredOrder.indexOf(group.exploitTitle)
                    if (index == -1) Int.MAX_VALUE else index
                },
                { it.exploitTitle.orEmpty() }
            )
        )
        if (focus.isBlank()) {
            sorted
        } else {
            sorted.sortedByDescending { group ->
                group.exploitTitle?.equals(focus, ignoreCase = true) == true
            }
        }
    }

    fun open(url: String) {
        openUrl(context, url) {
            scope.launch { snackbarHostState.showSnackbar(linkError) }
        }
    }

    val trusted = sellerState.checkedAt != null && !sellerState.isLoading && !sellerState.error
    val availableCount = sellerLots.count { (sellerState.stock[it.id] ?: 0) > 0 }
    val bestValueIds = remember(sellerLots, sellerState.stock, trusted) {
        if (!trusted) {
            emptySet()
        } else {
            sellerLots
                .filter { lot ->
                    (sellerState.stock[lot.id] ?: 0) > 0 &&
                        lot.priceValue != null &&
                        termDays(lot.term) != null
                }
                .groupBy { it.displayName.lowercase() }
                .mapNotNull { (_, lots) ->
                    if (lots.size < 2) {
                        null
                    } else {
                        val daily = lots.map { lot ->
                            lot to (lot.priceValue!! / termDays(lot.term)!!)
                        }
                        val min = daily.minOf { it.second }
                        val cheapest = daily
                            .filter { abs(it.second - min) < 0.01 }
                            .map { it.first }
                        if (cheapest.size == 1) cheapest.first().id else null
                    }
                }
                .toSet()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.funpay_seller_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp).glass()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onRefresh(true) },
                        enabled = !sellerState.isLoading,
                        modifier = Modifier.padding(end = 8.dp).glass()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.funpay_seller_refresh)
                        )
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
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "seller") {
                SellerHero(
                    onOpenProfile = { open(FunPaySeller.PROFILE_URL) }
                )
            }

            item(key = "availability") {
                AvailabilityCard(
                    state = sellerState,
                    availableCount = availableCount,
                    onRefresh = { onRefresh(true) }
                )
            }

            item(key = "lot_search") {
                OutlinedTextField(
                    value = lotQuery,
                    onValueChange = { lotQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(stringResource(R.string.funpay_seller_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (lotQuery.isNotEmpty()) {
                            IconButton(onClick = { lotQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }

            if (orderedGroups.isEmpty()) {
                item(key = "empty") {
                    InfoCard(title = stringResource(R.string.funpay_seller_empty_title)) {
                        Text(
                            text = stringResource(
                                if (lotQuery.isNotBlank()) R.string.funpay_seller_search_empty
                                else R.string.funpay_seller_empty_text
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { open(FunPaySeller.PROFILE_URL) },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.funpay_seller_profile_short))
                        }
                    }
                }
            }

            orderedGroups.forEach { group ->
                item(key = "group_${group.key}") {
                    InfoCard(
                        title = group.exploitTitle
                            ?: stringResource(R.string.funpay_seller_other_tools),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        group.lots.forEachIndexed { index, lot ->
                            if (index > 0) CardDivider()
                            SellerLotRow(
                                lot = lot,
                                stock = sellerState.stock[lot.id] ?: 0,
                                trusted = trusted,
                                bestValue = lot.id in bestValueIds,
                                onBuy = { open(FunPaySeller.lotUrl(lot.id)) },
                                onOpenProfile = { open(FunPaySeller.PROFILE_URL) }
                            )
                        }
                    }
                }
            }

            item(key = "disclaimer") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.funpay_seller_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerHero(onOpenProfile: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        FunPayOrange.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(
                1.dp,
                FunPayOrange.copy(alpha = 0.45f),
                MaterialTheme.shapes.large
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FunPayOrange),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SX",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "SynapseXseller",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.funpay_seller_role),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = FunPayOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.funpay_seller_rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onOpenProfile,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = FunPayOrange,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.funpay_seller_profile))
        }
    }
}

@Composable
private fun AvailabilityCard(
    state: FunPaySellerState,
    availableCount: Int,
    onRefresh: () -> Unit
) {
    val checkedRelative = WeaoDates.relativeLower(state.checkedAt)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(17.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            state.error -> {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = when {
                    state.isLoading -> stringResource(R.string.funpay_seller_checking)
                    state.error -> stringResource(R.string.funpay_seller_failed)
                    else -> stringResource(R.string.funpay_seller_in_stock, availableCount)
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = when {
                    state.isLoading -> stringResource(R.string.funpay_seller_checking_sub)
                    state.error && state.checkedAt != null ->
                        stringResource(R.string.funpay_seller_stale_sub, availableCount)
                    state.error -> stringResource(R.string.funpay_seller_failed_sub)
                    checkedRelative != null -> stringResource(R.string.funpay_seller_checked, checkedRelative)
                    else -> stringResource(R.string.funpay_seller_checking_sub)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onRefresh, enabled = !state.isLoading) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.funpay_seller_refresh),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SellerLotRow(
    lot: FunPayLot,
    stock: Int,
    trusted: Boolean,
    bestValue: Boolean,
    onBuy: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val available = stock > 0
    val days = termDays(lot.term)
    val pricePerDay = if (lot.priceValue != null && days != null) {
        (lot.priceValue / days).roundToInt()
    } else {
        null
    }
    val termLabel = when (lot.term) {
        FunPayLotTerm.LIFETIME -> stringResource(R.string.funpay_seller_term_lifetime)
        FunPayLotTerm.DAYS_7 -> stringResource(R.string.funpay_seller_term_7d)
        FunPayLotTerm.DAYS_30 -> stringResource(R.string.funpay_seller_term_30d)
        FunPayLotTerm.DAYS_60 -> stringResource(R.string.funpay_seller_term_60d)
        FunPayLotTerm.OTHER -> stringResource(R.string.funpay_seller_term_other)
    }
    val details = listOfNotNull(termLabel, lot.platform).joinToString(" · ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = lot.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(3.dp))
            val statusText = when {
                !trusted -> stringResource(R.string.funpay_seller_lot_unknown)
                available -> stringResource(R.string.funpay_seller_lot_stock, stock)
                else -> stringResource(R.string.funpay_seller_lot_out)
            }
            val statusColor = when {
                !trusted -> MaterialTheme.colorScheme.onSurfaceVariant
                available -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.error
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = lot.price ?: stringResource(R.string.funpay_seller_price_unknown),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (bestValue) {
                Text(
                    text = stringResource(R.string.funpay_seller_best_value),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (pricePerDay != null) {
                Text(
                    text = stringResource(R.string.funpay_seller_price_per_day, pricePerDay),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(5.dp))
            if (trusted && available) {
                Button(
                    onClick = onBuy,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.funpay_seller_buy), maxLines = 1)
                }
            } else {
                OutlinedButton(
                    onClick = onOpenProfile,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.funpay_seller_profile_short), maxLines = 1)
                }
            }
        }
    }
}
