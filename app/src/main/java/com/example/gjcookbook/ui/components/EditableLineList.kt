package com.example.gjcookbook.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun EditableLineList(
    lines: List<String>,
    onLinesChange: (List<String>) -> Unit,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
    focusIndex: Int? = null,
    onFocusConsumed: () -> Unit = {},
    onLineInserted: (Int) -> Unit = {},
) {
    val safeLines = lines.ifEmpty { listOf("") }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        safeLines.forEachIndexed { index, value ->
            val focusRequester = remember(index, safeLines.size) { FocusRequester() }
            LaunchedEffect(focusIndex, safeLines.size) {
                if (focusIndex == index) {
                    focusRequester.requestFocus()
                    onFocusConsumed()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { raw ->
                        val cleaned = raw.replace("\n", "").replace("\r", "")
                        val next = safeLines.toMutableList()
                        next[index] = cleaned
                        onLinesChange(next)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    singleLine = singleLine,
                    maxLines = if (singleLine) 1 else 4,
                    keyboardOptions = KeyboardOptions(
                        imeAction = if (index == safeLines.lastIndex) {
                            ImeAction.Done
                        } else {
                            ImeAction.Next
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                )
                IconButton(
                    onClick = {
                        val insertAt = index + 1
                        val next = safeLines.toMutableList()
                        next.add(insertAt, "")
                        onLinesChange(next)
                        onLineInserted(insertAt)
                    },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "新增一行",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                if (safeLines.size > 1) {
                    IconButton(
                        onClick = {
                            val next = safeLines.toMutableList()
                            next.removeAt(index)
                            onLinesChange(next.ifEmpty { listOf("") })
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RemoveCircleOutline,
                            contentDescription = "删除本行",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
