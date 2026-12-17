package com.pagosreader.corp06.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "c06_session";
    private static final String KEY_LOGGED = "logged";
    private static final String KEY_USER = "usuario";
    private static final String KEY_ROL = "rol";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createSession(String usuario, String rol) {
        editor.putBoolean(KEY_LOGGED, true);
        editor.putString(KEY_USER, usuario);
        editor.putString(KEY_ROL, rol);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED, false);
    }

    public String getUsuario() { return prefs.getString(KEY_USER, ""); }
    public String getRol() { return prefs.getString(KEY_ROL, "operador"); }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}