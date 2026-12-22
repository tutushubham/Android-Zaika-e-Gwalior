package app.travelcompanion.design

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.withStyle

private val vietnameseStyle = SpanStyle(localeList = LocaleList("vi-VN"))

/** Marked as Vietnamese, so a screen reader uses that voice. */
fun vietnamese(text: String): AnnotatedString = buildAnnotatedString { withStyle(vietnameseStyle) { append(text) } }

/** [english], then [local] in the Vietnamese voice: what one screen reader target says. */
fun englishThenVietnamese(
    english: String,
    local: String?,
): AnnotatedString =
    buildAnnotatedString {
        append(english)
        if (!local.isNullOrBlank()) {
            append(", ")
            append(vietnamese(local))
        }
    }
