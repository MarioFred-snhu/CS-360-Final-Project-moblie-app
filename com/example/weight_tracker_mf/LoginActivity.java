package com.example.weight_tracker_mf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity
 * --------------------
 * Allows users to log in or create new accounts.
 * On successful login, navigates to DataGridActivity.
 */
public class LoginActivity extends AppCompatActivity {

    Button buttonLogin, buttonCreateAccount;
    EditText editTextUsername, editTextPassword;
    UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // Connect UI elements
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);

        // Initialize the database helper
        dbHelper = new UserDatabaseHelper(this);

        // ✅ Login logic
        buttonLogin.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password.", Toast.LENGTH_SHORT).show();
            } else {
                boolean valid = dbHelper.checkUser(username, password);
                if (valid) {
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, DataGridActivity.class);
                    startActivity(intent);
                    finish(); // Prevent returning to login
                } else {
                    Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ✅ Create Account logic
        buttonCreateAccount.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password.", Toast.LENGTH_SHORT).show();
            } else {
                boolean created = dbHelper.addUser(username, password);
                if (created) {
                    Toast.makeText(this, "Account created successfully! You can now log in.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Username already exists. Try a different one.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}