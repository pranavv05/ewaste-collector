package com.ewaste.collector.ui;

import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ewaste.collector.R;
import com.ewaste.collector.data.AppDatabase;
import com.ewaste.collector.data.User;
import com.ewaste.collector.util.AppExecutors;
import com.ewaste.collector.util.PasswordHasher;
import com.ewaste.collector.util.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPhone;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirm;
    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirm;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = text(etName);
        String email = text(etEmail).toLowerCase();
        String phone = text(etPhone);
        String password = text(etPassword);
        String confirm = text(etConfirm);

        boolean ok = true;
        if (!Validator.isValidName(name)) {
            tilName.setError("Enter your name (min 2 characters)");
            ok = false;
        }
        if (!Validator.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email");
            ok = false;
        }
        if (!Validator.isValidPhone(phone)) {
            tilPhone.setError("Enter a valid 10-digit mobile number");
            ok = false;
        }
        if (!Validator.isValidPassword(password)) {
            tilPassword.setError("Min 6 characters with letters and digits");
            ok = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Passwords do not match");
            ok = false;
        }
        if (!ok) {
            return;
        }

        btnRegister.setEnabled(false);
        AppDatabase db = AppDatabase.getInstance(this);
        AppExecutors.io(() -> {
            User user = new User();
            user.name = name;
            user.email = email;
            user.phone = phone;
            user.salt = PasswordHasher.generateSalt();
            user.passwordHash = PasswordHasher.hash(password, user.salt);

            boolean duplicate = false;
            try {
                db.userDao().insert(user);
            } catch (SQLiteConstraintException e) {
                duplicate = true;
            }
            final boolean isDuplicate = duplicate;
            AppExecutors.main(() -> {
                btnRegister.setEnabled(true);
                if (isDuplicate) {
                    tilEmail.setError("This email is already registered");
                } else {
                    Toast.makeText(this, "Account created. Please log in.",
                            Toast.LENGTH_LONG).show();
                    finish();
                }
            });
        });
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
