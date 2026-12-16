package com.umpsa.hazemonitor;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUserName, etUserEmail;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUserName = findViewById(R.id.etUserName);
        etUserEmail = findViewById(R.id.etUserEmail);
        btnLogin = findViewById(R.id.btnLogin);

        SharedPreferences prefs = getSharedPreferences("HazeAppPrefs", MODE_PRIVATE);
        etUserName.setText(prefs.getString("userName", ""));
        etUserEmail.setText(prefs.getString("userEmail", ""));

        btnLogin.setOnClickListener(v -> {
            String name = etUserName.getText().toString().trim();
            String email = etUserEmail.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please enter both Name and Email/ID", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                    .putString("userName", name)
                    .putString("userEmail", email)
                    .apply();

            // Explicit Intent to DashboardActivity
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });
    }
}