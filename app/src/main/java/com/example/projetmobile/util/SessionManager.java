package com.example.projetmobile.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projetmobile.model.HealthCheckin;
import com.example.projetmobile.model.HealthProfile;
import com.example.projetmobile.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SessionManager {
    private static final String PREF_NAME = "chifaa_pref_sec";
    private static final String KEY_USER = "key_user";
    private static final String KEY_PHONE_HASH = "key_phone_hash";
    private static final String KEY_IS_REGISTERED = "key_is_registered";
    private static final String KEY_AGE_VERIFIED = "key_age_verified";
    private static final String KEY_CONSENT_SERVICE = "key_consent_service";
    private static final String KEY_CONSENT_HEALTH = "key_consent_health";
    private static final String KEY_CONSENT_SURVEY = "key_consent_survey";
    private static final String KEY_HEALTH_PROFILE = "key_health_profile";
    private static final String KEY_CHECKINS = "key_checkins";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    public static String computePhoneHash(String rawPhone) {
        if (rawPhone == null || rawPhone.trim().isEmpty()) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPhone.trim().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(rawPhone.hashCode());
        }
    }

    public boolean isRegistered() {
        return pref.getBoolean(KEY_IS_REGISTERED, false);
    }

    public void setRegistered(boolean registered) {
        editor.putBoolean(KEY_IS_REGISTERED, registered).apply();
    }

    public boolean isAgeVerified() {
        return pref.getBoolean(KEY_AGE_VERIFIED, false);
    }

    public void setAgeVerified(boolean verified) {
        editor.putBoolean(KEY_AGE_VERIFIED, verified).apply();
    }

    public boolean hasConsentService() {
        return pref.getBoolean(KEY_CONSENT_SERVICE, false);
    }

    public void setConsentService(boolean consent) {
        editor.putBoolean(KEY_CONSENT_SERVICE, consent).apply();
    }

    public boolean hasConsentHealth() {
        return pref.getBoolean(KEY_CONSENT_HEALTH, false);
    }

    public void setConsentHealth(boolean consent) {
        editor.putBoolean(KEY_CONSENT_HEALTH, consent).apply();
    }

    public boolean hasConsentSurvey() {
        return pref.getBoolean(KEY_CONSENT_SURVEY, false);
    }

    public void setConsentSurvey(boolean consent) {
        editor.putBoolean(KEY_CONSENT_SURVEY, consent).apply();
    }

    public void saveUser(User user, String rawPhone) {
        if (user.getUserPid() == null || user.getUserPid().isEmpty()) {
            user.setUserPid(UUID.randomUUID().toString());
        }
        String phoneHash = computePhoneHash(rawPhone);
        editor.putString(KEY_PHONE_HASH, phoneHash);
        String json = gson.toJson(user);
        editor.putString(KEY_USER, json).apply();
        setRegistered(true);
    }

    public User getUser() {
        String json = pref.getString(KEY_USER, null);
        if (json != null) {
            return gson.fromJson(json, User.class);
        }
        return null;
    }

    public String getUserPid() {
        User user = getUser();
        return user != null ? user.getUserPid() : "";
    }

    public void saveHealthProfile(HealthProfile profile) {
        if (!hasConsentHealth()) {
            return; // Enforce privacy gating
        }
        String json = gson.toJson(profile);
        editor.putString(KEY_HEALTH_PROFILE, json).apply();
    }

    public HealthProfile getHealthProfile() {
        if (!hasConsentHealth()) {
            return null; // Enforce privacy gating
        }
        String json = pref.getString(KEY_HEALTH_PROFILE, null);
        if (json != null) {
            return gson.fromJson(json, HealthProfile.class);
        }
        return null;
    }

    public void addHealthCheckin(HealthCheckin checkin) {
        if (!hasConsentHealth()) {
            return; // Enforce privacy gating
        }
        List<HealthCheckin> list = getHealthCheckins();
        list.add(0, checkin);
        String json = gson.toJson(list);
        editor.putString(KEY_CHECKINS, json).apply();
    }

    public List<HealthCheckin> getHealthCheckins() {
        if (!hasConsentHealth()) {
            return new ArrayList<>(); // Enforce privacy gating
        }
        String json = pref.getString(KEY_CHECKINS, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<HealthCheckin>>() {}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }

    public void clearSession() {
        editor.clear().apply();
    }
}
