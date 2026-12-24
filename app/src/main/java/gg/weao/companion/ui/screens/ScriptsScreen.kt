package gg.weao.companion.ui.screens

import android.content.ClipboardManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.data.BuiltInScriptTemplates
import gg.weao.companion.data.SavedScript
import gg.weao.companion.data.SavedScriptsStore
import gg.weao.companion.data.ScriptCategory
import gg.weao.companion.data.ScriptTemplate
import gg.weao.companion.ui.components.QuickChip
import gg.weao.companion.ui.components.WeaoSheetShape
import gg.weao.companion.ui.components.WeaoSwitch
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.highlightLua
import gg.weao.companion.ui.components.weaoSheetContainerColor
import gg.weao.companion.ui.components.weaoSheetScrimColor
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.LocalThemeSpec
import gg.weao.companion.ui.theme.iosPressScale
import gg.weao.companion.util.WeaoDates
import gg.weao.companion.util.copyToClipboard
import gg.weao.companion.util.shareText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ScriptSort(val labelRes: Int) {
    RECENT(R.string.scripts_sort_recent),
    MOST_USED(R.string.scripts_sort_used),
    NAME(R.string.scripts_sort_name)
}

private enum class ScriptFilterKind { ALL, PINNED }

@Composable
fun ScriptsScreen(
    dockPadding: androidx.compose.ui.unit.Dp,
    scripts: List<SavedScript>,
    onSave: (String?, String, String, String?, ScriptCategory, List<String>, Boolean, String?) -> Unit,
    onDelete: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onCopyTracked: (String) -> Unit,
    onAddTemplate: (ScriptTemplate) -> Unit,
    onImportBackup: (String) -> Int,
    onOpenCatalog: () -> Unit = {},
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current

    var query by rememberSaveable { mutableStateOf("") }
    var filterPinnedOnly by rememberSaveable { mutableStateOf(false) }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var sortModeName by rememberSaveable { mutableStateOf(ScriptSort.RECENT.name) }
    var compactMode by rememberSaveable { mutableStateOf(false) }

    var editorOpen by remember { mutableStateOf(false) }
    var editingScript by remember { mutableStateOf<SavedScript?>(null) }
    var viewerScript by remember { mutableStateOf<SavedScript?>(null) }
    var templatesOpen by remember { mutableStateOf(false) }
    var backupOpen by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<SavedScript?>(null) }

    val selectedCategory = selectedCategoryName?.let { ScriptCategory.fromKey(it) }
    val sortMode = ScriptSort.entries.firstOrNull { it.name == sortModeName } ?: ScriptSort.RECENT

    val totalLines = remember(scripts) { scripts.sumOf { it.lineCount } }
    val totalCopies = remember(scripts) { scripts.sumOf { it.copyCount } }
    val pinnedCount = remember(scripts) { scripts.count { it.pinned } }

    val filtered = remember(scripts, query, filterPinnedOnly, selectedCategory, sortMode) {
        val text = query.trim()
        val matched = scripts.filter { script ->
            if (filterPinnedOnly && !script.pinned) return@filter false
            if (selectedCategory != null && script.category != selectedCategory) return@filter false
            if (text.isBlank()) return@filter true
            script.title.contains(text, ignoreCase = true) ||
                script.code.contains(text, ignoreCase = true) ||
                script.note?.contains(text, ignoreCase = true) == true ||
                script.gameName?.contains(text, ignoreCase = true) == true ||
                script.tags.any { it.contains(text, ignoreCase = true) }
        }
        when (sortMode) {
            ScriptSort.RECENT -> matched.sortedWith(
                compareByDescending<SavedScript> { it.pinned }.thenByDescending { it.updatedAt }
            )
            ScriptSort.MOST_USED -> matched.sortedWith(
                compareByDescending<SavedScript> { it.pinned }
                    .thenByDescending { it.copyCount }
                    .thenByDescending { it.updatedAt }
            )
            ScriptSort.NAME -> matched.sortedWith(
                compareByDescending<SavedScript> { it.pinned }
                    .thenBy { it.title.lowercase() }
            )
        }
    }

    fun openNew() {
        focusManager.clearFocus()
        editingScript = null
        editorOpen = true
    }

    fun notify(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            val fabInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .padding(bottom = dockPadding)
                    .iosPressScale(fabInteraction, pressedScale = 0.93f, label = "scriptsFabPress")
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
                    )
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(
                        width = 0.95.dp,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.14f))
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = fabInteraction,
                        indication = LocalIndication.current,
                        onClick = { openNew() }
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.scripts_add),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = dockPadding + 98.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .glass(
                                RoundedCornerShape(15.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                elevation = 4.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.scripts_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.scripts_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HeaderBubbleAction(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.scripts_templates),
                        onClick = { templatesOpen = true }
                    )
                    Spacer(Modifier.width(6.dp))
                    HeaderBubbleAction(
                        icon = Icons.Rounded.ImportExport,
                        contentDescription = stringResource(R.string.scripts_backup_title),
                        onClick = { backupOpen = true }
                    )
                    Spacer(Modifier.width(6.dp))
                    HeaderBubbleAction(
                        icon = if (compactMode) Icons.Rounded.ViewAgenda else Icons.Rounded.ViewStream,
                        contentDescription = stringResource(R.string.scripts_toggle_view),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            compactMode = !compactMode
                        }
                    )
                }
            }

            item(key = "catalog_banner") {
                val bannerInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosPressScale(bannerInteraction, pressedScale = 0.975f, label = "catalogBanner")
                        .glass(
                            RoundedCornerShape(22.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            elevation = 4.dp
                        )
                        .clickable(
                            interactionSource = bannerInteraction,
                            indication = LocalIndication.current,
                            onClick = onOpenCatalog
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.catalog_banner_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.catalog_banner_sub),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (scripts.isNotEmpty()) {
                item(key = "stats") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScriptStatPill(
                            label = stringResource(R.string.scripts_stat_total),
                            value = scripts.size.toString(),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        ScriptStatPill(
                            label = stringResource(R.string.scripts_stat_pinned),
                            value = pinnedCount.toString(),
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        ScriptStatPill(
                            label = stringResource(R.string.scripts_stat_lines),
                            value = totalLines.toString(),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        ScriptStatPill(
                            label = stringResource(R.string.scripts_stat_copies),
                            value = totalCopies.toString(),
                            color = LocalThemeSpec.current.statusUpdated,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "search") {
                ScriptSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    onSubmit = { focusManager.clearFocus() }
                )
            }

            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickChip(
                            label = stringResource(R.string.filter_all),
                            selected = !filterPinnedOnly && selectedCategory == null,
                            onClick = {
                                filterPinnedOnly = false
                                selectedCategoryName = null
                            }
                        )
                        QuickChip(
                            label = if (pinnedCount > 0) {
                                "${stringResource(R.string.scripts_filter_pinned)} · $pinnedCount"
                            } else {
                                stringResource(R.string.scripts_filter_pinned)
                            },
                            selected = filterPinnedOnly,
                            onClick = { filterPinnedOnly = !filterPinnedOnly },
                            icon = Icons.Rounded.PushPin
                        )
                        ScriptCategory.entries.forEach { cat ->
                            val count = scripts.count { it.category == cat }
                            QuickChip(
                                label = if (count > 0) {
                                    "${stringResource(cat.labelRes())} · $count"
                                } else {
                                    stringResource(cat.labelRes())
                                },
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategoryName = if (selectedCategory == cat) null else cat.key
                                },
                                icon = cat.icon()
                            )
                        }
                    }

                    if (scripts.size > 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            ScriptSort.entries.forEach { option ->
                                val active = option == sortMode
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = 0.75.dp,
                                            color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            sortModeName = option.name
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = stringResource(option.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "${filtered.size}/${scripts.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (scripts.isEmpty()) {
                item(key = "empty") {
                    ScriptsEmptyState(
                        title = stringResource(R.string.scripts_empty_title),
                        message = stringResource(R.string.scripts_empty_message),
                        onCreate = { openNew() },
                        onTemplates = { templatesOpen = true },
                        onImport = { backupOpen = true },
                        onCatalog = onOpenCatalog
                    )
                }
            } else if (filtered.isEmpty()) {
                item(key = "no_results") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.scripts_nothing_found),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.scripts_search_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                query = ""
                                filterPinnedOnly = false
                                selectedCategoryName = null
                            },
                            shape = CircleShape
                        ) {
                            Text(stringResource(R.string.clear_filters))
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { script ->
                    ScriptCard(
                        script = script,
                        compact = compactMode,
                        modifier = Modifier.animateItem(
                            fadeInSpec = if (reduceMotion) snap() else tween(220, easing = IosMotion.Decelerate),
                            placementSpec = if (reduceMotion) snap() else IosMotion.smoothSpring(),
                            fadeOutSpec = if (reduceMotion) snap() else tween(160, easing = IosMotion.Smooth)
                        ),
                        onView = {
                            focusManager.clearFocus()
                            viewerScript = script
                        },
                        onEdit = {
                            focusManager.clearFocus()
                            editingScript = script
                            editorOpen = true
                        },
                        onTogglePin = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePin(script.id)
                        },
                        onDuplicate = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDuplicate(script.id)
                            notify(resources.getString(R.string.scripts_duplicated))
                        },
                        onCopy = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            copyToClipboard(context, "script", script.code)
                            onCopyTracked(script.id)
                            notify(resources.getString(R.string.scripts_copied))
                        },
                        onShare = {
                            shareText(context, script.code, script.title)
                        },
                        onDelete = { deleteTarget = script }
                    )
                }
            }
        }
    }

    viewerScript?.let { active ->
        val latest = scripts.firstOrNull { it.id == active.id } ?: active
        ScriptViewerSheet(
            script = latest,
            onDismiss = { viewerScript = null },
            onCopy = {
                copyToClipboard(context, "script", latest.code)
                onCopyTracked(latest.id)
                notify(resources.getString(R.string.scripts_copied))
            },
            onShare = { shareText(context, latest.code, latest.title) },
            onTogglePin = { onTogglePin(latest.id) },
            onDuplicate = {
                onDuplicate(latest.id)
                notify(resources.getString(R.string.scripts_duplicated))
            },
            onEdit = {
                viewerScript = null
                editingScript = latest
                editorOpen = true
            }
        )
    }

    if (editorOpen) {
        ScriptEditorSheet(
            script = editingScript,
            onDismiss = {
                editorOpen = false
                focusManager.clearFocus()
            },
            onOpenTemplates = {
                editorOpen = false
                templatesOpen = true
            },
            onSave = { title, code, note, category, tags, pinned, gameName ->
                onSave(editingScript?.id, title, code, note, category, tags, pinned, gameName)
                editorOpen = false
                focusManager.clearFocus()
                notify(resources.getString(R.string.scripts_saved))
            }
        )
    }

    if (templatesOpen) {
        ScriptTemplatesSheet(
            onDismiss = { templatesOpen = false },
            onAdd = { template ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddTemplate(template)
                templatesOpen = false
                notify(resources.getString(R.string.scripts_template_added, template.title))
            }
        )
    }

    if (backupOpen) {
        ScriptBackupSheet(
            scripts = scripts,
            onDismiss = { backupOpen = false },
            onExport = {
                val json = SavedScriptsStore.exportBackupJson(scripts)
                copyToClipboard(context, "weao_scripts_backup", json)
                notify(resources.getString(R.string.scripts_backup_copied, scripts.size))
            },
            onImport = { raw ->
                val count = onImportBackup(raw)
                if (count > 0) {
                    backupOpen = false
                    notify(resources.getString(R.string.scripts_backup_imported, count))
                } else {
                    notify(resources.getString(R.string.scripts_backup_invalid))
                }
            }
        )
    }

    deleteTarget?.let { script ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = weaoSheetContainerColor(),
            title = { Text(stringResource(R.string.scripts_delete_title)) },
            text = { Text(stringResource(R.string.scripts_delete_message, script.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(script.id)
                        deleteTarget = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.scripts_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.scripts_cancel))
                }
            }
        )
    }
}

