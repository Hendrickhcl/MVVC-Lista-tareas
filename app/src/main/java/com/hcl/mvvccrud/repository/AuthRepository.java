package com.hcl.mvvccrud.repository;

import android.os.Handler;
import android.os.Looper;
import com.hcl.mvvccrud.model.User;
import org.json.JSONObject;

/**
 * Repositorio para autenticación
 * Maneja login con Thread y Handler
 */
public class AuthRepository {

    private static final String BASE_URL = "http://10.0.0.121:3000/auth";
    // Para dispositivo físico: "http://TU_IP:3000/auth"

    private Handler mainHandler;

    public AuthRepository() {
        mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Interface para callbacks de autenticación
     */
    public interface AuthCallback {
        void onSuccess(String token, String message);
        void onError(String error);
    }

    /**
     * Login con usuario y contraseña
     * Ejecuta en Thread secundario y responde via Handler
     */
    public void login(final String username, final String password,
                      final AuthCallback callback) {
        // Crear Thread para operación en segundo plano
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Crear JSON con credenciales
                    JSONObject credentials = new JSONObject();
                    credentials.put("username", username);
                    credentials.put("password", password);

                    // Realizar petición POST al endpoint /auth/login
                    String url = BASE_URL + "/login";
                    String response = HttpClient.post(url, credentials.toString());

                    // Parsear respuesta
                    JSONObject jsonResponse = new JSONObject(response);

                    final String token = jsonResponse.optString("token", "");
                    final String message = jsonResponse.optString("message", "Login exitoso");

                    // Usar Handler para actualizar UI en hilo principal
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!token.isEmpty()) {
                                callback.onSuccess(token, message);
                            } else {
                                callback.onError("Token no recibido");
                            }
                        }
                    });

                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            String errorMsg = e.getMessage();
                            if (errorMsg != null && errorMsg.contains("401")) {
                                callback.onError("Usuario o contraseña incorrectos");
                            } else if (errorMsg != null && errorMsg.contains("404")) {
                                callback.onError("Servicio no disponible");
                            } else {
                                callback.onError("Error de conexión: " + errorMsg);
                            }
                        }
                    });
                }
            }
        }).start();
    }

    /**
     * Registro de nuevo usuario (opcional)
     */
    public void register(final String username, final String email,
                         final String password, final AuthCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject userData = new JSONObject();
                    userData.put("username", username);
                    userData.put("email", email);
                    userData.put("password", password);

                    String url = BASE_URL + "/register";
                    String response = HttpClient.post(url, userData.toString());

                    JSONObject jsonResponse = new JSONObject(response);
                    final String token = jsonResponse.optString("token", "");
                    final String message = jsonResponse.optString("message", "Registro exitoso");

                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!token.isEmpty()) {
                                callback.onSuccess(token, message);
                            } else {
                                callback.onError("Error en registro");
                            }
                        }
                    });

                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Error de registro: " + e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }
}