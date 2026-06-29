package com.example.scientificcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private boolean isDegree = true;
    private Button btnDeg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        btnDeg = findViewById(R.id.btnDeg);

        setupButtons();
    }

    private void setupButtons() {
        // Number buttons
        int[] numIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int i = 0; i < numIds.length; i++) {
            final String num = String.valueOf(i);
            findViewById(numIds[i]).setOnClickListener(v -> append(num));
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> append("."));
        findViewById(R.id.btnAdd).setOnClickListener(v -> append("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> append("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> append("*"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> append("/"));
        findViewById(R.id.btnOpen).setOnClickListener(v -> append("("));
        findViewById(R.id.btnClose).setOnClickListener(v -> append(")"));
        findViewById(R.id.btnPow).setOnClickListener(v -> append("^"));
        findViewById(R.id.btnPi).setOnClickListener(v -> append("π"));
        findViewById(R.id.btnE).setOnClickListener(v -> append("e"));

        // Scientific
        findViewById(R.id.btnSin).setOnClickListener(v -> append("sin("));
        findViewById(R.id.btnCos).setOnClickListener(v -> append("cos("));
        findViewById(R.id.btnTan).setOnClickListener(v -> append("tan("));
        findViewById(R.id.btnSinh).setOnClickListener(v -> append("sinh("));
        findViewById(R.id.btnCosh).setOnClickListener(v -> append("cosh("));
        findViewById(R.id.btnTanh).setOnClickListener(v -> append("tanh("));
        findViewById(R.id.btnLog).setOnClickListener(v -> append("log("));
        findViewById(R.id.btnLn).setOnClickListener(v -> append("ln("));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> append("√("));
        findViewById(R.id.btnSq).setOnClickListener(v -> append("^2"));
        findViewById(R.id.btnFact).setOnClickListener(v -> append("!"));
        findViewById(R.id.btnAbs).setOnClickListener(v -> append("abs("));
        findViewById(R.id.btnInv).setOnClickListener(v -> append("1/("));
        findViewById(R.id.btnNpr).setOnClickListener(v -> append("nPr("));
        findViewById(R.id.btnNcr).setOnClickListener(v -> append("nCr("));

        // Clear / Delete / Equals
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            tvExpression.setText("");
            tvResult.setText("0");
        });

        findViewById(R.id.btnDel).setOnClickListener(v -> {
            String s = tvExpression.getText().toString();
            if (!s.isEmpty()) tvExpression.setText(s.substring(0, s.length() - 1));
        });

        findViewById(R.id.btnNeg).setOnClickListener(v -> append("-"));

        findViewById(R.id.btnEquals).setOnClickListener(v -> calculate());

        // Mode toggle
        btnDeg.setOnClickListener(v -> {
            isDegree = !isDegree;
            btnDeg.setText(isDegree ? "DEG" : "RAD");
        });

        // Matrix activity
        findViewById(R.id.btnMatrix).setOnClickListener(v ->
                startActivity(new Intent(this, MatrixActivity.class)));

        // Stats activity
        findViewById(R.id.btnStats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
    }

    private void append(String s) {
        tvExpression.append(s);
    }

    private void calculate() {
        try {
            String expr = tvExpression.getText().toString();
            expr = expr.replace("π", String.valueOf(Math.PI))
                    .replace("√", "sqrt");

            // Handle factorial
            expr = handleFactorial(expr);

            // Handle nPr and nCr — replace with computed numeric values
            expr = handlePermComb(expr);

            // Custom functions
            Function ln = new Function("ln", 1) {
                @Override public double apply(double... args) { return Math.log(args[0]); }
            };
            Function log10 = new Function("log", 1) {
                @Override public double apply(double... args) { return Math.log10(args[0]); }
            };
            Function sinFn = new Function("sin", 1) {
                @Override public double apply(double... args) {
                    return Math.sin(isDegree ? Math.toRadians(args[0]) : args[0]);
                }
            };
            Function cosFn = new Function("cos", 1) {
                @Override public double apply(double... args) {
                    return Math.cos(isDegree ? Math.toRadians(args[0]) : args[0]);
                }
            };
            Function tanFn = new Function("tan", 1) {
                @Override public double apply(double... args) {
                    return Math.tan(isDegree ? Math.toRadians(args[0]) : args[0]);
                }
            };
            Function sinhFn = new Function("sinh", 1) {
                @Override public double apply(double... args) { return Math.sinh(args[0]); }
            };
            Function coshFn = new Function("cosh", 1) {
                @Override public double apply(double... args) { return Math.cosh(args[0]); }
            };
            Function tanhFn = new Function("tanh", 1) {
                @Override public double apply(double... args) { return Math.tanh(args[0]); }
            };

            Expression e = new ExpressionBuilder(expr)
                    .functions(ln, log10, sinFn, cosFn, tanFn, sinhFn, coshFn, tanhFn)
                    .build();
            double result = e.evaluate();
            tvResult.setText(formatResult(result));
        } catch (Exception ex) {
            tvResult.setText("Error");
        }
    }

    private String formatResult(double r) {
        if (r == (long) r) return String.valueOf((long) r);
        return String.valueOf(r);
    }

    // Replace "n!" with the computed factorial number
    private String handleFactorial(String expr) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (c == '!') {
                int j = sb.length() - 1;
                while (j >= 0 && (Character.isDigit(sb.charAt(j)) || sb.charAt(j) == '.')) j--;
                String numStr = sb.substring(j + 1);
                sb.delete(j + 1, sb.length());
                long n = (long) Double.parseDouble(numStr);
                sb.append(factorial(n));
            } else sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private long factorial(long n) {
        long f = 1;
        for (long k = 2; k <= n; k++) f *= k;
        return f;
    }

    // Replace nPr(n,r) and nCr(n,r) with the actual computed numbers
    private String handlePermComb(String expr) {
        expr = replaceFunc(expr, "nPr", true);
        expr = replaceFunc(expr, "nCr", false);
        return expr;
    }

    private String replaceFunc(String expr, String name, boolean isPerm) {
        while (expr.contains(name + "(")) {
            int start = expr.indexOf(name + "(");
            int open = start + name.length();
            int depth = 0, end = -1;
            for (int i = open; i < expr.length(); i++) {
                if (expr.charAt(i) == '(') depth++;
                else if (expr.charAt(i) == ')') {
                    depth--;
                    if (depth == 0) { end = i; break; }
                }
            }
            if (end == -1) break;
            String inner = expr.substring(open + 1, end);
            String[] parts = inner.split(",");
            long n = (long) Double.parseDouble(parts[0].trim());
            long r = (long) Double.parseDouble(parts[1].trim());
            long val = isPerm ? perm(n, r) : comb(n, r);
            expr = expr.substring(0, start) + val + expr.substring(end + 1);
        }
        return expr;
    }

    private long perm(long n, long r) { return factorial(n) / factorial(n - r); }
    private long comb(long n, long r) { return factorial(n) / (factorial(r) * factorial(n - r)); }
}