package gg.weao.companion.ui.screens

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyRuble
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.data.Exploit
import gg.weao.companion.data.FunPaySeller
import gg.weao.companion.ui.components.LogoThumb
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.localExploitLogo
import gg.weao.companion.util.copyToClipboard
import gg.weao.companion.util.openUrl
import kotlinx.coroutines.launch

private fun marketSearchTerm(term: String, addKeyWord: Boolean): String {
    val parts = mutableListOf(term.trim())
    if (!term.contains("roblox", ignoreCase = true)) parts += "Roblox"
    if (addKeyWord &&
        !term.contains("ключ", ignoreCase = true) &&
        !term.contains("key", ignoreCase = true)
    ) {
        parts += "ключ"
    }
    return parts.filter { it.isNotBlank() }.joinToString(" ")
}

private data class KeyMarket(
    val name: String,
    val monogram: String,
    val accent: Color,
    @param:StringRes val descriptionRes: Int,
    @param:StringRes val paymentsRes: Int,
    @param:StringRes val badgeRes: Int,
    val browseUrl: String,
    val directSearch: ((String) -> String)? = null,
    val copyBeforeOpen: Boolean = false
)

private val keyMarkets = listOf(
    KeyMarket(
        name = "FunPay",
        monogram = "FP",
        accent = Color(0xFFFF7A00),
        descriptionRes = R.string.key_markets_funpay_desc,
        paymentsRes = R.string.key_markets_funpay_pay,
        badgeRes = R.string.key_markets_funpay_badge,
        browseUrl = "https://funpay.com/lots/874/",
        copyBeforeOpen = true
    ),
    KeyMarket(
        name = "Playerok",
        monogram = "P",
        accent = Color(0xFF7C3AED),
        descriptionRes = R.string.key_markets_playerok_desc,
        paymentsRes = R.string.key_markets_playerok_pay,
        badgeRes = R.string.key_markets_playerok_badge,
        browseUrl = "https://playerok.com/roblox/other",
        copyBeforeOpen = true
    ),
    KeyMarket(
        name = "Plati.Market",
        monogram = "PM",
        accent = Color(0xFF2563EB),
        descriptionRes = R.string.key_markets_plati_desc,
        paymentsRes = R.string.key_markets_plati_pay,
        badgeRes = R.string.key_markets_plati_badge,
        browseUrl = "https://plati.market/",
        directSearch = { term ->
            "https://plati.market/search/?searchstr=" + Uri.encode(marketSearchTerm(term, false))
        }
    ),
    KeyMarket(
        name = "Avito",
        monogram = "A",
        accent = Color(0xFF00A9FF),
        descriptionRes = R.string.key_markets_avito_desc,
        paymentsRes = R.string.key_markets_avito_pay,
        badgeRes = R.string.key_markets_avito_badge,
        browseUrl = "https://www.avito.ru/",
        directSearch = { term ->
            "https://www.avito.ru/all?q=" + Uri.encode(marketSearchTerm(term, true))
        }
    ),
    KeyMarket(
        name = "Юла",
        monogram = "Ю",
        accent = Color(0xFFEF4444),
        descriptionRes = R.string.key_markets_youla_desc,
        paymentsRes = R.string.key_markets_youla_pay,
        badgeRes = R.string.key_markets_youla_badge,
        browseUrl = "https://youla.ru/",
        directSearch = { term ->
            "https://youla.ru/all?q=" + Uri.encode(marketSearchTerm(term, true))
        }
    )
)

