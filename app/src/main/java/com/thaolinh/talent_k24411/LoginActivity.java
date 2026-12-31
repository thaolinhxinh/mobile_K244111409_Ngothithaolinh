package com.thaolinh.talent_k24411;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private View headerContainer;
    private MaterialCardView cardForm;
    private View layoutSignUp;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private EditText edtUsername;
    private EditText edtPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvForgotPassword;
    private TextView tvSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        prepareAnimations();
    }

    private void initViews() {
        headerContainer = findViewById(R.id.headerContainer);
        cardForm = findViewById(R.id.cardForm);
        layoutSignUp = findViewById(R.id.layoutSignUp);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvSignUp = findViewById(R.id.tvSignUp);
    }

    private void prepareAnimations() {
        // Set initial invisible state for entrance animations
        headerContainer.setAlpha(0f);
        headerContainer.setTranslationY(-80f);

        cardForm.setAlpha(0f);
        cardForm.setTranslationY(120f);

        layoutSignUp.setAlpha(0f);

        // Run animations after views are laid out
        headerContainer.post(this::startEntranceAnimations);
    }

    private void startEntranceAnimations() {
        // Slide & fade header
        headerContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Slide up & fade form card
        cardForm.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(700)
                .setStartDelay(150)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Fade in sign up footer
        layoutSignUp.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(350)
                .start();
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> animateButtonAndPerformLogin());

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, R.string.msg_forgot_password_clicked, Toast.LENGTH_SHORT).show()
        );

        tvSignUp.setOnClickListener(v ->
                Toast.makeText(this, R.string.msg_signup_clicked, Toast.LENGTH_SHORT).show()
        );
    }

    private void animateButtonAndPerformLogin() {
        // Quick scale pulse animation on button tap
        btnLogin.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> btnLogin.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .withEndAction(this::performLogin)
                        .start()
                ).start();
    }

    private void performLogin() {
        String username = edtUsername.getText() != null ? edtUsername.getText().toString().trim() : "";
        String password = edtPassword.getText() != null ? edtPassword.getText().toString().trim() : "";

        tilUsername.setError(null);
        tilPassword.setError(null);

        boolean hasError = false;

        if (username.isEmpty()) {
            tilUsername.setError(getString(R.string.err_username_required));
            hasError = true;
        }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_password_required));
            hasError = true;
        }

        if (hasError) {
            // Play shake animation on card for invalid attempt
            Animation shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake);
            cardForm.startAnimation(shakeAnim);
            return;
        }

        // Simulate loading state
        showLoading(true);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            showLoading(false);
            Toast.makeText(LoginActivity.this, R.string.msg_login_success, Toast.LENGTH_SHORT).show();

            // Navigate to MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }, 1500);
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            btnLogin.setEnabled(false);
            btnLogin.setText("");
            progressBar.setVisibility(View.VISIBLE);
        } else {
            btnLogin.setEnabled(true);
            btnLogin.setText(R.string.btn_login);
            progressBar.setVisibility(View.GONE);
        }
    }
}