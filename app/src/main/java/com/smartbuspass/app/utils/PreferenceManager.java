package com.smartbuspass.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Wrapper around SharedPreferences for consistent key access.
 */
public class PreferenceManager {

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getApplicationContext()
                       .getSharedPreferences(Constants.PREF_FILE, Context.MODE_PRIVATE);
    }

    // ── Onboarding ─────────────────────────────────────────────────────────

    public boolean isOnboardingDone() {
        return prefs.getBoolean(Constants.KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(Constants.KEY_ONBOARDING_DONE, done).apply();
    }

    // ── Theme ──────────────────────────────────────────────────────────────

    public boolean isDarkMode() {
        return prefs.getBoolean(Constants.KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(Constants.KEY_DARK_MODE, enabled).apply();
    }

    // ── Notifications ──────────────────────────────────────────────────────

    public boolean isPushNotificationsEnabled() {
        return prefs.getBoolean(Constants.KEY_PUSH_NOTIF, true);
    }

    public void setPushNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.KEY_PUSH_NOTIF, enabled).apply();
    }

    public boolean isExpiryReminderEnabled() {
        return prefs.getBoolean(Constants.KEY_EXPIRY_REMINDER, true);
    }

    public void setExpiryReminderEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.KEY_EXPIRY_REMINDER, enabled).apply();
    }

    // ── User session ───────────────────────────────────────────────────────

    public String getUserId() {
        return prefs.getString(Constants.KEY_USER_ID, null);
    }

    public void setUserId(String uid) {
        prefs.edit().putString(Constants.KEY_USER_ID, uid).apply();
    }

    public void clearSession() {
        prefs.edit().remove(Constants.KEY_USER_ID).apply();
    }
}
