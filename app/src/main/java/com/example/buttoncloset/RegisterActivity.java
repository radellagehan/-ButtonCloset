package com.example.buttoncloset;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private TextView tgPw, tgConfirmPw, hintName, hintEmail, hintPw, hintConfirmPw;
    private Button btnRegister;
    private ProgressBar pbLoading;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        getWindow().setBackgroundDrawable(new PartyBackground(getResources().getDisplayMetrics().density));

        auth = FirebaseAuth.getInstance();

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.scroll).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        tgPw = findViewById(R.id.tgPw);
        tgConfirmPw = findViewById(R.id.tgConfirmPw);

        hintName = findViewById(R.id.hintName);
        hintEmail = findViewById(R.id.hintEmail);
        hintPw = findViewById(R.id.hintPw);
        hintConfirmPw = findViewById(R.id.hintConfirmPw);

        btnRegister = findViewById(R.id.btnRegister);
        pbLoading = findViewById(R.id.pbLoading);

        tgPw.setOnClickListener(v -> togglePassword(etPassword, tgPw));
        tgConfirmPw.setOnClickListener(v -> togglePassword(etConfirmPassword, tgConfirmPw));

        btnRegister.setOnClickListener(v -> performRegister());

        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());
    }

    private void togglePassword(EditText et, TextView tv) {
        boolean show = et.getTransformationMethod() instanceof PasswordTransformationMethod;
        et.setTransformationMethod(show ? HideReturnsTransformationMethod.getInstance()
                : PasswordTransformationMethod.getInstance());
        et.setSelection(et.getText().length());
        tv.setText(show ? "Hide" : "Show");
    }

    private void performRegister() {
        if (pbLoading.getVisibility() == View.VISIBLE) {
            return; // Prevent duplicate requests
        }

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPw = etConfirmPassword.getText().toString();

        Log.d(TAG, "Register attempt started");

        boolean valid = true;
        if (TextUtils.isEmpty(name) || name.length() < 2) {
            setHint(hintName, "Name must be at least 2 characters.");
            valid = false;
        } else {
            setHint(hintName, null);
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setHint(hintEmail, "Invalid email format.");
            valid = false;
        } else {
            setHint(hintEmail, null);
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            setHint(hintPw, "Password must be at least 6 characters.");
            valid = false;
        } else {
            setHint(hintPw, null);
        }

        if (!password.equals(confirmPw)) {
            setHint(hintConfirmPw, "Passwords do not match!");
            valid = false;
        } else {
            setHint(hintConfirmPw, null);
        }

        if (!valid) return;

        hideKeyboard();
        pbLoading.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();
                            user.updateProfile(profileUpdates).addOnCompleteListener(t -> {
                                pbLoading.setVisibility(View.GONE);
                                btnRegister.setEnabled(true);
                                Log.d(TAG, "Registration successful");
                                Toast.makeText(RegisterActivity.this, "Account created successfully! ✨", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                intent.putExtra("userName", name);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            });
                        }
                    } else {
                        pbLoading.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        Exception e = task.getException();
                        Log.e(TAG, "Registration failed", e);

                        String errorMsg;
                        if (e instanceof FirebaseAuthUserCollisionException) {
                            errorMsg = "This email is already registered! Please Login.";
                        } else {
                            errorMsg = (e != null && e.getMessage() != null) ? e.getMessage() : "Registration failed.";
                        }
                        Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        setHint(hintEmail, errorMsg);
                    }
                });
    }

    private void setHint(TextView t, String msg) {
        if (msg == null) {
            t.setText("");
            t.setTextColor(ContextCompat.getColor(this, R.color.hint));
        } else {
            t.setText(msg);
            t.setTextColor(ContextCompat.getColor(this, R.color.err));
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
