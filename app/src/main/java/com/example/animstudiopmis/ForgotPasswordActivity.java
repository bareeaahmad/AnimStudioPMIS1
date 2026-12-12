package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);

        findViewById(R.id.btnSendLink).setOnClickListener(v -> sendLink());

        findViewById(R.id.btnBackLogin).setOnClickListener(v -> {
            startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void sendLink() {
        String email = etEmail.getText().toString().trim();
        tilEmail.setError(null);

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            return;
        }

        Toast.makeText(this, R.string.msg_recovery_sent, Toast.LENGTH_SHORT).show();
        startActivity(new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class));
    }
}