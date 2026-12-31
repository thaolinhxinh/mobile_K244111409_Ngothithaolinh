package com.thaolinh.talent_k24411;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AmountTaxActivity extends AppCompatActivity {
    EditText edtSalary;
    EditText edtDependents;
    TextView txtNetSalary;
    TextView txtAmountTax;
    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        addViews();
        addEvent();
    }

    private void addEvent() {
        btnClose.setOnClickListener(view -> processCloseActivity());
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder= new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_say_yes, (dialog, i) -> finish());
        builder.setNegativeButton(R.string.str_say_no, (dialog, i) -> dialog.cancel());
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addViews() {
        edtSalary = findViewById(R.id.edtSalary);
        edtDependents = findViewById(R.id.edtDependents);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtAmountTax = findViewById(R.id.txtAmountTax);
        btnClose = findViewById(R.id.btnClose);
    }

    public void doTaxSimple(View view) {
        String strSalary = edtSalary.getText().toString().trim();
        if (strSalary.isEmpty()) {
            edtSalary.setError("Please enter salary");
            return;
        }
        int salary = Integer.parseInt(strSalary);
        int tax = getAmountTaxSimple(salary);
        int netSalary = salary - tax;

        txtAmountTax.setText(String.valueOf(tax));
        txtNetSalary.setText(String.valueOf(netSalary));
    }

    public void doTaxFull(View view) {
        String strSalary = edtSalary.getText().toString().trim();
        if (strSalary.isEmpty()) {
            edtSalary.setError("Please enter salary");
            return;
        }
        int salary = Integer.parseInt(strSalary);

        String strDependents = edtDependents.getText().toString().trim();
        int dependents = parseDependents(strDependents);

        double insurance = salary * 0.105;
        int tax = getAmountTaxFull(salary, dependents);
        int netSalary = salary - (int) insurance - tax;

        txtAmountTax.setText(String.valueOf(tax));
        txtNetSalary.setText(String.valueOf(netSalary));
    }

    private int parseDependents(String value) {
        if (value.isEmpty()) return 0;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    int getAmountTaxSimple(int salary) {
        if (salary <= 0) return 0;
        double tax;

        if (salary <= 5000000) {
            tax = salary * 0.05;
        } else if (salary <= 10000000) {
            tax = 5000000 * 0.05 + (salary - 5000000) * 0.10;
        } else if (salary <= 18000000) {
            tax = 5000000 * 0.05 + 5000000 * 0.10 + (salary - 10000000) * 0.15;
        } else if (salary <= 32000000) {
            tax = 5000000 * 0.05 + 5000000 * 0.10 + 8000000 * 0.15 + (salary - 18000000) * 0.20;
        } else if (salary <= 52000000) {
            tax = 5000000 * 0.05 + 5000000 * 0.10 + 8000000 * 0.15 + 14000000 * 0.20 + (salary - 32000000) * 0.25;
        } else if (salary <= 80000000) {
            tax = 5000000 * 0.05 + 5000000 * 0.10 + 8000000 * 0.15 + 14000000 * 0.20 + 20000000 * 0.25 + (salary - 52000000) * 0.30;
        } else {
            tax = 5000000 * 0.05 + 5000000 * 0.10 + 8000000 * 0.15 + 14000000 * 0.20 + 20000000 * 0.25 + 28000000 * 0.30 + (salary - 80000000) * 0.35;
        }
        return (int) tax;
    }

    int getAmountTaxFull(int salary, int dependents) {
        // Luật Thuế TNCN số 109/2025/QH15:
        // Giảm trừ bản thân: 15.500.000đ/tháng
        double personalDeduction = 15500000;
        // Giảm trừ người phụ thuộc: 6.200.000đ/người/tháng
        double dependentDeduction = dependents * 6200000.0;
        // Bảo hiểm bắt buộc: BHXH 8%, BHYT 1.5%, BHTN 1% = 10.5%
        double insurance = salary * 0.105;

        double taxableIncome = salary - personalDeduction - dependentDeduction - insurance;
        if (taxableIncome <= 0) return 0;

        return getAmountTaxSimple((int) taxableIncome);
    }
}
