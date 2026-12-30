package com.example.decora;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "decora_session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(String name, String email) {
        prefs.edit()
                .putBoolean("logged_in", true)
                .putString("name", name)
                .putString("email", email)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged_in", false);
    }

    public String getName() { return prefs.getString("name", "User"); }

    public String getEmail() { return prefs.getString("email", ""); }

    public void logout() {
        prefs.edit().clear().apply();
    }
}