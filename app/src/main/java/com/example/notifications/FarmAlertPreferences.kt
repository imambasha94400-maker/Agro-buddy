package com.example.notifications

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.farmAlertDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "agro_buddy_alert_prefs"
)

data class FarmAlertSettings(
    val morningAlertsEnabled: Boolean = true,
    val alertHour: Int = 7,
    val alertMinute: Int = 0,
    val notifySchemes: Boolean = true,
    val notifyCropTasks: Boolean = true,
    val notifyLivestock: Boolean = true,
    val notifySprayWindow: Boolean = true,
    val farmerName: String = "",
    val villageOrMandal: String = "",
    val farmAcresLabel: String = "2.5"
) {
    val formattedTimeLabel: String
        get() {
            val isPm = alertHour >= 12
            val hour12 = when {
                alertHour == 0 -> 12
                alertHour > 12 -> alertHour - 12
                else -> alertHour
            }
            val minStr = alertMinute.toString().padStart(2, '0')
            return "$hour12:$minStr ${if (isPm) "PM" else "AM"}"
        }
}

class FarmAlertPreferencesRepository(private val context: Context) {

    private object Keys {
        val MORNING_ENABLED = booleanPreferencesKey("morning_alerts_enabled")
        val ALERT_HOUR = intPreferencesKey("alert_hour")
        val ALERT_MINUTE = intPreferencesKey("alert_minute")
        val NOTIFY_SCHEMES = booleanPreferencesKey("notify_schemes")
        val NOTIFY_CROP_TASKS = booleanPreferencesKey("notify_crop_tasks")
        val NOTIFY_LIVESTOCK = booleanPreferencesKey("notify_livestock")
        val NOTIFY_SPRAY = booleanPreferencesKey("notify_spray_window")
        val FARMER_NAME = stringPreferencesKey("farmer_name")
        val VILLAGE_MANDAL = stringPreferencesKey("village_mandal")
        val FARM_ACRES = stringPreferencesKey("farm_acres")
    }

    val settingsFlow: Flow<FarmAlertSettings> = context.farmAlertDataStore.data.map { prefs ->
        FarmAlertSettings(
            morningAlertsEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
            alertHour = prefs[Keys.ALERT_HOUR] ?: 7,
            alertMinute = prefs[Keys.ALERT_MINUTE] ?: 0,
            notifySchemes = prefs[Keys.NOTIFY_SCHEMES] ?: true,
            notifyCropTasks = prefs[Keys.NOTIFY_CROP_TASKS] ?: true,
            notifyLivestock = prefs[Keys.NOTIFY_LIVESTOCK] ?: true,
            notifySprayWindow = prefs[Keys.NOTIFY_SPRAY] ?: true,
            farmerName = prefs[Keys.FARMER_NAME] ?: "",
            villageOrMandal = prefs[Keys.VILLAGE_MANDAL] ?: "",
            farmAcresLabel = prefs[Keys.FARM_ACRES] ?: "2.5"
        )
    }

    suspend fun getCurrentSettings(): FarmAlertSettings = settingsFlow.first()

    suspend fun updateAlertSettings(transform: (FarmAlertSettings) -> FarmAlertSettings) {
        context.farmAlertDataStore.edit { prefs ->
            val current = FarmAlertSettings(
                morningAlertsEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
                alertHour = prefs[Keys.ALERT_HOUR] ?: 7,
                alertMinute = prefs[Keys.ALERT_MINUTE] ?: 0,
                notifySchemes = prefs[Keys.NOTIFY_SCHEMES] ?: true,
                notifyCropTasks = prefs[Keys.NOTIFY_CROP_TASKS] ?: true,
                notifyLivestock = prefs[Keys.NOTIFY_LIVESTOCK] ?: true,
                notifySprayWindow = prefs[Keys.NOTIFY_SPRAY] ?: true,
                farmerName = prefs[Keys.FARMER_NAME] ?: "",
                villageOrMandal = prefs[Keys.VILLAGE_MANDAL] ?: "",
                farmAcresLabel = prefs[Keys.FARM_ACRES] ?: "2.5"
            )
            val updated = transform(current)
            prefs[Keys.MORNING_ENABLED] = updated.morningAlertsEnabled
            prefs[Keys.ALERT_HOUR] = updated.alertHour
            prefs[Keys.ALERT_MINUTE] = updated.alertMinute
            prefs[Keys.NOTIFY_SCHEMES] = updated.notifySchemes
            prefs[Keys.NOTIFY_CROP_TASKS] = updated.notifyCropTasks
            prefs[Keys.NOTIFY_LIVESTOCK] = updated.notifyLivestock
            prefs[Keys.NOTIFY_SPRAY] = updated.notifySprayWindow
            prefs[Keys.FARMER_NAME] = updated.farmerName
            prefs[Keys.VILLAGE_MANDAL] = updated.villageOrMandal
            prefs[Keys.FARM_ACRES] = updated.farmAcresLabel
        }
    }
}
