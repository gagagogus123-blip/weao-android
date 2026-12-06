package gg.weao.companion.data

import kotlin.math.pow
import kotlin.math.roundToInt

enum class RecommendationFactor {
    CAPABILITY,
    FRESHNESS,
    SAFETY,
    VALUE,
    FEATURES,
    CERTIFICATION
}

data class RecommendationPart(
    val factor: RecommendationFactor,
    val earned: Int,
    val max: Int
)

data class RecommendationBreakdown(
    val total: Int,
    val parts: List<RecommendationPart>
)

/**
 * Practical 0..100 recommendation score, broken into visible parts.
 *
 * Capability (UNC/sUNC) is the largest part, then freshness/detection,
 * convenience (free, no key) and finally feature bonuses. It intentionally
 * treats a key system and a detected build as friction/risk for an average user.
 */
fun recommendationBreakdown(exploit: Exploit): RecommendationBreakdown {
    if (exploit.kind == ExploitKind.EXTERNAL) {
        val freshness = if (exploit.updateStatus) 35 else -5
        val safety =
            (if (!exploit.detected) 30 else 0) +
                (if (!exploit.possibleBanwave) 5 else 0) +
                (if (!exploit.hasIssues) 5 else 0)
        val value =
            (if (!exploit.keysystem) 6 else 0) +
                (if (exploit.free) 9 else 0)
        val certification = if (exploit.certified) 10 else 0
        val parts = listOf(
            RecommendationPart(RecommendationFactor.FRESHNESS, freshness, 35),
            RecommendationPart(RecommendationFactor.SAFETY, safety, 40),
            RecommendationPart(RecommendationFactor.VALUE, value, 15),
            RecommendationPart(RecommendationFactor.CERTIFICATION, certification, 10)
        )
        return RecommendationBreakdown(
            total = parts.sumOf { it.earned }.coerceIn(0, 100),
            parts = parts
        )
    }

    val unc = exploit.uncPercentage?.coerceIn(0, 100)
        ?: if (exploit.uncStatus) 80 else 40
    val sunc = exploit.suncPercentage?.coerceIn(0, 100) ?: unc

    // Capability is still the largest part: a free exploit with sUNC 40 should
    // not automatically beat a paid one with sUNC 100.
    val capability = (unc * 0.30f + sunc * 0.13f).roundToInt().coerceIn(0, 43)
    // A stale build is a real risk, so it loses more than a fresh one gains.
    val freshness = if (exploit.updateStatus) 15 else -5
    val safety =
        (if (!exploit.detected) 10 else 0) +
            (if (!exploit.possibleBanwave) 3 else 0) +
            (if (!exploit.hasIssues) 2 else 0)
    // Value is the second biggest factor: free and no-key options should be
    // competitive even when their raw capability is slightly lower.
    val value =
        (if (exploit.free) 13 else 0) +
            (if (!exploit.keysystem) 6 else 0)
    val features = (
        (if (exploit.decompiler) 2f else 0f) +
            (if (exploit.multiInject) 1.5f else 0f) +
            (if (exploit.raknet) 1.5f else 0f) +
            (if (exploit.clientMods) 1f else 0f) +
            (if (exploit.certified) 2f else 0f)
        ).roundToInt().coerceIn(0, 8)

    val parts = listOf(
        RecommendationPart(RecommendationFactor.CAPABILITY, capability, 43),
        RecommendationPart(RecommendationFactor.FRESHNESS, freshness, 15),
        RecommendationPart(RecommendationFactor.SAFETY, safety, 15),
        RecommendationPart(RecommendationFactor.VALUE, value, 19),
        RecommendationPart(RecommendationFactor.FEATURES, features, 8)
    )
    return RecommendationBreakdown(
        total = parts.sumOf { it.earned }.coerceIn(0, 100),
        parts = parts
    )
}

fun recommendationScore(exploit: Exploit): Int = recommendationBreakdown(exploit).total

/**
 * A true ideal: the best realistic profile, not just the least bad option in a
 * weak category. Detection, stale builds and missing capability disqualify it.
 */
fun isIdealRecommendation(exploit: Exploit): Boolean {
    if (exploit.kind == ExploitKind.EXTERNAL) {
        return exploit.updateStatus &&
            !exploit.detected &&
            !exploit.possibleBanwave &&
            !exploit.hasIssues &&
            !exploit.keysystem &&
            exploit.certified
    }
    val unc = exploit.uncPercentage ?: if (exploit.uncStatus) 80 else 40
    val sunc = exploit.suncPercentage ?: unc
    return exploit.updateStatus &&
        !exploit.detected &&
        !exploit.possibleBanwave &&
        !exploit.hasIssues &&
        unc >= 95 &&
        sunc >= 95
}

/**
 * Highest raw score per section. Percentages are normalized inside a section
 * so a Windows user is not penalized by a stronger Mac-only exploit.
 */
fun bestRecommendationBySection(source: List<Exploit>): Map<ExploitSection, Int> {
    return source
        .groupBy { it.section }
        .mapValues { (_, items) -> items.maxOfOrNull { recommendationScore(it) } ?: 0 }
}

/**
 * Converts the absolute score into a display percentage relative to the best
 * exploit in the same section. The best pick is always 100% ("ideal"), and the
 * curve keeps the gap to weaker picks readable.
 */
fun normalizedRecommendationScore(rawScore: Int, bestRawScore: Int): Int {
    if (rawScore <= 0 || bestRawScore <= 0) return 0
    val ratio = (rawScore.toFloat() / bestRawScore).coerceIn(0f, 1f)
    return (ratio.pow(1.35f) * 100f).roundToInt().coerceIn(0, 100)
}

/**
 * Relative percentage with a quality floor: a weak category leader cannot
 * advertise a perfect 100%. At 80+ raw quality the leader gets the full scale;
 * below that the whole category is scaled down so the number stays honest.
 */
fun categoryRecommendationScore(rawScore: Int, bestRawScore: Int): Int {
    if (rawScore <= 0 || bestRawScore <= 0) return 0
    val relative = normalizedRecommendationScore(rawScore, bestRawScore)
    val quality = (bestRawScore / 80f).coerceIn(0f, 1f)
    return (relative * quality).roundToInt().coerceIn(0, 100)
}
