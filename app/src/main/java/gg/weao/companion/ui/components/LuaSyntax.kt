package gg.weao.companion.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import gg.weao.companion.ui.theme.LuaPalette

private val LUA_KEYWORDS = setOf(
    "and", "break", "continue", "do", "else", "elseif", "end", "export",
    "false", "for", "function", "if", "in", "local", "nil", "not",
    "or", "repeat", "return", "then", "true", "type", "until", "while"
)

private val LUA_GLOBALS = setOf(
    "game", "workspace", "script", "Instance", "Vector2", "Vector3", "CFrame",
    "Color3", "UDim", "UDim2", "Enum", "TweenInfo", "task", "math", "string",
    "table", "pairs", "ipairs", "next", "pcall", "xpcall", "type", "typeof",
    "tostring", "tonumber", "print", "warn", "error", "assert", "require",
    "loadstring", "Players", "RunService", "TweenService", "UserInputService",
    "HttpService", "ReplicatedStorage", "StarterGui", "CoreGui", "LocalPlayer"
)

/**
 * Lightweight, zero-dependency Lua/Luau syntax highlighter harmonized with the active ThemeSpec.
 */
fun highlightLua(code: String, palette: LuaPalette): AnnotatedString = buildAnnotatedString {
    val len = code.length
    var i = 0
    while (i < len) {
        val ch = code[i]
        // Single-line and block comments: -- ... or --[[ ... ]]
        if (ch == '-' && i + 1 < len && code[i + 1] == '-') {
            val start = i
            if (i + 3 < len && code[i + 2] == '[' && code[i + 3] == '[') {
                val endIdx = code.indexOf("]]", i + 4)
                i = if (endIdx == -1) len else endIdx + 2
            } else {
                val nl = code.indexOf('\n', i + 2)
                i = if (nl == -1) len else nl
            }
            pushStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic))
            append(code.substring(start, i))
            pop()
            continue
        }
        // Long bracket string: [[ ... ]]
        if (ch == '[' && i + 1 < len && code[i + 1] == '[') {
            val start = i
            val endIdx = code.indexOf("]]", i + 2)
            i = if (endIdx == -1) len else endIdx + 2
            pushStyle(SpanStyle(color = palette.string))
            append(code.substring(start, i))
            pop()
            continue
        }
        // Quoted strings: "..." or '...'
        if (ch == '"' || ch == '\'') {
            val start = i
            val quote = ch
            i++
            while (i < len) {
                val c = code[i]
                if (c == '\\' && i + 1 < len) {
                    i += 2
                    continue
                }
                i++
                if (c == quote || c == '\n') break
            }
            pushStyle(SpanStyle(color = palette.string))
            append(code.substring(start, i))
            pop()
            continue
        }
        // Numbers: integers, floats, hex literals
        if (ch.isDigit()) {
            val start = i
            if (ch == '0' && i + 1 < len && (code[i + 1] == 'x' || code[i + 1] == 'X')) {
                i += 2
                while (i < len && code[i].isHexDigit()) i++
            } else {
                while (i < len && (code[i].isDigit() || code[i] == '.' || code[i] == '_')) i++
            }
            pushStyle(SpanStyle(color = palette.number))
            append(code.substring(start, i))
            pop()
            continue
        }
        // Identifiers, keywords, globals, and function calls
        if (ch.isLetter() || ch == '_') {
            val start = i
            while (i < len && (code[i].isLetterOrDigit() || code[i] == '_')) i++
            val word = code.substring(start, i)
            val prevChar = if (start > 0) code[start - 1] else ' '
            val isCall = i < len && code[i] == '('
            val style = when {
                word in LUA_KEYWORDS -> SpanStyle(color = palette.keyword, fontWeight = FontWeight.SemiBold)
                word in LUA_GLOBALS -> SpanStyle(color = palette.global)
                isCall || prevChar == ':' -> SpanStyle(color = palette.function)
                else -> SpanStyle(color = palette.plain)
            }
            pushStyle(style)
            append(word)
            pop()
            continue
        }
        // Plain punctuation / whitespace
        pushStyle(SpanStyle(color = palette.plain))
        append(ch)
        pop()
        i++
    }
}

private fun Char.isHexDigit(): Boolean =
    isDigit() || this in 'a'..'f' || this in 'A'..'F'
