package com.example.kosku.util;

import android.app.Activity;
import android.content.Intent;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.kosku.LoginActivity;
import com.example.kosku.data.SessionManager;

/**
 * Guests can browse every kos without an account. Actions that belong to an account
 * (save a kos, send a rental request, see bookings) go through this class:
 * a signed-in user runs the action straight away, a guest is sent to Login first
 * and the action runs after a successful sign in or sign up.
 *
 * Create it in onCreate, because it registers an Activity Result launcher.
 */
public class SignInPrompt {

    private final ComponentActivity activity;
    private final SessionManager session;
    private final ActivityResultLauncher<Intent> launcher;
    private Runnable pendingAction;

    public SignInPrompt(ComponentActivity activity) {
        this.activity = activity;
        this.session = new SessionManager(activity);
        this.launcher = activity.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    Runnable action = pendingAction;
                    pendingAction = null;
                    if (result.getResultCode() == Activity.RESULT_OK && action != null) {
                        action.run();
                    }
                });
    }

    public boolean isSignedIn() {
        return session.isLoggedIn();
    }

    /** Runs the action now when signed in, otherwise after the user signs in. */
    public void run(Runnable action) {
        if (session.isLoggedIn()) {
            action.run();
        } else {
            pendingAction = action;
            launcher.launch(new Intent(activity, LoginActivity.class));
        }
    }

    /** Opens Login; the screen refreshes itself in onResume afterwards. */
    public void signIn() {
        run(() -> { });
    }
}
