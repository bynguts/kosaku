package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.User;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Sign in. Opened (for a result) when a guest does something that needs an account.
 * On success it returns RESULT_OK so the screen that opened it can finish the action.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText inputEmail, inputPassword;

    private DatabaseHelper db;
    private SessionManager session;

    // Sign up opened from here: when it succeeds the user is signed in, so Login is done too
    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    finishSignedIn();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_login);

        View header = findViewById(R.id.header);
        int headerTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            // Keep the brand row below the status bar
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnToRegister = findViewById(R.id.btnToRegister);

        clearErrorOnType(inputEmail, layoutEmail);
        clearErrorOnType(inputPassword, layoutPassword);

        btnLogin.setOnClickListener(v -> login());
        btnToRegister.setOnClickListener(v ->
                registerLauncher.launch(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
    }

    private void login() {
        String email = textOf(inputEmail);
        String password = textOf(inputPassword);

        boolean valid = true;
        if (email.isEmpty()) {
            layoutEmail.setError(getString(R.string.error_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.error_email));
            valid = false;
        }
        if (password.isEmpty()) {
            layoutPassword.setError(getString(R.string.error_required));
            valid = false;
        }
        if (!valid) {
            return;
        }

        User user = db.login(email, password);
        if (user == null) {
            layoutPassword.setError(getString(R.string.login_failed));
            return;
        }

        session.login(user.getId());
        finishSignedIn();
    }

    private void finishSignedIn() {
        setResult(RESULT_OK);
        finish();
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private static void clearErrorOnType(TextInputEditText input, TextInputLayout layout) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }
}
