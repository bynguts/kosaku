package com.example.kosku.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.kosku.LoginActivity;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Guests can browse every kos without an account. Actions that belong to an account
 * (save a kos, send a rental request, see bookings) go through this class:
 * a signed-in user runs the action straight away, a guest is sent to Login first
 * and the action runs after a successful sign in or sign up.
 *
 * Actions are registered by name in onCreate. Only the name and one number (for example
 * a kos id) are remembered while Login is open, and they are kept in the saved state,
 * so the action still runs when the screen behind Login was recreated (rotation) or
 * the app process was restarted in the meantime.
 *
 * Create it in onCreate, because it registers an Activity Result launcher.
 */
public class SignInPrompt {

    /** An account action; arg is a number the action needs, such as a kos id. */
    public interface Action {
        void run(long arg);
    }

    private static final String STATE_KEY = "sign_in_prompt";
    private static final String KEY_ACTION = "action";
    private static final String KEY_ARG = "arg";
    /** Signing in without a follow-up action (the screen refreshes itself in onResume). */
    private static final String NO_ACTION = "";

    private final ComponentActivity activity;
    private final SessionManager session;
    private final ActivityResultLauncher<Intent> launcher;
    private final Map<String, Action> actions = new HashMap<>();
    private String pendingAction;
    private long pendingArg;

    public SignInPrompt(ComponentActivity activity) {
        this.activity = activity;
        this.session = new SessionManager(activity);

        Bundle restored = activity.getSavedStateRegistry().consumeRestoredStateForKey(STATE_KEY);
        if (restored != null) {
            pendingAction = restored.getString(KEY_ACTION);
            pendingArg = restored.getLong(KEY_ARG);
        }
        activity.getSavedStateRegistry().registerSavedStateProvider(STATE_KEY, () -> {
            Bundle state = new Bundle();
            state.putString(KEY_ACTION, pendingAction);
            state.putLong(KEY_ARG, pendingArg);
            return state;
        });

        this.launcher = activity.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    String name = pendingAction;
                    long arg = pendingArg;
                    pendingAction = null;
                    Action action = name == null ? null : actions.get(name);
                    if (result.getResultCode() == Activity.RESULT_OK && action != null) {
                        action.run(arg);
                    }
                });
    }

    /** Registers an action that can wait for a sign in. Call it in onCreate. */
    public void register(String name, Action action) {
        actions.put(name, action);
    }

    /**
     * True when a user is signed in. A session whose account no longer exists
     * (for example after the database was recreated) is cleared here.
     */
    public boolean isSignedIn() {
        if (!session.isLoggedIn()) {
            return false;
        }
        if (DatabaseHelper.getInstance(activity).getUserById(session.getUserId()) == null) {
            session.logout();
            return false;
        }
        return true;
    }

    /** Runs a registered action now when signed in, otherwise after the user signs in. */
    public void run(String name, long arg) {
        Action action = actions.get(name);
        if (action == null) {
            throw new IllegalArgumentException("Unknown action " + name);
        }
        if (isSignedIn()) {
            action.run(arg);
        } else {
            launchLogin(name, arg);
        }
    }

    /** Same as {@link #run(String, long)} for actions that need no number. */
    public void run(String name) {
        run(name, 0);
    }

    /** Opens Login; the screen refreshes itself in onResume afterwards. */
    public void signIn() {
        if (!isSignedIn()) {
            launchLogin(NO_ACTION, 0);
        }
    }

    private void launchLogin(String name, long arg) {
        if (pendingAction != null) {
            // Login is already open for an earlier tap (double tap): don't stack a second one
            return;
        }
        pendingAction = name;
        pendingArg = arg;
        launcher.launch(new Intent(activity, LoginActivity.class));
    }
}
