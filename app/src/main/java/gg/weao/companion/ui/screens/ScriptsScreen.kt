package gg.weao.companion.ui.screens

import android.content.ClipboardManager
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import gg.weao.companion.ui.components.WeaoSheetShape
import gg.weao.companion.ui.components.glass
import gg.weao.companion.ui.components.weaoSheetContainerColor
import gg.weao.companion.ui.components.weaoSheetScrimColor
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.iosPressScale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.weao.companion.R
import gg.weao.companion.data.SavedScript
import gg.weao.companion.util.WeaoDates
import gg.weao.companion.util.copyToClipboard
import gg.weao.companion.util.shareText
import kotlinx.coroutines.launch

@Composable
fun ScriptsScreen(
    dockPadding: androidx.compose.ui.unit.Dp,
    scripts: List<SavedScript>,
    onSave: (String?, String, String, String?) -> Unit,
    onDelete: (String) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val reduceMotion = LocalReduceMotion.current
    var query by rememberSaveable { mutableStateOf("") }
    var editorOpen by remember { mutableStateOf(false) }
    var editingScript by remember { mutableStateOf<SavedScript?>(null) }
    var deleteTarget by remember { mutableStateOf<SavedScript?>(null) }

    val filtered = remember(scripts, query) {
        val text = query.trim()
        if (text.isBlank()) {
            scripts
        } else {
            scripts.filter { script ->
                script.title.contains(text, ignoreCase = true) ||
                    script.code.contains(text, ignoreCase = true) ||
                    script.note?.contains(text, ignoreCase = true) == true
            }
        }
    }

    fun openNew() {
        focusManager.clearFocus()
        editingScript = null
        editorOpen = true
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                modifier = Modifier.padding(bottom = dockPadding),
                onClick = { openNew() },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text(stringResource(R.string.scripts_add)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = dockPadding + 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .glass(RoundedCornerShape(14.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(23.dp)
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .glass()
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.scripts_count, scripts.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item(key = "search") {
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
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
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
                            onClick = { query = "" },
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

            if (scripts.isEmpty()) {
                item(key = "empty") {
                    ScriptsEmptyState(
                        title = stringResource(R.string.scripts_empty_title),
                        message = stringResource(R.string.scripts_empty_message)
                    )
                }
            } else if (filtered.isEmpty()) {
                item(key = "no_results") {
                    ScriptsEmptyState(
                        title = stringResource(R.string.scripts_nothing_found),
                        message = stringResource(R.string.scripts_search_empty)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { script ->
                    ScriptCard(
                        script = script,
                        modifier = Modifier.animateItem(
                            fadeInSpec = if (reduceMotion) snap() else tween(220, easing = IosMotion.Decelerate),
                            placementSpec = if (reduceMotion) snap() else IosMotion.smoothSpring(),
                            fadeOutSpec = if (reduceMotion) snap() else tween(160, easing = IosMotion.Smooth)
                        ),
                        onOpen = {
                            focusManager.clearFocus()
                            editingScript = script
                            editorOpen = true
                        },
                        onCopy = {
                            copyToClipboard(context, "script", script.code)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    resources.getString(R.string.scripts_copied)
                                )
                            }
                        },
                        onShare = {
                            shareText(
                                context,
                                script.code,
                                script.title
                            )
                        },
                        onDelete = { deleteTarget = script }
                    )
                }
            }
        }
    }

    if (editorOpen) {
        ScriptEditorSheet(
            script = editingScript,
            onDismiss = {
                editorOpen = false
                focusManager.clearFocus()
            },
            onSave = { title, code, note ->
                onSave(editingScript?.id, title, code, note)
                editorOpen = false
                focusManager.clearFocus()
                scope.launch {
                    snackbarHostState.showSnackbar(
                        resources.getString(R.string.scripts_saved)
                    )
                }
            }
        )
    }

    deleteTarget?.let { script ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.scripts_delete_title)) },
            text = {
                Text(
                    text = stringResource(R.string.scripts_delete_message, script.title)
                )
            },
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
private fun ScriptCard(
    script: SavedScript,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val relative = WeaoDates.relativeLower(script.updatedAt)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .iosPressScale(interaction, pressedScale = 0.974f, label = "scriptCardPress")
            .glass(MaterialTheme.shapes.large, elevation = 4.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onOpen
            ),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = script.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    script.note?.let { note ->
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = onOpen,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.scripts_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            ) {
                Text(
                    text = script.code,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (relative != null) {
                        stringResource(R.string.scripts_updated, relative)
                    } else {
                        ""
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                ScriptAction(
                    icon = Icons.Rounded.ContentCopy,
                    description = stringResource(R.string.scripts_copy),
                    onClick = onCopy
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
}

@Composable
private fun ScriptAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun ScriptsEmptyState(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 56.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScriptEditorSheet(
    script: SavedScript?,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var title by remember(script?.id) { mutableStateOf(script?.title.orEmpty()) }
    var code by remember(script?.id) { mutableStateOf(script?.code.orEmpty()) }
    var note by remember(script?.id) { mutableStateOf(script?.note.orEmpty()) }
    val canSave = title.isNotBlank() && code.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = WeaoSheetShape,
        containerColor = weaoSheetContainerColor(),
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
                text = stringResource(
                    if (script == null) R.string.scripts_new_title
                    else R.string.scripts_edit_title
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.scripts_field_title)) },
                shape = RoundedCornerShape(19.dp)
            )
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp),
                label = { Text(stringResource(R.string.scripts_field_code)) },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                ),
                shape = RoundedCornerShape(19.dp),
                minLines = 8,
                maxLines = 16
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.scripts_field_note)) },
                shape = RoundedCornerShape(19.dp),
                minLines = 2,
                maxLines = 5
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        val pasted = clipboard
                            ?.primaryClip
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)
                            ?.coerceToText(context)
                            ?.toString()
                        if (!pasted.isNullOrBlank()) {
                            code = pasted
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.scripts_paste))
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.scripts_cancel))
                }
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = { onSave(title, code, note.takeIf { it.isNotBlank() }) },
                    enabled = canSave,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(stringResource(R.string.scripts_save))
                }
            }
        }
    }
}
