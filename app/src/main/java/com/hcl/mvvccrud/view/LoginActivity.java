package com.hcl.mvvccrud.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.hcl.mvvccrud.R;
import com.hcl.mvvccrud.repository.AuthRepository;
import com.hcl.mvvccrud.utils.SessionManager;

/**
 * Activity de Login
 * Valida credenciales en segundo plano usando Thread y Handler
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;

    private AuthRepository authRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar
        authRepository = new AuthRepository();
        sessionManager = new SessionManager(this);

        // Verificar si ya está logueado
        if (sessionManager.isLoggedIn()) {
            goToMainActivity();
            return;
        }

        // Inicializar vistas
        initViews();

        // Configurar botón login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
    }

    /**
     * Intenta hacer login
     * Ejecuta validación en Thread secundario
     */
    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validaciones
        if (username.isEmpty()) {
            etUsername.setError("Ingrese usuario");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Ingrese contraseña");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Contraseña muy corta");
            etPassword.requestFocus();
            return;
        }

        // Mostrar loading
        showLoading(true);

        // Ejecutar login en Thread secundario via Repository
        authRepository.login(username, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String token, String message) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                showLoading(false);

                // Guardar sesión
                sessionManager.createLoginSession(token, username);

                // Mostrar mensaje
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();

                // Ir a MainActivity
                goToMainActivity();
            }

            @Override
            public void onError(String error) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                showLoading(false);
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Muestra u oculta el loading
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
        etUsername.setEnabled(!show);
        etPassword.setEnabled(!show);
    }

    /**
     * Navega a MainActivity
     */
    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}