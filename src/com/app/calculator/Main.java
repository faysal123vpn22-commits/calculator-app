package com.app.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Main extends Activity {

    private EditText display;
    private StringBuilder currentInput = new StringBuilder();
    private Double firstOperand = null;
    private String pendingOperation = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(0xFF1E1E1E);

        TextView title = new TextView(this);
        title.setText("الآلة الحاسبة");
        title.setTextSize(24);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(0, 0, 0, 16);
        root.addView(title);

        display = new EditText(this);
        display.setTextSize(32);
        display.setTextColor(0xFFFFFFFF);
        display.setBackgroundColor(0xFF2D2D2D);
        display.setPadding(12, 12, 12, 12);
        display.setEnabled(false);
        display.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams displayParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 120);
        root.addView(display, displayParams);

        String[][] buttons = {
                {"C", "±", "%", "/"},
                {"7", "8", "9", "*"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ".", "=", ""}
        };

        for (String[] row : buttons) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setWeightSum(4f);

            for (String label : row) {
                Button btn = new Button(this);
                btn.setText(label);
                btn.setTextSize(20);
                btn.setTextColor(0xFFFFFFFF);
                btn.setBackgroundColor(label.equals("=") ? 0xFF4CAF50 :
                        (label.equals("C") ? 0xFFD32F2F : 0xFF3D3D3D));
                btn.setPadding(0, 16, 0, 16);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(4, 4, 4, 4);
                rowLayout.addView(btn, lp);

                final String value = label;
                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onButtonClick(value);
                    }
                });
            }
            root.addView(rowLayout);
        }

        setContentView(root);
    }

    private void onButtonClick(String value) {
        switch (value) {
            case "C":
                currentInput.setLength(0);
                firstOperand = null;
                pendingOperation = null;
                display.setText("");
                break;
            case "±":
                toggleSign();
                break;
            case "%":
                percent();
                break;
            case "=":
                calculateResult();
                break;
            case "+":
            case "-":
            case "*":
            case "/":
                setOperation(value);
                break;
            default:
                currentInput.append(value);
                display.setText(currentInput.toString());
                break;
        }
    }

    private void toggleSign() {
        String text = currentInput.toString();
        if (text.isEmpty()) return;
        if (text.startsWith("-")) {
            currentInput.delete(0, 1);
        } else {
            currentInput.insert(0, "-");
        }
        display.setText(currentInput.toString());
    }

    private void percent() {
        String text = currentInput.toString();
        if (text.isEmpty()) return;
        try {
            double val = Double.parseDouble(text) / 100.0;
            currentInput.setLength(0);
            currentInput.append(formatResult(val));
            display.setText(currentInput.toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "خطأ", Toast.LENGTH_SHORT).show();
        }
    }

    private void setOperation(String op) {
        String text = currentInput.toString();
        if (text.isEmpty()) return;
        try {
            firstOperand = Double.parseDouble(text);
            pendingOperation = op;
            currentInput.setLength(0);
            display.setText("");
        } catch (NumberFormatException e) {
            Toast.makeText(this, "خطأ", Toast.LENGTH_SHORT).show();
        }
    }

    private void calculateResult() {
        if (firstOperand == null || pendingOperation == null) return;
        String text = currentInput.toString();
        if (text.isEmpty()) return;
        try {
            double secondOperand = Double.parseDouble(text);
            double result;
            switch (pendingOperation) {
                case "+": result = firstOperand + secondOperand; break;
                case "-": result = firstOperand - secondOperand; break;
                case "*": result = firstOperand * secondOperand; break;
                case "/":
                    if (secondOperand == 0) {
                        Toast.makeText(this, "لا يمكن القسمة على صفر", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    result = firstOperand / secondOperand;
                    break;
                default: return;
            }
            currentInput.setLength(0);
            currentInput.append(formatResult(result));
            display.setText(currentInput.toString());
            firstOperand = null;
            pendingOperation = null;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "خطأ", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatResult(double val) {
        if (val == Math.floor(val) && !Double.isInfinite(val)) {
            return String.valueOf((long) val);
        }
        return String.valueOf(val);
    }
}