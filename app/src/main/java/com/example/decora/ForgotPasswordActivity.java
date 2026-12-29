package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private UserStore userStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        userStore = new UserStore(this);
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);

        findViewById(R.id.btnSend).setOnClickListener(v -> sendRecovery());
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
    }

    private void sendRecovery() {
        String email = etEmail.getText().toString().trim();
        tilEmail.setError(null);

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.err_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            return;
        }
        if (!userStore.userExists(email)) {
            tilEmail.setError(getString(R.string.err_email_not_found));
            return;
        }

        // Simulated: no real email is sent
        Toast.makeText(this, R.string.msg_reset_sent, Toast.LENGTH_LONG).show();

        Intent intent = new Intent(this, ResetPasswordActivity.class);
        intent.putExtra("email", email.toLowerCase());
        startActivity(intent);
        finish();
    }
}