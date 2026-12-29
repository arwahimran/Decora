package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private String name, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        name = getIntent().getStringExtra("name");
        email = getIntent().getStringExtra("email");
        if (name == null) name = "User";
        if (email == null) email = "";

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvGreeting.setText(getString(R.string.greeting, name));

        // Placeholders until the AI screens are built (Step 8)
        int[] comingSoon = {R.id.cardCapture, R.id.cardUpload, R.id.cardPrompt,
                R.id.cardDesigns, R.id.cardInspiration};
        for (int id : comingSoon) {
            findViewById(id).setOnClickListener(v ->
                    Toast.makeText(this, R.string.msg_coming_soon, Toast.LENGTH_SHORT).show());
        }

        findViewById(R.id.cardProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            startActivity(intent);
        });
    }
}