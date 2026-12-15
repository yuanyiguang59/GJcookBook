package com.example.gjcookbook.ui.timer

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gjcookbook.R
import com.example.gjcookbook.timer.CookTimerController
import kotlin.math.max

@Composable
fun StartTimerDialog(
    title: String,
    defaultMinutes: Int,
    onDismiss: () -> Unit,
    onStarted: () -> Unit = {},
) {
    val context = LocalContext.current
    var minutesText by remember(defaultMinutes) {
        mutableStateOf(defaultMinutes.coerceAtLeast(0).toString())
    }
    var secondsText by remember { mutableStateOf("0") }
    var permissionHint by remember { mutableStateOf<String?>(null) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            permissionHint = context.getString(R.string.timer_permission_rationale)
        }
        startTimerInternal(
            context = context,
            label = title,
            minutesText = minutesText,
            secondsText = secondsText,
            onStarted = onStarted,
            onDismiss = onDismiss,
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter(Char::isDigit).take(3) },
                        label = { Text(stringResource(R.string.timer_minutes)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = secondsText,
                        onValueChange = { secondsText = it.filter(Char::isDigit).take(2) },
                        label = { Text(stringResource(R.string.timer_seconds)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                permissionHint?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val alarmManager = context.getSystemService(AlarmManager::class.java)
                    if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                        TextButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }
                            },
                        ) {
                            Text(stringResource(R.string.timer_exact_alarm_rationale))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val needsNotificationPermission =
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) != PackageManager.PERMISSION_GRANTED
                    if (needsNotificationPermission) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        startTimerInternal(
                            context = context,
                            label = title,
                            minutesText = minutesText,
                            secondsText = secondsText,
                            onStarted = onStarted,
                            onDismiss = onDismiss,
                        )
                    }
                },
            ) {
                Text(stringResource(R.string.timer_start))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

private fun startTimerInternal(
    context: Context,
    label: String,
    minutesText: String,
    secondsText: String,
    onStarted: () -> Unit,
    onDismiss: () -> Unit,
) {
    val minutes = minutesText.toIntOrNull() ?: 0
    val seconds = secondsText.toIntOrNull() ?: 0
    val durationMs = max(1_000L, minutes * 60_000L + seconds * 1_000L)
    CookTimerController.get(context).start(label = label, durationMs = durationMs)
    onStarted()
    onDismiss()
}

@Composable
fun ActiveTimersPanel(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val controller = remember { CookTimerController.get(context) }
    val timers by controller.timers.collectAsStateWithLifecycle()
    val now by controller.now.collectAsStateWithLifecycle()
    if (timers.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.timer_title),
            style = MaterialTheme.typography.titleMedium,
        )
        timers.forEach { timer ->
            val remain = timer.remainingMs(now)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${timer.label}  ${formatRemain(remain)}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { controller.cancel(timer.id) }) {
                    Text(stringResource(R.string.timer_cancel))
                }
            }
        }
    }
}

private fun formatRemain(ms: Long): String {
    val totalSec = (ms / 1000).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}
