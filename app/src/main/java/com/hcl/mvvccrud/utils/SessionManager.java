package com.hcl.mvvccrud.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestor de sesión para almacenar el token JWT
 * Usa SharedPreferences para persistencia
 */
public class SessionManager {

    private static final String PREF_NAME = "AppSession";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Guardar sesión después del login
     */
    public void createLoginSession(String token, String username) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USERNAME, username);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Obtener token JWT
     */
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    /**
     * Obtener nombre de usuario
     */
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    /**
     * Verificar si está logueado
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Cerrar sesión
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}