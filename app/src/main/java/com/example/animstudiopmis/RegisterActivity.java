package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnBackLogin = findViewById(R.id.btnBackLogin);

        btnCreate.setOnClickListener(v -> attemptRegister());

        btnBackLogin.setOnClickListener(v -> goToLogin());
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        if (name.isEmpty()) {
            tilName.setError(getString(R.string.err_required));
            return;
        }
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_required));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_short));
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            return;
        }

        Toast.makeText(this, R.string.msg_register_ok, Toast.LENGTH_SHORT).show();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}