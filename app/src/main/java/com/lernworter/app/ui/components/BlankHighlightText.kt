package com.lernworter.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle

/** Matches bracket blank: "[ ___ ]" */
private val BRACKET_BLANK_REGEX = Regex("\\[\\s*_+\\s*\\]")
/** Matches letter-hint blank: "___", "h___", "B_________e" */
private val LETTER_BLANK_REGEX = Regex("[A-Za-zÄÖÜäöüß]*_+[A-Za-zÄÖÜäöüß]*")

/**
 * Renders [text] with any "blank" segments (underscores, optionally with hints like "h___")
 * styled so it's clear the user should write only that word.
 */
@Composable
fun BlankHighlightText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium
) {
    if (text.none { it == '_' }) {
        Text(
            text = text,
            modifier = modifier,
            textAlign = textAlign,
            style = style
        )
        return
    }
    val highlightBackground = MaterialTheme.colorScheme.primaryContainer
    val highlightColor = MaterialTheme.colorScheme.onPrimaryContainer
    val blankStyle = SpanStyle(
        background = highlightBackground,
        color = highlightColor
    )
    val allRanges = mutableListOf<IntRange>()
    BRACKET_BLANK_REGEX.findAll(text).forEach { allRanges.add(it.range) }
    LETTER_BLANK_REGEX.findAll(text).forEach { allRanges.add(it.range) }
    allRanges.sortBy { it.first }
    val ranges = allRanges.fold(mutableListOf<IntRange>()) { acc, range ->
        if (acc.isEmpty()) {
            acc.add(range)
            acc
        } else {
            val last = acc.last()
            if (range.first <= last.last + 1) {
                acc[acc.lastIndex] = last.first..maxOf(last.last, range.last)
            } else {
                acc.add(range)
            }
            acc
        }
    }
    val annotated = buildAnnotatedString {
        var lastEnd = 0
        for (range in ranges) {
            append(text.substring(lastEnd, range.first))
            withStyle(blankStyle) {
                append(text.substring(range))
            }
            lastEnd = range.last + 1
        }
        if (lastEnd < text.length) append(text.substring(lastEnd))
    }
    Text(
        text = annotated,
        modifier = modifier,
        textAlign = textAlign,
        style = style
    )
}
