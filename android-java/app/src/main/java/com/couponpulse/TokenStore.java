package com.couponpulse;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

public final class TokenStore {
    private static final String PREF_NAME = "couponpulse_secure_prefs";
    private static final String TOKEN_KEY = "auth_token";

    private TokenStore() {
    }

    public static void save(Context context, String token) {
        preferences(context).edit().putString(TOKEN_KEY, token).apply();
    }

    public static String get(Context context) {
        return preferences(context).getString(TOKEN_KEY, null);
    }

    public static void clear(Context context) {
        preferences(context).edit().remove(TOKEN_KEY).apply();
    }

    private static SharedPreferences preferences(Context context) {
        try {
            MasterKey key = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    key,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException error) {
            throw new IllegalStateException("Unable to initialize secure token storage", error);
        }
    }
}
