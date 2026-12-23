package com.example.util

/**
 * Normalizes Arabic text for fast, forgiving, instant substring search.
 * Rules:
 * - Unifies hamzas/alif forms: أ، إ، آ، ٱ -> ا
 * - Unifies taa marbuta: ة -> ه
 * - Unifies alif maqsurah: ى -> ي
 * - Strips Arabic diacritics (tashkeel) and tatweel/kashida (ـ)
 * - Trims and collapses whitespace
 */
object ArabicTextNormalizer {
    private val tashkeelAndTatweelRegex =
        Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val whitespaceRegex = Regex("\\s+")

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val withoutMarks = tashkeelAndTatweelRegex.replace(input, "")
        val sb = StringBuilder(withoutMarks.length)
        for (ch in withoutMarks) {
            sb.append(
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                    'ة' -> 'ه'
                    'ى' -> 'ي'
                    else -> ch.lowercaseChar()
                }
            )
        }
        return whitespaceRegex.replace(sb.toString().trim(), " ")
    }
}
