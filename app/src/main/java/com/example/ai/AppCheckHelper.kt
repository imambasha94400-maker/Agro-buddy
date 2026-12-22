package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import java.util.UUID

private const val TAG = "AppCheckInit"

// App Check contract keys defined by Firebase SDK and AI Studio runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

// App-local persistence for a user-supplied registered debug token on physical devices.
private const val OVERRIDE_PREFS_NAME = "agro_appcheck_override"
private const val OVERRIDE_TOKEN_KEY = "saved_debug_token"
private const val DEFAULT_PROJECT_ID = "gen-lang-client-0941826943"

data class AppCheckDiagnosticInfo(
    val isDebugBuild: Boolean,
    val projectId: String,
    val packageName: String,
    val firebaseAppId: String,
    val debugToken: String?,
    val hasCustomOverride: Boolean,
    val hasRecaptchaKey: Boolean
)

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val siteKey = resolveRecaptchaSiteKey(context)

        if (BuildConfig.DEBUG) {
            val intentToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
            val overrideToken = context
                .getSharedPreferences(OVERRIDE_PREFS_NAME, Context.MODE_PRIVATE)
                .getString(OVERRIDE_TOKEN_KEY, null)
                ?.trim()

            // Launch Intent extra (Streaming Emulator) always takes highest priority.
            val tokenToApply = when {
                !intentToken.isNullOrEmpty() -> intentToken
                !overrideToken.isNullOrEmpty() -> overrideToken
                else -> null
            }

            if (!tokenToApply.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // CRITICAL: synchronous commit() before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, tokenToApply)
                    .commit()
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed with configured debug secret.")
            } else if (!siteKey.isNullOrBlank()) {
                // On physical devices launched without an emulator Intent debug token,
                // use the provisioned reCAPTCHA Enterprise App Check provider automatically.
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for standalone device launch.")
            } else {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                val existing = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()
                if (existing.isNullOrEmpty()) {
                    val generated = UUID.randomUUID().toString()
                    prefs.edit()
                        .putString(DEBUG_SECRET_KEY, generated)
                        .commit()
                }
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.w(TAG, "DebugAppCheckProviderFactory installed without Intent extra or reCAPTCHA key.")
            }
        } else {
            if (!siteKey.isNullOrBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return runCatching { context.getString(resId).trim() }
        .getOrNull()
        ?.takeIf { it.isNotEmpty() }
}

fun isAppCheckRelatedError(message: String?): Boolean {
    val lower = message.orEmpty().lowercase()
    if ("api key" in lower || "gemini_api_key" in lower || "secrets panel" in lower) {
        return false
    }
    return "app check" in lower ||
        "appcheck" in lower ||
        "attestation" in lower ||
        Regex("\\b403\\b").containsMatchIn(lower)
}

fun readAppCheckDiagnostics(context: Context): AppCheckDiagnosticInfo {
    val app = runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        FirebaseApp.getInstance()
    }.getOrNull()

    val persistenceKey = app?.persistenceKey
    val debugToken = if (BuildConfig.DEBUG && !persistenceKey.isNullOrBlank()) {
        val prefs = context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        val existing = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotEmpty() }
        existing ?: UUID.randomUUID().toString().also { generated ->
            prefs.edit().putString(DEBUG_SECRET_KEY, generated).commit()
        }
    } else {
        null
    }

    val overrideToken = context
        .getSharedPreferences(OVERRIDE_PREFS_NAME, Context.MODE_PRIVATE)
        .getString(OVERRIDE_TOKEN_KEY, null)
        ?.trim()

    val hasRecaptchaKey = !resolveRecaptchaSiteKey(context).isNullOrBlank()

    return AppCheckDiagnosticInfo(
        isDebugBuild = BuildConfig.DEBUG,
        projectId = app?.options?.projectId ?: DEFAULT_PROJECT_ID,
        packageName = context.packageName,
        firebaseAppId = app?.options?.applicationId ?: "",
        debugToken = debugToken,
        hasCustomOverride = !overrideToken.isNullOrEmpty(),
        hasRecaptchaKey = hasRecaptchaKey
    )
}

fun saveCustomAppCheckDebugToken(context: Context, rawToken: String): Result<String> = runCatching {
    val cleaned = rawToken.trim()
    require(cleaned.length >= 12 && !cleaned.any { it.isWhitespace() }) {
        "Please paste a valid Firebase App Check debug token (UUID without spaces)."
    }

    if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context)
    }

    context.getSharedPreferences(OVERRIDE_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(OVERRIDE_TOKEN_KEY, cleaned)
        .commit()

    val persistenceKey = FirebaseApp.getInstance().persistenceKey
    context.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        .edit()
        .putString(DEBUG_SECRET_KEY, cleaned)
        .commit()

    if (BuildConfig.DEBUG) {
        val appCheck = FirebaseAppCheck.getInstance()
        appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        appCheck.getAppCheckToken(true)
    }
    cleaned
}

