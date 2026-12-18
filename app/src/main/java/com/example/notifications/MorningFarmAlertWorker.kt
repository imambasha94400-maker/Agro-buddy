package com.example.notifications

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.SmartFarmDatabase
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val TAG = "MorningFarmAlertWorker"
private const val UNIQUE_WORK_NAME = "agro_buddy_morning_farm_alerts"
private const val DAY_MS = 24L * 60L * 60L * 1000L

class MorningFarmAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val prefs = FarmAlertPreferencesRepository(applicationContext).getCurrentSettings()
            if (!prefs.morningAlertsEnabled) {
                return Result.success()
            }
            if (!FarmNotificationHelper.hasNotificationPermission(applicationContext)) {
                Log.i(TAG, "Notification permission missing; skipping scheduled morning alert")
                return Result.success()
            }

            val dao = SmartFarmDatabase.getInstance(applicationContext).smartFarmDao()
            val now = System.currentTimeMillis()

            val activeSchemes = dao.observeSchemeReminders().first().filter { !it.isCompleted }
            val dueSchemes = activeSchemes.filter { it.remindAtEpochMs <= now + 3L * DAY_MS }

            val cropPlans = dao.observeCropPlans().first()
            val pendingStagesCount = cropPlans.sumOf { plan ->
                (6 - plan.completedStages.size).coerceAtLeast(0)
            }

            val livestockDue = dao.observeLivestock().first().filter {
                it.nextVaccineDueEpochMs <= now + 7L * DAY_MS
            }

            val lines = mutableListOf<String>()

            if (prefs.notifySchemes && activeSchemes.isNotEmpty()) {
                val targetList = dueSchemes.ifEmpty { activeSchemes }
                val firstScheme = targetList.first()
                lines += "Scheme (${targetList.size}): ${firstScheme.schemeName} — ${firstScheme.releaseWindowLabel}"
            }

            if (prefs.notifyCropTasks && cropPlans.isNotEmpty()) {
                val leadCrop = cropPlans.first()
                lines += "Crop Calendar: ${leadCrop.cropName} (${leadCrop.plotName}) • $pendingStagesCount stage tasks open"
            }

            if (prefs.notifyLivestock && livestockDue.isNotEmpty()) {
                val firstAnimal = livestockDue.first()
                lines += "Livestock Vaccine Due: ${firstAnimal.tagName} (${firstAnimal.animalType})"
            }

            if (prefs.notifySprayWindow) {
                lines += "Morning Spray Window: Best time 6:00–9:30 AM before wind picks up."
            }

            if (lines.isNotEmpty()) {
                val title = if (dueSchemes.isNotEmpty() && prefs.notifySchemes) {
                    "Kisan Scheme & Morning Farm Alert"
                } else {
                    "Agro Buddy Morning Field Digest"
                }
                val channel = if (dueSchemes.isNotEmpty() && prefs.notifySchemes) {
                    FarmNotificationHelper.CHANNEL_SCHEMES
                } else {
                    FarmNotificationHelper.CHANNEL_MORNING_FARM
                }
                FarmNotificationHelper.postDigestNotification(
                    context = applicationContext,
                    channelId = channel,
                    notificationId = 7101,
                    title = title,
                    summaryLine = lines.first(),
                    expandedLines = lines
                )
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "MorningFarmAlertWorker failed", e)
            Result.retry()
        }
    }
}

object FarmAlertScheduler {

    fun syncSchedule(context: Context, settings: FarmAlertSettings) {
        FarmNotificationHelper.ensureChannels(context)
        val workManager = WorkManager.getInstance(context.applicationContext)

        if (!settings.morningAlertsEnabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val initialDelayMs = computeInitialDelayMs(settings.alertHour, settings.alertMinute)
        val request = PeriodicWorkRequestBuilder<MorningFarmAlertWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .addTag(UNIQUE_WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun computeInitialDelayMs(targetHour: Int, targetMinute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, targetHour.coerceIn(0, 23))
            set(Calendar.MINUTE, targetMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }
}
