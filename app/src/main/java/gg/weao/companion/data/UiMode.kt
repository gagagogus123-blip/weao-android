package gg.weao.companion.data

/** Simple mode is the default; advanced tools are opt-in. */
enum class UiMode {
    SIMPLE,
    FULL;

    companion object {
        fun fromKey(key: String?): UiMode =
            if (key == FULL.name) FULL else SIMPLE
    }
}
