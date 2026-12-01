package com.example.aircoachapp.ui;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.aircoachapp.model.ErrorResponse;
import com.example.aircoachapp.model.UserResponse;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 이메일 기반 사용자 세션, 이메일-userId 캐시, 유저별 마지막 선택 측정소 및 설정을
 * SharedPreferences에 영속화하는 매니저.
 */
public class UserSessionManager {

    private static final String PREFS_NAME = "aircoach_user_session";

    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_SENSITIVITY_GROUP = "sensitivity_group";
    private static final String KEY_ALERT_ENABLED = "alert_enabled";
    private static final String KEY_GUEST_ALERT_ENABLED = "guest_alert_enabled";
    private static final String KEY_GUEST_GPS_AUTO_ENABLED = "guest_gps_auto_enabled";

    private static final String PREFIX_EMAIL_TO_USER_ID = "email_uid_";
    private static final String PREFIX_USER_STATION_EMAIL = "user_station_email_";
    private static final String PREFIX_USER_STATION_ID = "user_station_id_";
    private static final String PREFIX_USER_GPS_EMAIL = "user_gps_email_";

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final SharedPreferences prefs;

    public UserSessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
                && prefs.getLong(KEY_USER_ID, -1L) > 0L
                && !getEmail().isEmpty();
    }

    public Long getUserId() {
        if (!isLoggedIn()) {
            return null;
        }
        long id = prefs.getLong(KEY_USER_ID, -1L);
        return id > 0L ? id : null;
    }

    public String getEmail() {
        String value = prefs.getString(KEY_EMAIL, "");
        return value != null ? value : "";
    }

    public String getNickname() {
        String value = prefs.getString(KEY_NICKNAME, "");
        return value != null ? value : "";
    }

    public String getSensitivityGroup() {
        String value = prefs.getString(KEY_SENSITIVITY_GROUP, "GENERAL");
        return (value != null && !value.isEmpty()) ? value : "GENERAL";
    }

    public boolean isAlertEnabled() {
        if (isLoggedIn()) {
            return prefs.getBoolean(KEY_ALERT_ENABLED, true);
        }
        return prefs.getBoolean(KEY_GUEST_ALERT_ENABLED, true);
    }

    public boolean isGpsAutoEnabled() {
        if (isLoggedIn()) {
            String key = PREFIX_USER_GPS_EMAIL + normalizeEmail(getEmail());
            return prefs.getBoolean(key, true);
        }
        return prefs.getBoolean(KEY_GUEST_GPS_AUTO_ENABLED, true);
    }

    public void saveLoggedInUser(UserResponse.UserData user) {
        if (user == null || user.userId == null || user.userId <= 0L) {
            return;
        }
        String normalizedEmail = normalizeEmail(user.email);
        String nickname = (user.nickname != null && !user.nickname.trim().isEmpty())
                ? user.nickname.trim()
                : deriveDefaultNickname(normalizedEmail);
        String sensitivity = (user.sensitivityGroup != null && !user.sensitivityGroup.trim().isEmpty())
                ? user.sensitivityGroup.trim()
                : "GENERAL";
        boolean alertEnabled = user.alertEnabled != null ? user.alertEnabled : true;

        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.userId);
        editor.putString(KEY_EMAIL, normalizedEmail);
        editor.putString(KEY_NICKNAME, nickname);
        editor.putString(KEY_SENSITIVITY_GROUP, sensitivity);
        editor.putBoolean(KEY_ALERT_ENABLED, alertEnabled);
        if (!normalizedEmail.isEmpty()) {
            editor.putLong(PREFIX_EMAIL_TO_USER_ID + normalizedEmail, user.userId);
        }
        editor.apply();
    }

    public void updateAlertEnabled(boolean enabled) {
        SharedPreferences.Editor editor = prefs.edit();
        if (isLoggedIn()) {
            editor.putBoolean(KEY_ALERT_ENABLED, enabled);
        } else {
            editor.putBoolean(KEY_GUEST_ALERT_ENABLED, enabled);
        }
        editor.apply();
    }

    public void updateGpsAutoEnabled(boolean enabled) {
        SharedPreferences.Editor editor = prefs.edit();
        if (isLoggedIn()) {
            editor.putBoolean(PREFIX_USER_GPS_EMAIL + normalizeEmail(getEmail()), enabled);
        } else {
            editor.putBoolean(KEY_GUEST_GPS_AUTO_ENABLED, enabled);
        }
        editor.apply();
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_USER_ID)
                .remove(KEY_EMAIL)
                .remove(KEY_NICKNAME)
                .remove(KEY_SENSITIVITY_GROUP)
                .remove(KEY_ALERT_ENABLED)
                .apply();
    }

    public void cacheEmailUserId(String email, long userId) {
        String normalized = normalizeEmail(email);
        if (!normalized.isEmpty() && userId > 0L) {
            prefs.edit().putLong(PREFIX_EMAIL_TO_USER_ID + normalized, userId).apply();
        }
    }

    public Long getCachedUserId(String email) {
        String normalized = normalizeEmail(email);
        if (normalized.isEmpty()) {
            return null;
        }
        long id = prefs.getLong(PREFIX_EMAIL_TO_USER_ID + normalized, -1L);
        return id > 0L ? id : null;
    }

    public void saveUserPreferredStation(String email, Long userId, String stationName) {
        if (stationName == null || stationName.trim().isEmpty()) {
            return;
        }
        String trimmedStation = stationName.trim();
        SharedPreferences.Editor editor = prefs.edit();
        String normalizedEmail = normalizeEmail(email);
        if (!normalizedEmail.isEmpty()) {
            editor.putString(PREFIX_USER_STATION_EMAIL + normalizedEmail, trimmedStation);
        }
        if (userId != null && userId > 0L) {
            editor.putString(PREFIX_USER_STATION_ID + userId, trimmedStation);
        }
        editor.apply();
    }

    public String getUserPreferredStation(String email, Long userId) {
        String normalizedEmail = normalizeEmail(email);
        if (!normalizedEmail.isEmpty()) {
            String byEmail = prefs.getString(PREFIX_USER_STATION_EMAIL + normalizedEmail, null);
            if (byEmail != null && !byEmail.trim().isEmpty()) {
                return byEmail.trim();
            }
        }
        if (userId != null && userId > 0L) {
            String byId = prefs.getString(PREFIX_USER_STATION_ID + userId, null);
            if (byId != null && !byId.trim().isEmpty()) {
                return byId.trim();
            }
        }
        return null;
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValidEmail(String email) {
        String normalized = normalizeEmail(email);
        return !normalized.isEmpty()
                && normalized.length() <= 100
                && EMAIL_PATTERN.matcher(normalized).matches();
    }

    public static boolean isValidNickname(String nickname) {
        if (nickname == null) {
            return false;
        }
        String trimmed = nickname.trim();
        return !trimmed.isEmpty() && trimmed.length() <= 50;
    }

    public static String deriveDefaultNickname(String email) {
        String normalized = normalizeEmail(email);
        int atIndex = normalized.indexOf('@');
        String local = atIndex > 0 ? normalized.substring(0, atIndex) : normalized;
        local = local.trim();
        if (local.isEmpty()) {
            return "에어코치유저";
        }
        return local.length() > 50 ? local.substring(0, 50) : local;
    }

    public static boolean isDuplicateEmailError(int httpStatus, ErrorResponse error) {
        if (httpStatus != 400 && httpStatus != 409) {
            return false;
        }
        if (error == null) {
            return false;
        }
        if ("VALIDATION_ERROR".equals(error.code)) {
            return false;
        }
        if ("INVALID_ARGUMENT".equals(error.code)) {
            return true;
        }
        String msg = error.message != null ? error.message : "";
        return msg.contains("이메일") || msg.contains("중복") || msg.contains("이미");
    }
}
