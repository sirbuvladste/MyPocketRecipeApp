package com.vld.mypocketrecipe.util

/**
 * Sanitizes user-supplied text before it is written to the local database.
 *
 * Even though Room uses parameterized queries (which already prevent classic
 * SQL injection), this layer provides explicit defence-in-depth by:
 *   - Stripping null bytes (code point 0x00) that can confuse parsers
 *   - Neutralising SQL comment sequences (-- and block comments)
 *   - Removing HTML / XML tags to prevent stored-XSS if content is ever
 *     rendered in a WebView or exported
 *   - Enforcing hard length limits so the database is never flooded with
 *     arbitrarily large input
 */
object InputSanitizer {

    private const val MAX_TITLE_LENGTH = 150
    private const val MAX_FIELD_LENGTH = 5_000

    /** Sanitize a single-line field such as a recipe title. */
    fun sanitizeTitle(input: String): String = sanitize(input, MAX_TITLE_LENGTH)

    /** Sanitize a multi-line field such as ingredients or instructions. */
    fun sanitizeMultiline(input: String): String = sanitize(input, MAX_FIELD_LENGTH)

    private fun sanitize(input: String, maxLength: Int): String = input
        .trim()
        .filter { it.code != 0 }              // remove null bytes (0x00)
        .replace(Regex("--+"), "-")            // neutralise SQL line-comment (--)
        .replace(                              // remove SQL block comments /* ... */
            Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), ""
        )
        .replace(Regex("<[^>]*>"), "")         // strip HTML / XML tags
        .take(maxLength)
}
