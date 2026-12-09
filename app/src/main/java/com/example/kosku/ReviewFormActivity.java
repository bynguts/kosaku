package com.example.kosku;

import android.os.Bundle;
import android.view.View;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Kos;
import com.example.kosku.model.Review;
import com.example.kosku.model.User;
import com.example.kosku.util.SystemBars;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Review form, open to tenants who moved in (kos id as an Intent extra). Four aspects are
 * rated with RatingBars; the overall rating is their average.
 */
public class ReviewFormActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";
    private static final int MIN_COMMENT = 10;

    private RatingBar ratingCleanliness, ratingSafety, ratingComfort, ratingValue;
    private TextInputLayout layoutComment;
    private TextInputEditText inputComment;
    private TextView tvRatingError;
    private DatabaseHelper db;
    private User user;
    private Kos kos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_review_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        user = db.getUserById(new SessionManager(this).getUserId());
        kos = db.getKosById(getIntent().getLongExtra(EXTRA_KOS_ID, -1));
        // Only tenants who moved in, and only one review per kos
        if (user == null || kos == null || !db.canReview(user.getId(), kos.getId())) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.write_review);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvKosName)).setText(getString(R.string.review_title, kos.getName()));

        ratingCleanliness = findViewById(R.id.ratingCleanliness);
        ratingSafety = findViewById(R.id.ratingSafety);
        ratingComfort = findViewById(R.id.ratingComfort);
        ratingValue = findViewById(R.id.ratingValue);
        tvRatingError = findViewById(R.id.tvRatingError);
        layoutComment = findViewById(R.id.layoutComment);
        inputComment = findViewById(R.id.inputComment);
        RatingBar.OnRatingBarChangeListener clearError = (bar, rating, fromUser) -> tvRatingError.setVisibility(View.GONE);
        for (RatingBar bar : new RatingBar[]{ratingCleanliness, ratingSafety, ratingComfort, ratingValue}) {
            bar.setOnRatingBarChangeListener(clearError);
        }

        findViewById(R.id.btnSubmitReview).setOnClickListener(v -> submit());
    }

    private void submit() {
        int cleanliness = Math.round(ratingCleanliness.getRating());
        int safety = Math.round(ratingSafety.getRating());
        int comfort = Math.round(ratingComfort.getRating());
        int value = Math.round(ratingValue.getRating());
        String comment = inputComment.getText() == null ? "" : inputComment.getText().toString().trim();

        boolean valid = true;
        if (cleanliness == 0 || safety == 0 || comfort == 0 || value == 0) {
            tvRatingError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (comment.length() < MIN_COMMENT) {
            layoutComment.setError(getString(R.string.error_review_comment, MIN_COMMENT));
            valid = false;
        } else {
            layoutComment.setError(null);
        }
        if (!valid) {
            return;
        }

        if (!db.canReview(user.getId(), kos.getId())) {
            finish(); // posted already (double tap) or no longer allowed
            return;
        }
        findViewById(R.id.btnSubmitReview).setEnabled(false);
        Review review = new Review();
        review.setKosId(kos.getId());
        review.setUserId(user.getId());
        review.setAuthor(user.getFirstName());
        review.setCleanliness(cleanliness);
        review.setSafety(safety);
        review.setComfort(comfort);
        review.setValue(value);
        review.setRating(Review.overallOf(cleanliness, safety, comfort, value));
        review.setComment(comment);
        if (db.addReview(review) == -1) {
            findViewById(R.id.btnSubmitReview).setEnabled(true);
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, R.string.review_posted, Toast.LENGTH_SHORT).show();
        finish();
    }
}
