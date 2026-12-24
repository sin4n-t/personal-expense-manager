package com.expensemanager.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("settings")

class Prefs(private val ctx: Context) {
    private val ds get() = ctx.dataStore

    private val DARK = booleanPreferencesKey("dark_theme")
    private val AMOLED = booleanPreferencesKey("amoled")
    private val HIDE_AMOUNTS = booleanPreferencesKey("hide_amounts")
    private val CURRENCY = stringPreferencesKey("currency")
    private val PIN_HASH = stringPreferencesKey("pin_hash")
    private val PIN_SALT = stringPreferencesKey("pin_salt")
    private val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
    private val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    private val SETUP_DONE = booleanPreferencesKey("setup_done")
    private val WEEK_START = intPreferencesKey("week_start")
    private val MONTH_START = intPreferencesKey("month_start")
    private val SHOW_DASH_BALANCE = booleanPreferencesKey("dash_balance")
    private val SHOW_DASH_SAFE = booleanPreferencesKey("dash_safe")
    private val SHOW_DASH_BUDGETS = booleanPreferencesKey("dash_budgets")
    private val SHOW_DASH_GOALS = booleanPreferencesKey("dash_goals")

    val darkTheme: Flow<Boolean> = ds.data.map { it[DARK] ?: false }
    val amoled: Flow<Boolean> = ds.data.map { it[AMOLED] ?: false }
    val hideAmounts: Flow<Boolean> = ds.data.map { it[HIDE_AMOUNTS] ?: false }
    val currency: Flow<String> = ds.data.map { it[CURRENCY] ?: "₹" }
    val pinEnabled: Flow<Boolean> = ds.data.map { it[PIN_ENABLED] ?: false }
    val biometricEnabled: Flow<Boolean> = ds.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val setupDone: Flow<Boolean> = ds.data.map { it[SETUP_DONE] ?: false }
    val weekStart: Flow<Int> = ds.data.map { it[WEEK_START] ?: 1 }
    val monthStart: Flow<Int> = ds.data.map { it[MONTH_START] ?: 1 }
    val showDashBalance: Flow<Boolean> = ds.data.map { it[SHOW_DASH_BALANCE] ?: true }
    val showDashSafe: Flow<Boolean> = ds.data.map { it[SHOW_DASH_SAFE] ?: true }
    val showDashBudgets: Flow<Boolean> = ds.data.map { it[SHOW_DASH_BUDGETS] ?: true }
    val showDashGoals: Flow<Boolean> = ds.data.map { it[SHOW_DASH_GOALS] ?: true }

    suspend fun setDark(v: Boolean) = ds.edit { it[DARK] = v }
    suspend fun setAmoled(v: Boolean) = ds.edit { it[AMOLED] = v }
    suspend fun setHideAmounts(v: Boolean) = ds.edit { it[HIDE_AMOUNTS] = v }
    suspend fun setCurrency(v: String) = ds.edit { it[CURRENCY] = v }
    suspend fun setPinEnabled(v: Boolean) = ds.edit { it[PIN_ENABLED] = v }
    suspend fun setBiometricEnabled(v: Boolean) = ds.edit { it[BIOMETRIC_ENABLED] = v }
    suspend fun setSetupDone(v: Boolean) = ds.edit { it[SETUP_DONE] = v }
    suspend fun setWeekStart(v: Int) = ds.edit { it[WEEK_START] = v }
    suspend fun setMonthStart(v: Int) = ds.edit { it[MONTH_START] = v }
    suspend fun setShowDashBalance(v: Boolean) = ds.edit { it[SHOW_DASH_BALANCE] = v }
    suspend fun setShowDashSafe(v: Boolean) = ds.edit { it[SHOW_DASH_SAFE] = v }
    suspend fun setShowDashBudgets(v: Boolean) = ds.edit { it[SHOW_DASH_BUDGETS] = v }
    suspend fun setShowDashGoals(v: Boolean) = ds.edit { it[SHOW_DASH_GOALS] = v }

    suspend fun setPin(pin: String) {
        val salt = java.util.UUID.randomUUID().toString()
        val hash = hash(pin + salt)
        ds.edit { it[PIN_HASH] = hash; it[PIN_SALT] = salt; it[PIN_ENABLED] = true }
    }
    suspend fun clearPin() = ds.edit { it[PIN_HASH] = ""; it[PIN_SALT] = ""; it[PIN_ENABLED] = false }
    suspend fun verifyPin(pin: String): Boolean {
        val p = ds.data.first()
        val hash = p[PIN_HASH] ?: return false
        val salt = p[PIN_SALT] ?: return false
        return hash(pin + salt) == hash
    }
    private fun hash(s: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

}
