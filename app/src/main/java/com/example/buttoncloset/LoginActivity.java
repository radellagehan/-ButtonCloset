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

import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etEmail, etPassword;
    private TextView tgPw, hintEmail, hintPw;
    private Button btnLogin;
    private ProgressBar pbLoading;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // Auto-login check
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "User session active");
            startMainActivity(currentUser);
            return;
        }

        setContentView(R.layout.activity_login);
        getWindow().setBackgroundDrawable(new PartyBackground(getResources().getDisplayMetrics().density));

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.scroll).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tgPw = findViewById(R.id.tgPw);
        hintEmail = findViewById(R.id.hintEmail);
        hintPw = findViewById(R.id.hintPw);
        btnLogin = findViewById(R.id.btnLogin);
        pbLoading = findViewById(R.id.pbLoading);

        // Password show/hide toggle
        tgPw.setOnClickListener(v -> {
            boolean show = etPassword.getTransformationMethod() instanceof PasswordTransformationMethod;
            etPassword.setTransformationMethod(show ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            etPassword.setSelection(etPassword.getText().length());
            tgPw.setText(show ? "Hide" : "Show");
        });

        btnLogin.setOnClickListener(v -> performLogin());

        findViewById(R.id.tvGoRegister).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        if (pbLoading.getVisibility() == View.VISIBLE) {
            return; // Prevent duplicate requests while loading
        }

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        Log.d(TAG, "Login attempt started");

        boolean valid = true;
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setHint(hintEmail, "Invalid email format (e.g. user@example.com).");
            valid = false;
        } else {
            setHint(hintEmail, null);
        }

        if (TextUtils.isEmpty(password)) {
            setHint(hintPw, "Password cannot be empty.");
            valid = false;
        } else if (password.length() < 6) {
            setHint(hintPw, "Password must be at least 6 characters.");
            valid = false;
        } else {
            setHint(hintPw, null);
        }

        if (!valid) return;

        hideKeyboard();
        pbLoading.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    pbLoading.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        Log.d(TAG, "Login successful");
                        Toast.makeText(LoginActivity.this, "Welcome back! 💕", Toast.LENGTH_SHORT).show();
                        startMainActivity(user);
                    } else {
                        Exception e = task.getException();
                        Log.e(TAG, "Login failed", e);

                        String errorMsg;
                        if (e instanceof FirebaseAuthInvalidUserException || e instanceof FirebaseAuthInvalidCredentialsException) {
                            errorMsg = "Incorrect email or password! If you don't have an account, please Register first.";
                        } else if (e instanceof FirebaseTooManyRequestsException || (e != null && e.getMessage() != null && e.getMessage().contains("too-many-requests"))) {
                            errorMsg = "Too many failed attempts. Account temporarily blocked for security, please try again later.";
                        } else {
                            errorMsg = (e != null && e.getMessage() != null) ? e.getMessage() : "Sign in failed. Please check your internet connection.";
                        }

                        Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        setHint(hintPw, errorMsg);
                    }
                });
    }

    private void startMainActivity(FirebaseUser user) {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        String name = (user != null && !TextUtils.isEmpty(user.getDisplayName()))
                ? user.getDisplayName() : (user != null ? user.getEmail() : "Fashionista");
        intent.putExtra("userName", name);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
