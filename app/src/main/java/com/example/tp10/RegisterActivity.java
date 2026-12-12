package com.example.tp10;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp10.db.DatabaseHelper;
import com.example.tp10.network.ApiClient;

public class RegisterActivity extends AppCompatActivity {

    private EditText usernameInput, passwordInput, confirmPasswordInput;
    private Button registerBtn, backToLoginBtn;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        registerBtn = findViewById(R.id.registerBtn);
        backToLoginBtn = findViewById(R.id.backToLoginBtn);

        registerBtn.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Register in SQLite
            boolean sqliteSuccess = dbHelper.registerUser(username, password);
            if (sqliteSuccess) {
                Toast.makeText(this, "Registration successful (SQLite)", Toast.LENGTH_SHORT).show();
            }

            // Register in Web Service API as well
            ApiClient.register(username, password, new ApiClient.ApiCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    if (result) {
                        Toast.makeText(RegisterActivity.this, "Registration successful (Cloud Web)", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    // Ignore or show network info
                }
            });

            finish();
        });

        backToLoginBtn.setOnClickListener(v -> finish());
    }
}
