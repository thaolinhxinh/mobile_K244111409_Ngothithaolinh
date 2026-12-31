package com.thaolinh.talent_k24411;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtWeight;
    private EditText edtHeight;
    private Button btnCalculate;
    private Button btnClear;
    private ImageButton btnAbout;
    private MaterialCardView cardResult;
    private TextView tvBMIResult;
    private TextView tvBMICategory;
    private TextView tvBMIAdvice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        edtWeight = findViewById(R.id.edtWeight);
        edtHeight = findViewById(R.id.edtHeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);
        btnAbout = findViewById(R.id.btnAbout);
        cardResult = findViewById(R.id.cardResult);
        tvBMIResult = findViewById(R.id.tvBMIResult);
        tvBMICategory = findViewById(R.id.tvBMICategory);
        tvBMIAdvice = findViewById(R.id.tvBMIAdvice);
    }

    private void setupListeners() {
        btnCalculate.setOnClickListener(v -> calculateBMI());
        btnClear.setOnClickListener(v -> clearFields());
        if (btnAbout != null) {
            btnAbout.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            });
        }
    }

    private void calculateBMI() {
        String weightStr = edtWeight.getText() != null ? edtWeight.getText().toString().trim() : "";
        String heightStr = edtHeight.getText() != null ? edtHeight.getText().toString().trim() : "";

        if (weightStr.isEmpty()) {
            edtWeight.setError(getString(R.string.err_weight_required));
            edtWeight.requestFocus();
            return;
        }

        if (heightStr.isEmpty()) {
            edtHeight.setError(getString(R.string.err_height_required));
            edtHeight.requestFocus();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            double height = Double.parseDouble(heightStr);

            if (weight <= 0) {
                edtWeight.setError(getString(R.string.err_weight_positive));
                edtWeight.requestFocus();
                return;
            }

            if (height <= 0) {
                edtHeight.setError(getString(R.string.err_height_positive));
                edtHeight.requestFocus();
                return;
            }

            // Convert height from cm to meters if user entered height in cm (e.g., > 3.0)
            double heightInMeters = (height > 3.0) ? (height / 100.0) : height;

            double bmi = weight / (heightInMeters * heightInMeters);
            displayResult(bmi);

        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.err_invalid_number, Toast.LENGTH_SHORT).show();
        }
    }

    private void displayResult(double bmi) {
        cardResult.setVisibility(View.VISIBLE);
        tvBMIResult.setText(String.format(Locale.getDefault(), "%.1f", bmi));

        String category;
        String advice;
        int categoryColor;

        if (bmi < 18.5) {
            category = getString(R.string.cat_underweight);
            advice = getString(R.string.advice_underweight);
            categoryColor = Color.parseColor("#0288D1"); // Blue
        } else if (bmi < 25.0) {
            category = getString(R.string.cat_normal_weight);
            advice = getString(R.string.advice_normal_weight);
            categoryColor = Color.parseColor("#388E3C"); // Green
        } else if (bmi < 30.0) {
            category = getString(R.string.cat_overweight);
            advice = getString(R.string.advice_overweight);
            categoryColor = Color.parseColor("#F57C00"); // Orange
        } else {
            category = getString(R.string.cat_obese);
            advice = getString(R.string.advice_obese);
            categoryColor = Color.parseColor("#D32F2F"); // Red
        }

        tvBMIResult.setTextColor(categoryColor);
        tvBMICategory.setText(category);
        tvBMICategory.setTextColor(categoryColor);
        tvBMIAdvice.setText(advice);
    }

    private void clearFields() {
        if (edtWeight.getText() != null) edtWeight.setText("");
        if (edtHeight.getText() != null) edtHeight.setText("");
        edtWeight.setError(null);
        edtHeight.setError(null);
        cardResult.setVisibility(View.GONE);
        edtWeight.requestFocus();
    }
}