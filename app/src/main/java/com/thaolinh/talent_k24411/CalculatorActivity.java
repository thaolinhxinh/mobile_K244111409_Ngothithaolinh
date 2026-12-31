package com.thaolinh.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculatorActivity extends AppCompatActivity {
    private TextView txtFormula;
    private TextView txtExpression;
    private TextView txtMemoryStatus;

    private double memoryValue = 0.0;
    private double firstOperand = 0.0;
    private String currentOperator = "";
    private boolean isNewInput = true;
    private boolean isResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        addViews();
    }

    private void addViews() {
        txtFormula = findViewById(R.id.txtFormula);
        txtExpression = findViewById(R.id.txtExpression);
        txtMemoryStatus = findViewById(R.id.txtMemoryStatus);
        updateMemoryStatus();
    }

    public void InputData(View view) {
        if (!(view instanceof Button)) return;
        Button btnClicked = (Button) view;
        String inputStr = btnClicked.getText().toString();
        String currentText = txtFormula.getText().toString();

        if (isErrorState(currentText) || isResultDisplayed || isNewInput) {
            if (inputStr.equals(".")) {
                txtFormula.setText("0.");
            } else {
                txtFormula.setText(inputStr);
            }
            isNewInput = false;
            isResultDisplayed = false;
        } else {
            if (inputStr.equals(".")) {
                if (!currentText.contains(".")) {
                    txtFormula.setText(currentText + ".");
                }
            } else {
                if (currentText.equals("0")) {
                    txtFormula.setText(inputStr);
                } else {
                    txtFormula.setText(currentText + inputStr);
                }
            }
        }
    }

    public void onOperatorClick(View view) {
        if (!(view instanceof Button)) return;
        Button btn = (Button) view;
        String op = btn.getText().toString();
        double currentVal = getCurrentDisplayValue();

        if (!currentOperator.isEmpty() && !isNewInput) {
            double result = calculate(firstOperand, currentVal, currentOperator);
            firstOperand = result;
            txtFormula.setText(formatResult(result));
        } else {
            firstOperand = currentVal;
        }

        currentOperator = op;
        isNewInput = true;
        isResultDisplayed = false;
        txtExpression.setText(formatResult(firstOperand) + " " + currentOperator);
    }

    public void onEqualClick(View view) {
        if (currentOperator.isEmpty()) return;

        double secondOperand = getCurrentDisplayValue();

        if ((currentOperator.equals("÷") || currentOperator.equals("/")) && secondOperand == 0) {
            txtFormula.setText("Cannot divide by zero");
            txtExpression.setText(formatResult(firstOperand) + " ÷ 0 =");
            isNewInput = true;
            isResultDisplayed = true;
            currentOperator = "";
            return;
        }

        double result = calculate(firstOperand, secondOperand, currentOperator);
        txtExpression.setText(formatResult(firstOperand) + " " + currentOperator + " " + formatResult(secondOperand) + " =");
        txtFormula.setText(formatResult(result));

        firstOperand = result;
        isNewInput = true;
        isResultDisplayed = true;
        currentOperator = "";
    }

    public void onSpecialFuncClick(View view) {
        if (!(view instanceof Button)) return;
        Button btn = (Button) view;
        String func = btn.getText().toString();
        double val = getCurrentDisplayValue();

        switch (func) {
            case "+/-":
                val = -val;
                break;
            case "%":
                val = val / 100.0;
                break;
            case "1/x":
                if (val == 0) {
                    txtFormula.setText("Cannot divide by zero");
                    isNewInput = true;
                    return;
                }
                val = 1.0 / val;
                break;
            case "x²":
            case "x^2":
                val = val * val;
                break;
            case "√x":
            case "sqrt":
                if (val < 0) {
                    txtFormula.setText("Invalid input");
                    isNewInput = true;
                    return;
                }
                val = Math.sqrt(val);
                break;
        }

        txtFormula.setText(formatResult(val));
        isNewInput = true;
    }

    public void clearData(View view) {
        txtFormula.setText("0");
        txtExpression.setText("");
        firstOperand = 0.0;
        currentOperator = "";
        isNewInput = true;
        isResultDisplayed = false;
    }

    public void onClearEntryClick(View view) {
        txtFormula.setText("0");
        isNewInput = true;
    }

    public void backDel(View view) {
        String currentText = txtFormula.getText().toString();

        if (isErrorState(currentText) || isResultDisplayed) {
            clearData(view);
            return;
        }

        if (currentText.length() > 1) {
            String updatedText = currentText.substring(0, currentText.length() - 1);
            if (updatedText.equals("-") || updatedText.isEmpty()) {
                updatedText = "0";
                isNewInput = true;
            }
            txtFormula.setText(updatedText);
        } else {
            txtFormula.setText("0");
            isNewInput = true;
        }
    }

    public void onMemoryClick(View view) {
        if (!(view instanceof Button)) return;
        Button btn = (Button) view;
        String memFunc = btn.getText().toString();
        double currentVal = getCurrentDisplayValue();

        switch (memFunc) {
            case "MC":
                memoryValue = 0.0;
                Toast.makeText(this, "Memory Cleared", Toast.LENGTH_SHORT).show();
                break;
            case "MR":
                txtFormula.setText(formatResult(memoryValue));
                isNewInput = true;
                Toast.makeText(this, "Memory Recalled", Toast.LENGTH_SHORT).show();
                break;
            case "M+":
                memoryValue += currentVal;
                Toast.makeText(this, "Added to Memory", Toast.LENGTH_SHORT).show();
                break;
            case "M-":
                memoryValue -= currentVal;
                Toast.makeText(this, "Subtracted from Memory", Toast.LENGTH_SHORT).show();
                break;
            case "MS":
                memoryValue = currentVal;
                Toast.makeText(this, "Saved to Memory", Toast.LENGTH_SHORT).show();
                break;
            case "M":
                Toast.makeText(this, "Memory: " + formatResult(memoryValue), Toast.LENGTH_SHORT).show();
                break;
        }
        updateMemoryStatus();
    }

    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "×":
            case "x":
            case "*":
                return a * b;
            case "÷":
            case "/":
                return b == 0 ? 0 : a / b;
            default:
                return b;
        }
    }

    private double getCurrentDisplayValue() {
        try {
            String str = txtFormula.getText().toString();
            if (isErrorState(str)) return 0.0;
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private boolean isErrorState(String str) {
        return str.equals("Cannot divide by zero") || str.equals("Invalid input") || str.equals("Error");
    }

    private String formatResult(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) {
            return "Error";
        }
        BigDecimal bd = BigDecimal.valueOf(val).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
        String str = bd.toPlainString();
        if (str.endsWith(".0")) {
            str = str.substring(0, str.length() - 2);
        }
        return str;
    }

    private void updateMemoryStatus() {
        if (txtMemoryStatus != null) {
            txtMemoryStatus.setVisibility(memoryValue != 0.0 ? View.VISIBLE : View.GONE);
        }
    }
}
