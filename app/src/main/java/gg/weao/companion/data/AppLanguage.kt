package gg.weao.companion.data

/**
 * A locale offered by the in-app language picker. The empty tag means that the
 * app should follow the system locale. Native names intentionally stay native
 * so every option is recognizable before the locale changes.
 */
data class AppLanguage(
    val tag: String,
    val nativeName: String
) {
    val isSystem: Boolean get() = tag.isEmpty()

    companion object {
        private val system = AppLanguage("", "")

        val options = listOf(
            system,
            AppLanguage("en", "English"),
            AppLanguage("ru", "Русский"),
            AppLanguage("es", "Español"),
            AppLanguage("pt", "Português"),
            AppLanguage("de", "Deutsch"),
            AppLanguage("fr", "Français"),
            AppLanguage("tr", "Türkçe"),
            AppLanguage("uk", "Українська")
        )

        fun fromTag(tag: String?): AppLanguage =
            options.firstOrNull { it.tag == tag.orEmpty() } ?: system
    }
}
