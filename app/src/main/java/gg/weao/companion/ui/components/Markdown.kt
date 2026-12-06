package gg.weao.companion.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.text.ClickableText
import gg.weao.companion.R
import gg.weao.companion.ui.theme.WEAOAmber
import androidx.compose.ui.res.stringResource

private val markdownRegex = Regex("""\*\*(.+?)\*\*|\[([^\]]+)]\(([^)]+)\)|\*(.+?)\*""")

@Suppress("DEPRECATION")
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    onLinkError: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    val linkColor = MaterialTheme.colorScheme.primary
    val bodyColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
    val lines = remember(text) {
        text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    }
    var expanded by rememberSaveable(text) { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "descriptionChevron"
    )
    val collapsedLimit = 14
    val visibleLines = remember(lines, expanded) {
        if (!expanded && lines.size > collapsedLimit) lines.take(collapsedLimit - 2) else lines
    }

    Column(
        modifier = modifier.animateContentSize(tween(250)),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        visibleLines.forEach { raw ->
            val line = raw.trim()
            when {
                line.isEmpty() -> Spacer(Modifier.height(2.dp))

                line.startsWith("!") -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = WEAOAmber,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        MarkdownLine(
                            text = line.removePrefix("!").trim(),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                            linkColor = linkColor,
                            onLink = { url ->
                                runCatching { uriHandler.openUri(url) }.onFailure { onLinkError() }
                            }
                        )
                    }
                }

                line.startsWith("* ") || line.startsWith("- ") -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        MarkdownLine(
                            text = line.drop(2),
                            color = bodyColor,
                            style = MaterialTheme.typography.bodyMedium,
                            linkColor = linkColor,
                            onLink = { url ->
                                runCatching { uriHandler.openUri(url) }.onFailure { onLinkError() }
                            }
                        )
                    }
                }

                line.startsWith("#") -> {
                    MarkdownLine(
                        text = line.trimStart('#').trim(),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        linkColor = linkColor,
                        onLink = { url ->
                            runCatching { uriHandler.openUri(url) }.onFailure { onLinkError() }
                        }
                    )
                }

                else -> {
                    MarkdownLine(
                        text = line,
                        color = bodyColor,
                        style = MaterialTheme.typography.bodyMedium,
                        linkColor = linkColor,
                        onLink = { url ->
                            runCatching { uriHandler.openUri(url) }.onFailure { onLinkError() }
                        }
                    )
                }
            }
        }

        if (lines.size > collapsedLimit) {
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(if (expanded) R.string.show_less else R.string.show_more),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(chevronRotation)
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MarkdownLine(
    text: String,
    color: Color,
    style: TextStyle,
    linkColor: Color,
    onLink: (String) -> Unit
) {
    val annotated = remember(text, color, linkColor) {
        buildMarkdown(text, color, linkColor)
    }
    ClickableText(
        text = annotated,
        style = style.copy(color = color),
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()
                ?.let { onLink(it.item) }
        }
    )
}

private fun buildMarkdown(text: String, color: Color, linkColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        for (match in markdownRegex.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val bold = match.groups[1]
            val linkText = match.groups[2]
            val linkUrl = match.groups[3]
            val italic = match.groups[4]
            when {
                bold != null -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = color)) {
                    append(bold.value)
                }

                linkText != null && linkUrl != null -> {
                    val start = length
                    withStyle(
                        SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(linkText.value)
                    }
                    addStringAnnotation(tag = "URL", annotation = linkUrl.value, start = start, end = length)
                }

                italic != null -> withStyle(
                    SpanStyle(fontStyle = FontStyle.Italic, color = color)
                ) {
                    append(italic.value)
                }

                else -> append(match.value)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
}