@Composable
fun KeyMarketsScreen(
    exploits: List<Exploit>,
    initialExploitId: String?,
    onOpenSeller: (String) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val linkError = stringResource(R.string.open_link_error)
    val fallbackQuery = stringResource(R.string.key_markets_fallback_query)

    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(initialExploitId, exploits) {
        if (query.isBlank() && initialExploitId != null) {
            exploits.firstOrNull { it.id == initialExploitId }?.let { query = it.title }
        }
    }

    val term = query.trim()
    val uniqueExploits = remember(exploits) {
        exploits.filter { !it.hidden }.distinctBy { it.title.lowercase() }
    }
    val keyExploits = remember(uniqueExploits) {
        uniqueExploits.filter { it.keysystem }
    }
    val suggestions = remember(uniqueExploits, keyExploits, term) {
        if (term.isBlank()) {
            keyExploits.take(12)
        } else {
            uniqueExploits.filter { it.title.contains(term, ignoreCase = true) }.take(12)
        }
    }

    fun notify(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun copyQuery() {
        copyToClipboard(context, "key_query", term.ifBlank { fallbackQuery })
        notify(resources.getString(R.string.key_markets_copied))
    }

    fun openMarket(market: KeyMarket) {
        if (market.copyBeforeOpen) {
            if (term.isNotBlank()) copyQuery()
            openUrl(context, market.browseUrl) { notify(linkError) }
        } else {
            val url = if (term.isBlank()) {
                market.browseUrl
            } else {
                market.directSearch?.invoke(term) ?: market.browseUrl
            }
            openUrl(context, url) { notify(linkError) }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.key_markets_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp).glass()) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "hero") {
                KeyMarketsHero()
            }

            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(stringResource(R.string.key_markets_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )
            }

            if (suggestions.isNotEmpty()) {
                item(key = "suggestions") {
                    Column {
                        Text(
                            text = stringResource(
                                if (term.isBlank()) R.string.key_markets_suggestions_keys
                                else R.string.key_markets_suggestions_matches
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(suggestions, key = { it.id }) { exploit ->
                                KeySuggestionChip(
                                    exploit = exploit,
                                    onClick = {
                                        query = exploit.title
                                        focusManager.clearFocus()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "query") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.key_markets_query_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (term.isBlank()) {
                                stringResource(R.string.key_markets_query_empty)
                            } else {
                                term
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { copyQuery() }) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.key_markets_copy_query),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item(key = "markets_header") {
                Column(Modifier.padding(top = 2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.key_markets_marketplaces),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.CurrencyRuble,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.key_markets_marketplaces_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "market_funpay") {
                MarketCard(
                    market = keyMarkets.first { it.name == "FunPay" },
                    hasQuery = term.isNotBlank(),
                    onCopy = { copyQuery() },
                    onOpen = {
                        openMarket(keyMarkets.first { it.name == "FunPay" })
                    }
                )
            }

            item(key = "seller") {
                FunPaySellerCard(
                    onOpenLots = { onOpenSeller(term) },
                    onOpenProfile = {
                        openUrl(context, FunPaySeller.PROFILE_URL) {
                            notify(linkError)
                        }
                    }
                )
            }

            items(keyMarkets.drop(1), key = { it.name }) { market ->
                MarketCard(
                    market = market,
                    hasQuery = term.isNotBlank(),
                    onCopy = { copyQuery() },
                    onOpen = { openMarket(market) }
                )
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
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.key_markets_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyMarketsHero() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.large
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CurrencyRuble,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.key_markets_hero_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.key_markets_hero_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KeySuggestionChip(
    exploit: Exploit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(start = 5.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LogoThumb(
            url = exploit.logo,
            title = exploit.title,
            size = 24.dp,
            localRes = localExploitLogo(exploit)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = exploit.title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        if (exploit.keysystem) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun FunPaySellerCard(
    onOpenLots: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val orange = Color(0xFFFF7A00)
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        orange.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(1.dp, orange.copy(alpha = 0.45f), shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(orange),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SX",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.funpay_seller_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.funpay_seller_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.funpay_seller_card_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = orange
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onOpenLots,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = orange,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.funpay_seller_card_lots),
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onOpenProfile,
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.funpay_seller_card_profile),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MarketCard(
    market: KeyMarket,
    hasQuery: Boolean,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val isTop = market.name == "FunPay"
    val borderColor = if (isTop) {
        market.accent.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(market.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = market.monogram,
                    color = market.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = market.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(7.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(market.accent.copy(alpha = 0.12f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isTop) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = market.accent,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = stringResource(market.badgeRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = market.accent,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(market.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(9.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CreditCard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(market.paymentsRes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (market.copyBeforeOpen) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = stringResource(
                    if (hasQuery) R.string.key_markets_handoff_hint
                    else R.string.key_markets_handoff_hint_empty
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        Spacer(Modifier.height(9.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onCopy,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.key_markets_copy_query),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onOpen,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isTop) market.accent else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (market.copyBeforeOpen) {
                        Icons.Rounded.Storefront
                    } else {
                        Icons.AutoMirrored.Rounded.OpenInNew
                    },
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        when {
                            !hasQuery -> R.string.key_markets_open_section
                            market.copyBeforeOpen -> R.string.key_markets_copy_and_open
                            else -> R.string.key_markets_find
                        }
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
