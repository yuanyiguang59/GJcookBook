package com.example.gjcookbook.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.gjcookbook.data.model.CookTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class CookTimerController private constructor(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _timers = MutableStateFlow<List<CookTimer>>(emptyList())
    val timers: StateFlow<List<CookTimer>> = _timers.asStateFlow()
    private val _now = MutableStateFlow(System.currentTimeMillis())
    val now: StateFlow<Long> = _now.asStateFlow()
    private var ticker: Job? = null

    init {
        TimerNotifier.ensureChannel(appContext)
        ensureTicker()
    }

    fun start(
        label: String,
        durationMs: Long,
    ): CookTimer {
        val id = UUID.randomUUID().toString()
        val endsAt = System.currentTimeMillis() + durationMs
        val timer = CookTimer(
            id = id,
            label = label,
            durationMs = durationMs,
            endsAtEpochMs = endsAt,
        )
        _timers.update { it + timer }
        scheduleAlarm(timer)
        ensureTicker()
        return timer
    }

    fun cancel(id: String) {
        cancelAlarm(id)
        _timers.update { list -> list.filterNot { it.id == id } }
    }

    fun onAlarmFired(id: String) {
        complete(id)
    }

    private fun complete(id: String) {
        var label: String? = null
        _timers.update { list ->
            val found = list.find { it.id == id }
            if (found != null) label = found.label
            list.filterNot { it.id == id }
        }
        if (label != null) {
            cancelAlarm(id)
            TimerNotifier.notifyFinished(appContext, id, label!!)
        }
    }

    private fun ensureTicker() {
        if (ticker?.isActive == true) return
        ticker = scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _now.value = now
                _timers.value
                    .filter { it.endsAtEpochMs <= now }
                    .forEach { complete(it.id) }
                if (_timers.value.isEmpty()) break
                delay(1_000)
            }
            ticker = null
        }
    }

    private fun scheduleAlarm(timer: CookTimer) {
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(appContext, TimerAlarmReceiver::class.java).apply {
            putExtra(TimerAlarmReceiver.EXTRA_TIMER_ID, timer.id)
            putExtra(TimerAlarmReceiver.EXTRA_TIMER_LABEL, timer.label)
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            timer.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = timer.endsAtEpochMs
        when {
            canScheduleExact(alarmManager) -> {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            }
            else -> {
                @Suppress("DEPRECATION")
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        }
    }

    private fun canScheduleExact(alarmManager: AlarmManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun cancelAlarm(id: String) {
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(appContext, TimerAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            appContext,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
    }

    companion object {
        @Volatile
        private var instance: CookTimerController? = null

        fun get(context: Context): CookTimerController {
            return instance ?: synchronized(this) {
                instance ?: CookTimerController(context.applicationContext).also { instance = it }
            }
        }
    }
}
