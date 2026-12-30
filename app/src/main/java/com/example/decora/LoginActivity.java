package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    // Simulated credentials (no backend required)
    public static final String VALID_EMAIL = "user@decora.com";
    public static final String VALID_USERNAME = "user";
    public static final String VALID_PASSWORD = "123456";
    public static final String VALID_NAME = "Imran";

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        findViewById(R.id.tvForgot).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    private void attemptLogin() {
        String id = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();

        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(id)) {
            tilEmail.setError(getString(R.string.err_required));
            valid = false;
        }
        if (TextUtils.isEmpty(pass)) {
            tilPassword.setError(getString(R.string.err_required));
            valid = false;
        } else if (pass.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_length));
            valid = false;
        }
        if (!valid) return;

        UserStore store = new UserStore(this);
        String loggedEmail = null;
        String loggedName = null;

        boolean demoOk = (id.equalsIgnoreCase(VALID_EMAIL) || id.equalsIgnoreCase(VALID_USERNAME))
                && pass.equals(VALID_PASSWORD);

        if (demoOk) {
            loggedEmail = VALID_EMAIL;
            loggedName = VALID_NAME;
        } else if (store.checkLogin(id, pass)) {
            loggedEmail = id.toLowerCase();
            loggedName = store.getName(id);
        }

        if (loggedEmail != null) {
            Toast.makeText(this, R.string.msg_login_success, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.putExtra("name", loggedName);
            intent.putExtra("email", loggedEmail);
            new SessionManager(this).login(loggedName, loggedEmail);
            startActivity(intent);
            finish();
        } else {
            tilPassword.setError(getString(R.string.err_invalid_login));
        }
    }
    }
