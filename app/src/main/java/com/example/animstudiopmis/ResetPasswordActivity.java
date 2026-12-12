package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirm;
    private TextInputEditText etNewPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);

        findViewById(R.id.btnReset).setOnClickListener(v -> resetPassword());
        findViewById(R.id.btnBackLogin).setOnClickListener(v -> goToLogin());
    }

    private void resetPassword() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        tilNewPassword.setError(null);
        tilConfirm.setError(null);

        if (newPassword.isEmpty()) {
            tilNewPassword.setError(getString(R.string.err_required));
            return;
        }
        if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.err_password_short));
            return;
        }
        if (!newPassword.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            return;
        }

        Toast.makeText(this, R.string.msg_reset_ok, Toast.LENGTH_SHORT).show();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}