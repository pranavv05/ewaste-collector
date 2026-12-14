package com.ewaste.collector.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.User;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.PasswordHasher;
import com.ewaste.collector.util.SessionManager;
import com.ewaste.collector.util.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openHome();
            return;
        }
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = text(etEmail).toLowerCase();
        String password = text(etPassword);

        boolean ok = true;
        if (!Validator.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email");
            ok = false;
        }
        if (!Validator.isNotBlank(password)) {
            tilPassword.setError("Enter your password");
            ok = false;
        }
        if (!ok) {
            return;
        }

        btnLogin.setEnabled(false);
        AppDatabase db = AppDatabase.getInstance(this);
        AppExecutors.io(() -> {
            User user = db.userDao().findByEmail(email);
            boolean valid = user != null
                    && PasswordHasher.verify(password, user.salt, user.passwordHash);
            AppExecutors.main(() -> {
                btnLogin.setEnabled(true);
                if (valid) {
                    session.saveLogin(user.id, user.name);
                    openHome();
                } else {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void openHome() {
        Intent i = new Intent(this, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
