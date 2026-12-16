package gg.weao.companion.data

/** Text-only scale applied through Compose density, leaving dp layout intact. */
enum class AppTextSize(
    val key: String,
    val scale: Float
) {
    SMALL("small", 0.92f),
    DEFAULT("default", 1.00f),
    LARGE("large", 1.12f);

    companion object {
        fun fromKey(key: String?): AppTextSize =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