@Composable
private fun HeaderBubbleAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(38.dp)
            .iosPressScale(interaction, pressedScale = 0.90f, label = "scriptHeaderBtn")
            .glass(elevation = 3.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ScriptStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .glass(RoundedCornerShape(18.dp), tint = color.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ScriptSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val state = rememberTextFieldState(query)
    LaunchedEffect(query) {
        if (query != state.text.toString()) state.setTextAndPlaceCursorAtEnd(query)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != query) onQueryChange(text)
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .glass(elevation = 4.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            state = state,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { onSubmit() },
            modifier = Modifier.weight(1f),
            decorator = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.scripts_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ScriptCard(
    script: SavedScript,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val spec = LocalThemeSpec.current
    val reduceMotion = LocalReduceMotion.current
    val relative = WeaoDates.relativeLower(script.updatedAt)
    val interaction = remember { MutableInteractionSource() }
    var expanded by rememberSaveable(script.id) { mutableStateOf(false) }
    var justCopied by remember(script.id) { mutableStateOf(false) }
    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1300)
            justCopied = false
        }
    }
    val categoryColor = script.category.color()
    val previewLines = if (expanded) 18 else if (compact) 2 else 5
    val pinTint by animateColorAsState(
        targetValue = if (script.pinned) spec.statusKey else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reduceMotion) snap() else tween(180),
        label = "scriptPinColor"
    )
    val cardTint by animateColorAsState(
        targetValue = if (script.pinned) spec.statusKey.copy(alpha = 0.08f) else Color.Transparent,
        animationSpec = if (reduceMotion) snap() else tween(220),
        label = "scriptCardTint"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .iosPressScale(interaction, pressedScale = 0.978f, label = "scriptCardPress")
            .animateContentSize(if (reduceMotion) snap() else IosMotion.smoothSpring())
            .glass(MaterialTheme.shapes.large, tint = cardTint, elevation = 4.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onView
            )
            .padding(14.dp)
    ) {
        // Header row: Category icon + Title + Meta + Pin
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(categoryColor.copy(alpha = 0.16f))
                    .border(0.7.dp, categoryColor.copy(alpha = 0.30f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = script.category.icon(),
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = script.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(script.category.labelRes()),
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryColor,
                        fontWeight = FontWeight.Medium
                    )
                    script.gameName?.let { game ->
                        Text(
                            text = "· $game",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "· ${script.lineCount} ln",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = stringResource(
                        if (script.pinned) R.string.scripts_unpin else R.string.scripts_pin
                    ),
                    tint = pinTint,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (!compact && !script.note.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = script.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!compact || expanded) {
            Spacer(Modifier.height(9.dp))
            LuaCodeBox(
                code = script.code,
                maxLines = previewLines,
                showLineNumbers = true,
                onClick = onView
            )
        }

        if (!compact && script.tags.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                script.tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Action row
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Primary one-tap Copy pill with morphing check icon
            val copyInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .iosPressScale(copyInteraction, pressedScale = 0.92f, label = "scriptCopyBtn")
                    .clip(CircleShape)
                    .background(
                        if (justCopied) spec.statusUpdated.copy(alpha = 0.20f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    )
                    .border(
                        0.75.dp,
                        if (justCopied) spec.statusUpdated.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                        CircleShape
                    )
                    .clickable(
                        interactionSource = copyInteraction,
                        indication = null
                    ) {
                        justCopied = true
                        onCopy()
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = justCopied,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(initialScale = 0.7f)) togetherWith
                            (fadeOut(tween(100)) + scaleOut(targetScale = 0.7f))
                    },
                    label = "scriptCopyMorph"
                ) { done ->
                    Icon(
                        imageVector = if (done) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (done) spec.statusUpdated else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (justCopied) stringResource(R.string.copied)
                    else stringResource(R.string.scripts_copy_short),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (justCopied) spec.statusUpdated else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.width(8.dp))
            Text(
                text = buildString {
                    if (relative != null) append(relative)
                    if (script.copyCount > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("${script.copyCount}×")
                    }
                },
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (script.lineCount > 2) {
                ScriptAction(
                    icon = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    description = stringResource(
                        if (expanded) R.string.scripts_collapse else R.string.scripts_expand
                    ),
                    onClick = { expanded = !expanded }
                )
            }
            ScriptAction(
                icon = Icons.Rounded.Edit,
                description = stringResource(R.string.scripts_edit),
                onClick = onEdit
            )
            ScriptAction(
                icon = Icons.Rounded.FileCopy,
                description = stringResource(R.string.scripts_duplicate),
                onClick = onDuplicate
            )
            ScriptAction(
                icon = Icons.Rounded.Share,
                description = stringResource(R.string.scripts_share),
                onClick = onShare
            )
            ScriptAction(
                icon = Icons.Rounded.DeleteOutline,
                description = stringResource(R.string.scripts_delete),
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete
            )
        }
    }
}

@Composable
internal fun LuaCodeBox(
    code: String,
    maxLines: Int,
    fontSizeSp: Float = 11.5f,
    showLineNumbers: Boolean = true,
    softWrap: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalThemeSpec.current
    val highlighted = remember(code, spec.luaPalette) { highlightLua(code, spec.luaPalette) }
    val lines = remember(code) { code.lines() }
    val shownCount = lines.size.coerceAtMost(maxLines)
    val gutterText = remember(shownCount) {
        (1..shownCount).joinToString("\n")
    }
    val boxBg = if (spec.isDark) {
        Color.Black.copy(alpha = 0.34f)
    } else {
        androidx.compose.ui.graphics.lerp(spec.colors.surfaceVariant, spec.colors.background, 0.30f)
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(boxBg)
            .border(
                width = if (spec.isDark) 0.7.dp else 1.dp,
                color = if (spec.isDark) Color.White.copy(alpha = 0.10f) else spec.colors.outlineVariant,
                shape = shape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (!softWrap) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        if (showLineNumbers) {
            Text(
                text = gutterText,
                fontFamily = FontFamily.Monospace,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.48f).sp,
                color = spec.luaPalette.gutter,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(end = 9.dp)
            )
            Box(
                Modifier
                    .width(0.7.dp)
                    .heightIn(min = (fontSizeSp * 1.48f * shownCount).dp)
                    .background(spec.luaPalette.gutter.copy(alpha = 0.25f))
            )
            Spacer(Modifier.width(9.dp))
        }
        Text(
            text = highlighted,
            fontFamily = FontFamily.Monospace,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.48f).sp,
            maxLines = maxLines,
            softWrap = softWrap,
            overflow = TextOverflow.Ellipsis,
            modifier = if (softWrap) Modifier.weight(1f) else Modifier
        )
    }
}

@Composable
private fun ScriptAction(
    icon: ImageVector,
    description: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .size(32.dp)
            .iosPressScale(interaction, pressedScale = 0.86f, label = "scriptActPress")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ScriptsEmptyState(
    title: String,
    message: String,
    onCreate: () -> Unit,
    onTemplates: () -> Unit,
    onImport: () -> Unit,
    onCatalog: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, bottom = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .glass(
                    RoundedCornerShape(24.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    elevation = 6.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(22.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onCatalog,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(stringResource(R.string.catalog_title))
            }
            OutlinedButton(
                onClick = onTemplates,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(stringResource(R.string.scripts_templates))
            }
            OutlinedButton(
                onClick = onCreate,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.scripts_new_title))
            }
        }
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onImport) {
            Icon(Icons.Rounded.ImportExport, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(stringResource(R.string.scripts_import_backup))
        }
    }
}

@Composable
private fun ScriptViewerSheet(
    script: SavedScript,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onEdit: () -> Unit
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var fontSizeSp by rememberSaveable { mutableFloatStateOf(12.5f) }
    var softWrap by rememberSaveable { mutableStateOf(true) }
    val spec = LocalThemeSpec.current
    val categoryColor = script.category.color()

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
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(categoryColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(script.category.icon(), null, tint = categoryColor, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = script.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(stringResource(script.category.labelRes()))
                            script.gameName?.let { append(" · $it") }
                            append(" · ${script.lineCount} ln · ${script.byteSize} B")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = if (script.pinned) spec.statusKey else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!script.note.isNullOrBlank()) {
                Text(
                    text = script.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Reader toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .glass()
                        .clickable { softWrap = !softWrap }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.AutoMirrored.Rounded.WrapText,
                            null,
                            tint = if (softWrap) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.scripts_wrap),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (softWrap) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                HeaderBubbleAction(
                    icon = Icons.Rounded.TextDecrease,
                    contentDescription = "Smaller code",
                    onClick = { fontSizeSp = (fontSizeSp - 1f).coerceAtLeast(9.5f) }
                )
                Text(
                    text = "${fontSizeSp.toInt()}sp",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HeaderBubbleAction(
                    icon = Icons.Rounded.TextIncrease,
                    contentDescription = "Larger code",
                    onClick = { fontSizeSp = (fontSizeSp + 1f).coerceAtMost(19f) }
                )
            }

            // Full scrollable syntax-highlighted code
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                LuaCodeBox(
                    code = script.code,
                    maxLines = Int.MAX_VALUE,
                    fontSizeSp = fontSizeSp,
                    showLineNumbers = true,
                    softWrap = softWrap
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCopy,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.scripts_copy_short))
                }
                OutlinedButton(onClick = onEdit, shape = CircleShape) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                }
                OutlinedButton(onClick = onDuplicate, shape = CircleShape) {
                    Icon(Icons.Rounded.FileCopy, null, modifier = Modifier.size(16.dp))
                }
                OutlinedButton(onClick = onShare, shape = CircleShape) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ScriptEditorSheet(
    script: SavedScript?,
    onDismiss: () -> Unit,
    onOpenTemplates: () -> Unit,
    onSave: (String, String, String?, ScriptCategory, List<String>, Boolean, String?) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val reduceMotion = LocalReduceMotion.current

    var title by remember(script?.id) { mutableStateOf(script?.title.orEmpty()) }
    var code by remember(script?.id) { mutableStateOf(script?.code.orEmpty()) }
    var note by remember(script?.id) { mutableStateOf(script?.note.orEmpty()) }
    var gameName by remember(script?.id) { mutableStateOf(script?.gameName.orEmpty()) }
    var tagsInput by remember(script?.id) { mutableStateOf(script?.tags?.joinToString(", ").orEmpty()) }
    var category by remember(script?.id) { mutableStateOf(script?.category ?: ScriptCategory.GENERAL) }
    var pinned by remember(script?.id) { mutableStateOf(script?.pinned ?: false) }
    var previewTab by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    val parsedTags = remember(tagsInput) { SavedScriptsStore.normalizeTags(tagsInput) }
    val canSave = title.isNotBlank() && code.isNotBlank()
    val hasChanges = title != script?.title.orEmpty() ||
        code != script?.code.orEmpty() ||
        note != script?.note.orEmpty() ||
        gameName != script?.gameName.orEmpty() ||
        category != (script?.category ?: ScriptCategory.GENERAL) ||
        pinned != (script?.pinned ?: false)

    val lineCount = if (code.isEmpty()) 0 else code.count { it == '\n' } + 1

    fun attemptDismiss() {
        if (hasChanges) showDiscard = true else onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = ::attemptDismiss,
        sheetState = sheetState,
        shape = WeaoSheetShape,
        containerColor = weaoSheetContainerColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = weaoSheetScrimColor()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .imePadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        if (script == null) R.string.scripts_new_title
                        else R.string.scripts_edit_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (script == null) {
                    TextButton(onClick = onOpenTemplates) {
                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.scripts_templates))
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.scripts_field_title)) },
                shape = RoundedCornerShape(18.dp)
            )

            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScriptCategory.entries.forEach { option ->
                    QuickChip(
                        label = stringResource(option.labelRes()),
                        selected = category == option,
                        onClick = { category = option },
                        icon = option.icon()
                    )
                }
            }

            // Edit / Live Syntax Preview segmented liquid glass pill
            Box(Modifier.fillMaxWidth().glass(CircleShape)) {
                BoxWithConstraints(Modifier.fillMaxWidth().padding(4.dp)) {
                    val segW = maxWidth / 2
                    val offset by animateDpAsState(
                        targetValue = if (previewTab) segW else 0.dp,
                        animationSpec = if (reduceMotion) snap() else IosMotion.snappySpring(),
                        label = "editorModePill"
                    )
                    Box(
                        Modifier
                            .offset(x = offset)
                            .width(segW)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                            .border(
                                0.8.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                CircleShape
                            )
                    )
                    Row(Modifier.fillMaxWidth()) {
                        listOf(
                            false to R.string.scripts_mode_edit,
                            true to R.string.scripts_mode_preview
                        ).forEach { (isPrev, labelRes) ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clickable(interactionSource = null, indication = null) {
                                        previewTab = isPrev
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (previewTab == isPrev) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (previewTab == isPrev) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Quick snippet toolbar
            if (!previewTab) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EditorInsertChip(label = stringResource(R.string.scripts_paste), icon = Icons.Rounded.ContentPaste) {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        val pasted = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)?.coerceToText(context)?.toString()
                        if (!pasted.isNullOrBlank()) code = pasted
                    }
                    EditorInsertChip("local") { code += if (code.endsWith("\n") || code.isEmpty()) "local " else "\nlocal " }
                    EditorInsertChip("function()") { code += "\nlocal function name()\n    \nend" }
                    EditorInsertChip("pcall") { code += "\nlocal ok, err = pcall(function()\n    \nend)" }
                    EditorInsertChip("task.wait()") { code += "task.wait(1)" }
                    EditorInsertChip(stringResource(R.string.scripts_clear_code)) { code = "" }
                }
            }

            AnimatedContent(
                targetState = previewTab,
                transitionSpec = {
                    if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                    else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                },
                label = "editorPreviewSwitch"
            ) { showPreview ->
                if (showPreview) {
                    LuaCodeBox(
                        code = code.ifBlank { "-- Empty script" },
                        maxLines = 18,
                        fontSizeSp = 12f,
                        showLineNumbers = true,
                        modifier = Modifier.heightIn(min = 190.dp)
                    )
                } else {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 190.dp),
                        label = { Text(stringResource(R.string.scripts_field_code)) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        ),
                        shape = RoundedCornerShape(18.dp),
                        minLines = 7,
                        maxLines = 15,
                        supportingText = {
                            Text(
                                "$lineCount ln · ${code.length} chars",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = gameName,
                    onValueChange = { gameName = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Gamepad, null, modifier = Modifier.size(17.dp)) },
                    label = { Text(stringResource(R.string.scripts_field_game)) },
                    shape = RoundedCornerShape(18.dp)
                )
            }

            OutlinedTextField(
                value = tagsInput,
                onValueChange = { tagsInput = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Tag, null, modifier = Modifier.size(17.dp)) },
                label = { Text(stringResource(R.string.scripts_field_tags)) },
                shape = RoundedCornerShape(18.dp)
            )
            AnimatedVisibility(
                visible = parsedTags.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    parsedTags.forEach { tag ->
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text("#$tag", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.scripts_field_note)) },
                shape = RoundedCornerShape(18.dp),
                minLines = 2,
                maxLines = 4
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PushPin, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.scripts_pin_top),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                WeaoSwitch(checked = pinned, onCheckedChange = { pinned = it })
            }
            }

            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = ::attemptDismiss) {
                    Text(stringResource(R.string.scripts_cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            title,
                            code,
                            note.takeIf { it.isNotBlank() },
                            category,
                            parsedTags,
                            pinned,
                            gameName.takeIf { it.isNotBlank() }
                        )
                    },
                    enabled = canSave,
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.scripts_save))
                }
            }
        }
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            containerColor = weaoSheetContainerColor(),
            title = { Text(stringResource(R.string.scripts_discard_title)) },
            text = { Text(stringResource(R.string.scripts_discard_message)) },
            confirmButton = {
                TextButton(onClick = { showDiscard = false; onDismiss() }) {
                    Text(stringResource(R.string.scripts_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscard = false }) {
                    Text(stringResource(R.string.scripts_keep_editing))
                }
            }
        )
    }
}

