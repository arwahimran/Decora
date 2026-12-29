package com.example.decora;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserStore {

    private static final String PREFS = "decora_users";
    private final SharedPreferences prefs;

    public UserStore(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private String key(String email, String field) {
        return email.trim().toLowerCase() + "_" + field;
    }

    public boolean userExists(String email) {
        return prefs.contains(key(email, "pass"));
    }

    public void register(String name, String email, String password) {
        prefs.edit()
                .putString(key(email, "name"), name)
                .putString(key(email, "pass"), hash(password))
                .apply();
    }

    public boolean checkLogin(String email, String password) {
        String stored = prefs.getString(key(email, "pass"), null);
        return stored != null && stored.equals(hash(password));
    }

    public String getName(String email) {
        return prefs.getString(key(email, "name"), "User");
    }

    public void updatePassword(String email, String newPassword) {
        prefs.edit().putString(key(email, "pass"), hash(newPassword)).apply();
    }

    private static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}