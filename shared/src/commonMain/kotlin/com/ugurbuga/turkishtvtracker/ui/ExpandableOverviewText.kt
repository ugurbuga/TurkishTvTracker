package com.ugurbuga.turkishtvtracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import org.jetbrains.compose.resources.stringResource
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.read_less
import turkishtvtracker.shared.generated.resources.read_more

@Composable
fun ExpandableOverviewText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 5
) {
    if (text.isBlank()) return

    var isExpanded by remember { mutableStateOf(false) }
    var isOverflowed by remember { mutableStateOf(false) }
    var cutText by remember(text) { mutableStateOf<String?>(null) }

    val readMoreText = stringResource(Res.string.read_more)
    val readLessText = stringResource(Res.string.read_less)
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)

    val interactionSource = remember { MutableInteractionSource() }

    val displayText = remember(isExpanded, isOverflowed, cutText, readMoreText, readLessText, primaryColor, textColor, text) {
        if (isExpanded) {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(text)
                    append(" ")
                }
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                    append(readLessText)
                }
            }
        } else if (isOverflowed && cutText != null) {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(cutText)
                    append("... ")
                }
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                    append(readMoreText)
                }
            }
        } else {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(text)
                }
            }
        }
    }

    Text(
        text = displayText,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = if (isExpanded) Int.MAX_VALUE else maxLines,
        overflow = TextOverflow.Clip,
        onTextLayout = { textLayoutResult ->
            if (!isExpanded && cutText == null) {
                if (textLayoutResult.hasVisualOverflow) {
                    isOverflowed = true
                    val lastLine = textLayoutResult.lineCount - 1
                    val visibleEnd = textLayoutResult.getLineEnd(lineIndex = lastLine, visibleEnd = true)
                    val buffer = readMoreText.length + 6
                    val cutIndex = maxOf(0, visibleEnd - buffer)
                    cutText = text.take(cutIndex).trimEnd()
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isOverflowed || isExpanded) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { isExpanded = !isExpanded }
                    )
                } else {
                    Modifier
                }
            )
    )
}
