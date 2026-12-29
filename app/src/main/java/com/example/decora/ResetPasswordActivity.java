package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNew, tilConfirm;
    private TextInputEditText etNew, etConfirm;
    private UserStore userStore;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        email = getIntent().getStringExtra("email");
        if (email == null) {   // opened without an email: nothing to reset
            finish();
            return;
        }

        userStore = new UserStore(this);
        tilNew = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etNew = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);

        findViewById(R.id.btnReset).setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        String pass = etNew.getText().toString();
        String confirm = etConfirm.getText().toString();

        tilNew.setError(null);
        tilConfirm.setError(null);

        boolean valid = true;

        if (TextUtils.isEmpty(pass)) {
            tilNew.setError(getString(R.string.err_required));
            valid = false;
        } else if (pass.length() < 6) {
            tilNew.setError(getString(R.string.err_password_length));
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

        userStore.updatePassword(email, pass);
        Toast.makeText(this, R.string.msg_password_changed, Toast.LENGTH_LONG).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}