@Composable
private fun EditorInsertChip(
    label: String,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .iosPressScale(interaction, pressedScale = 0.92f, label = "insertChip")
            .glass()
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontFamily = if (icon == null) FontFamily.Monospace else FontFamily.Default,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ScriptTemplatesSheet(
    onDismiss: () -> Unit,
    onAdd: (ScriptTemplate) -> Unit
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = WeaoSheetShape,
        containerColor = weaoSheetContainerColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = weaoSheetScrimColor()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hdr") {
                Column {
                    Text(
                        text = stringResource(R.string.scripts_templates),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.scripts_templates_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(BuiltInScriptTemplates, key = { it.id }) { template ->
                val catColor = template.category.color()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(MaterialTheme.shapes.large)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(catColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(template.category.icon(), null, tint = catColor, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                template.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                template.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                    LuaCodeBox(code = template.code, maxLines = 4, fontSizeSp = 10.5f, showLineNumbers = false)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = template.tags.joinToString(" ") { "#$it" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Button(
                            onClick = { onAdd(template) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.scripts_use_template), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScriptBackupSheet(
    scripts: List<SavedScript>,
    onDismiss: () -> Unit,
    onExport: () -> Unit,
    onImport: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var importText by remember { mutableStateOf("") }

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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(R.string.scripts_backup_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                stringResource(R.string.scripts_backup_sub),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onExport,
                enabled = scripts.isNotEmpty(),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.DataObject, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(stringResource(R.string.scripts_export_backup, scripts.size))
            }

            OutlinedTextField(
                value = importText,
                onValueChange = { importText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                label = { Text(stringResource(R.string.scripts_backup_json_hint)) },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                shape = RoundedCornerShape(18.dp),
                maxLines = 8
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        val pasted = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)?.coerceToText(context)?.toString()
                        if (!pasted.isNullOrBlank()) importText = pasted
                    },
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.ContentPaste, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.scripts_paste))
                }
                Button(
                    onClick = { onImport(importText) },
                    enabled = importText.isNotBlank(),
                    shape = CircleShape,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors()
                ) {
                    Text(stringResource(R.string.scripts_import_backup))
                }
            }
        }
    }
}

private fun ScriptCategory.labelRes(): Int = when (this) {
    ScriptCategory.GENERAL -> R.string.scripts_cat_general
    ScriptCategory.UTILITY -> R.string.scripts_cat_utility
    ScriptCategory.VISUALS -> R.string.scripts_cat_visuals
    ScriptCategory.MOVEMENT -> R.string.scripts_cat_movement
    ScriptCategory.HUB -> R.string.scripts_cat_hub
    ScriptCategory.SNIPPET -> R.string.scripts_cat_snippet
}

private fun ScriptCategory.icon(): ImageVector = when (this) {
    ScriptCategory.GENERAL -> Icons.Rounded.Code
    ScriptCategory.UTILITY -> Icons.Rounded.Build
    ScriptCategory.VISUALS -> Icons.Rounded.Palette
    ScriptCategory.MOVEMENT -> Icons.AutoMirrored.Rounded.DirectionsRun
    ScriptCategory.HUB -> Icons.Rounded.Hub
    ScriptCategory.SNIPPET -> Icons.Rounded.OpenInFull
}

@Composable
private fun ScriptCategory.color(): Color = when (this) {
    ScriptCategory.GENERAL -> MaterialTheme.colorScheme.primary
    ScriptCategory.UTILITY -> MaterialTheme.colorScheme.secondary
    ScriptCategory.VISUALS -> MaterialTheme.colorScheme.tertiary
    ScriptCategory.MOVEMENT -> LocalThemeSpec.current.statusUpdated
    ScriptCategory.HUB -> LocalThemeSpec.current.statusKey
    ScriptCategory.SNIPPET -> MaterialTheme.colorScheme.primary
}
