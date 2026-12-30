package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        if (name == null) name = "User";
        if (email == null) email = "";

        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvInfoName)).setText(name);
        ((TextView) findViewById(R.id.tvInfoEmail)).setText(email);

        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
    }

    private void logout() {
        new SessionManager(this).logout();
        Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        // Clear the whole back stack so Back can't return to the Dashboard
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}