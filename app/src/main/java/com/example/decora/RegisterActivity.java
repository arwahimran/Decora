package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private UserStore userStore;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userStore = new UserStore(this);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvLogin).setOnClickListener(v -> goToLogin());
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        boolean valid = true;

        if (TextUtils.isEmpty(name)) {
            tilName.setError(getString(R.string.err_required));
            valid = false;
        } else if (name.length() < 3) {
            tilName.setError(getString(R.string.err_name_short));
            valid = false;
        }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.err_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            valid = false;
        } else if (email.equalsIgnoreCase(LoginActivity.VALID_EMAIL) || userStore.userExists(email)) {
            tilEmail.setError(getString(R.string.err_email_exists));
            valid = false;
        }

        if (TextUtils.isEmpty(pass)) {
            tilPassword.setError(getString(R.string.err_required));
            valid = false;
        } else if (pass.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_length));
            valid = false;
        }

        if (TextUtils.isEmpty(confirm)) {
            tilConfirm.setError(getString(R.string.err_required));
            valid = false;
        } else if (!confirm.equals(pass)) {
            tilConfirm.setError(getString(R.string.err_password_match));
            valid = false;
        }

        if (!valid) return;


        // Save the new user locally
        userStore.register(name, email, pass);
        Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
        goToLogin();

    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}