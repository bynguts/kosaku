package com.example.kosku;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Facilities;
import com.example.kosku.model.Kos;
import com.example.kosku.model.User;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The app's MAIN FORM. It contains every required component:
 * Text input, Password, Spinner, RadioButton, CheckBox, SeekBar, and Button.
 *
 * This Activity has 2 modes:
 * - Create a new account (default)
 * - Edit profile (when the Intent carries EXTRA_EDIT_MODE = true, opened from Profile)
 */
public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_MODE = "extra_edit_mode";

    // Budget SeekBar: Rp500,000 to Rp5,000,000 in Rp100,000 steps
    private static final long BUDGET_MIN = 500_000;
    private static final long BUDGET_STEP = 100_000;
    private static final int DEFAULT_BUDGET_PROGRESS = 15; // Rp2,000,000

    private TextInputLayout layoutName, layoutEmail, layoutPhone, layoutPassword, layoutConfirm;
    private TextInputEditText inputName, inputEmail, inputPhone, inputPassword, inputConfirm;
    private Spinner spinnerArea;
    private TextView tvAreaError, tvTypeError, tvBudgetValue;
    private RadioGroup radioGroupType;
    private List<CheckBox> facilityCheckBoxes;
    private SeekBar seekBudget;
    private CheckBox cbAgree;

    private DatabaseHelper db;
    private SessionManager session;
    private boolean isEditMode;
    private User editingUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        isEditMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);

        bindViews();
        setupSpinner();
        setupRadioGroup();
        setupSeekBar();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnToLogin).setOnClickListener(v -> finish());
        findViewById(R.id.btnSubmit).setOnClickListener(v -> submit());

        if (isEditMode) {
            setupEditMode();
        }
    }

    private void bindViews() {
        layoutName = findViewById(R.id.layoutName);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        inputName = findViewById(R.id.inputName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPhone = findViewById(R.id.inputPhone);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirm = findViewById(R.id.inputConfirm);
        spinnerArea = findViewById(R.id.spinnerArea);
        tvAreaError = findViewById(R.id.tvAreaError);
        radioGroupType = findViewById(R.id.radioGroupType);
        tvTypeError = findViewById(R.id.tvTypeError);
        seekBudget = findViewById(R.id.seekBudget);
        tvBudgetValue = findViewById(R.id.tvBudgetValue);
        cbAgree = findViewById(R.id.cbAgree);

        // Checkbox order matches the order of Facilities.ALL
        facilityCheckBoxes = Arrays.asList(
                findViewById(R.id.cbAC),
                findViewById(R.id.cbWifi),
                findViewById(R.id.cbBathroom),
                findViewById(R.id.cbParking),
                findViewById(R.id.cbKitchen),
                findViewById(R.id.cbLaundry));

        clearErrorOnType(inputName, layoutName);
        clearErrorOnType(inputEmail, layoutEmail);
        clearErrorOnType(inputPhone, layoutPhone);
        clearErrorOnType(inputPassword, layoutPassword);
        clearErrorOnType(inputConfirm, layoutConfirm);
    }

    // ---------------- Spinner ----------------
    private void setupSpinner() {
        String[] areas = getResources().getStringArray(R.array.area_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.item_spinner, areas) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                // The first item ("Select campus area") is shown in grey like a hint
                view.setTextColor(ContextCompat.getColor(getContext(),
                        position == 0 ? R.color.text_hint : R.color.text_primary));
                return view;
            }
        };
        adapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerArea.setAdapter(adapter);
        spinnerArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    tvAreaError.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    // ---------------- RadioButton ----------------
    private void setupRadioGroup() {
        radioGroupType.setOnCheckedChangeListener((group, checkedId) ->
                tvTypeError.setVisibility(View.GONE));
    }

    private String getSelectedType() {
        int checkedId = radioGroupType.getCheckedRadioButtonId();
        if (checkedId == R.id.radioMale) return Kos.TYPE_MALE;
        if (checkedId == R.id.radioFemale) return Kos.TYPE_FEMALE;
        if (checkedId == R.id.radioMixed) return Kos.TYPE_MIXED;
        return null;
    }

    private void checkType(String type) {
        if (Kos.TYPE_MALE.equals(type)) radioGroupType.check(R.id.radioMale);
        else if (Kos.TYPE_FEMALE.equals(type)) radioGroupType.check(R.id.radioFemale);
        else if (Kos.TYPE_MIXED.equals(type)) radioGroupType.check(R.id.radioMixed);
    }

    // ---------------- CheckBox ----------------
    private List<String> getSelectedFacilities() {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < facilityCheckBoxes.size(); i++) {
            if (facilityCheckBoxes.get(i).isChecked()) {
                selected.add(Facilities.ALL.get(i));
            }
        }
        return selected;
    }

    // ---------------- SeekBar ----------------
    private void setupSeekBar() {
        ((TextView) findViewById(R.id.tvBudgetMin)).setText(FormatUtils.rupiah(BUDGET_MIN));
        ((TextView) findViewById(R.id.tvBudgetMax)).setText(
                FormatUtils.rupiah(progressToBudget(seekBudget.getMax())));

        seekBudget.setProgress(DEFAULT_BUDGET_PROGRESS);
        updateBudgetLabel(seekBudget.getProgress());
        seekBudget.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateBudgetLabel(progress);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void updateBudgetLabel(int progress) {
        tvBudgetValue.setText(FormatUtils.rupiah(progressToBudget(progress)));
    }

    private static long progressToBudget(int progress) {
        return BUDGET_MIN + progress * BUDGET_STEP;
    }

    private int budgetToProgress(long budget) {
        int progress = (int) ((budget - BUDGET_MIN) / BUDGET_STEP);
        return Math.max(0, Math.min(seekBudget.getMax(), progress));
    }

    // ---------------- Edit profile mode ----------------
    private void setupEditMode() {
        editingUser = db.getUserById(session.getUserId());
        if (editingUser == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvTitle)).setText(R.string.edit_title);
        ((TextView) findViewById(R.id.tvSubtitle)).setText(R.string.edit_subtitle);
        ((MaterialButton) findViewById(R.id.btnSubmit)).setText(R.string.save_button);
        findViewById(R.id.loginLinkRow).setVisibility(View.GONE);
        cbAgree.setVisibility(View.GONE);

        // Email cannot be changed; the password may be left empty
        layoutEmail.setEnabled(false);
        layoutPassword.setHint(R.string.hint_new_password);
        layoutConfirm.setHint(R.string.hint_confirm_new_password);

        inputName.setText(editingUser.getName());
        inputEmail.setText(editingUser.getEmail());
        inputPhone.setText(editingUser.getPhone());

        String[] areas = getResources().getStringArray(R.array.area_options);
        int areaIndex = Arrays.asList(areas).indexOf(editingUser.getArea());
        spinnerArea.setSelection(Math.max(areaIndex, 0));

        checkType(editingUser.getKosType());
        for (int i = 0; i < facilityCheckBoxes.size(); i++) {
            facilityCheckBoxes.get(i).setChecked(
                    editingUser.getFacilities().contains(Facilities.ALL.get(i)));
        }
        seekBudget.setProgress(budgetToProgress(editingUser.getMaxBudget()));
    }

    // ---------------- Save ----------------
    private void submit() {
        String name = textOf(inputName);
        String email = textOf(inputEmail);
        String phone = textOf(inputPhone).replace(" ", "").replace("-", "");
        String password = textOf(inputPassword);
        String confirm = textOf(inputConfirm);
        String type = getSelectedType();

        boolean valid = true;

        if (name.length() < 3) {
            layoutName.setError(getString(R.string.error_name));
            valid = false;
        }
        if (!isEditMode && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.error_email));
            valid = false;
        }
        if (!phone.matches("08\\d{8,11}")) {
            layoutPhone.setError(getString(R.string.error_phone));
            valid = false;
        }

        // Password is required on sign up; in edit mode it is only checked when filled in
        boolean passwordRequired = !isEditMode || !password.isEmpty() || !confirm.isEmpty();
        if (passwordRequired) {
            if (password.length() < 6) {
                layoutPassword.setError(getString(R.string.error_password));
                valid = false;
            } else if (!password.equals(confirm)) {
                layoutConfirm.setError(getString(R.string.error_password_match));
                valid = false;
            }
        }

        if (spinnerArea.getSelectedItemPosition() == 0) {
            tvAreaError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (type == null) {
            tvTypeError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!isEditMode && !cbAgree.isChecked()) {
            Toast.makeText(this, R.string.error_terms, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) {
            return;
        }

        User user = isEditMode ? editingUser : new User();
        user.setName(name);
        user.setPhone(phone);
        user.setArea(spinnerArea.getSelectedItem().toString());
        user.setKosType(type);
        user.setFacilities(getSelectedFacilities());
        user.setMaxBudget(progressToBudget(seekBudget.getProgress()));

        if (isEditMode) {
            boolean saved = db.updateUser(user, passwordRequired ? password : null);
            Toast.makeText(this, saved ? R.string.profile_saved : R.string.error_generic,
                    Toast.LENGTH_SHORT).show();
            if (saved) {
                finish();
            }
            return;
        }

        user.setEmail(email);
        if (db.isEmailRegistered(email)) {
            layoutEmail.setError(getString(R.string.error_email_taken));
            return;
        }
        long userId = db.registerUser(user, password);
        if (userId == -1) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            return;
        }

        session.login(userId);
        Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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
