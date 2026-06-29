package com.example.scientificcalculator;

import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MatrixActivity extends AppCompatActivity {

    private int size = 2;
    private EditText[][] matA, matB;
    private LinearLayout matAContainer, matBContainer;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matrix);

        Spinner spinSize = findViewById(R.id.spinSize);
        matAContainer = findViewById(R.id.matAContainer);
        matBContainer = findViewById(R.id.matBContainer);
        tvResult = findViewById(R.id.tvMatResult);

        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"2x2", "3x3", "4x4"});
        spinSize.setAdapter(ad);

        spinSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                size = pos + 2;
                buildMatrices();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        findViewById(R.id.btnMatAdd).setOnClickListener(v -> compute("add"));
        findViewById(R.id.btnMatSub).setOnClickListener(v -> compute("sub"));
        findViewById(R.id.btnMatMul).setOnClickListener(v -> compute("mul"));
        findViewById(R.id.btnMatDet).setOnClickListener(v -> compute("det"));

        buildMatrices();
    }

    private void buildMatrices() {
        matA = createGrid(matAContainer);
        matB = createGrid(matBContainer);
    }

    private EditText[][] createGrid(LinearLayout container) {
        container.removeAllViews();
        EditText[][] grid = new EditText[size][size];
        for (int i = 0; i < size; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < size; j++) {
                EditText et = new EditText(this);
                et.setInputType(InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL |
                        InputType.TYPE_NUMBER_FLAG_SIGNED);
                et.setWidth(150);
                et.setGravity(Gravity.CENTER);
                et.setTextColor(0xFFFFFFFF);
                grid[i][j] = et;
                row.addView(et);
            }
            container.addView(row);
        }
        return grid;
    }

    private double[][] readMatrix(EditText[][] m) {
        double[][] mat = new double[size][size];
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++) {
                String s = m[i][j].getText().toString();
                mat[i][j] = s.isEmpty() ? 0 : Double.parseDouble(s);
            }
        return mat;
    }

    private void compute(String op) {
        try {
            double[][] a = readMatrix(matA);
            double[][] b = readMatrix(matB);
            double[][] r = new double[size][size];

            switch (op) {
                case "add":
                    for (int i = 0; i < size; i++)
                        for (int j = 0; j < size; j++) r[i][j] = a[i][j] + b[i][j];
                    tvResult.setText(matToString(r)); break;
                case "sub":
                    for (int i = 0; i < size; i++)
                        for (int j = 0; j < size; j++) r[i][j] = a[i][j] - b[i][j];
                    tvResult.setText(matToString(r)); break;
                case "mul":
                    for (int i = 0; i < size; i++)
                        for (int j = 0; j < size; j++)
                            for (int k = 0; k < size; k++) r[i][j] += a[i][k] * b[k][j];
                    tvResult.setText(matToString(r)); break;
                case "det":
                    tvResult.setText("det(A) = " + determinant(a, size) +
                            "\ndet(B) = " + determinant(b, size));
                    break;
            }
        } catch (Exception e) {
            tvResult.setText("Error: " + e.getMessage());
        }
    }

    private String matToString(double[][] m) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            for (double v : row) sb.append(String.format("%8.2f", v));
            sb.append("\n");
        }
        return sb.toString();
    }

    private double determinant(double[][] m, int n) {
        if (n == 1) return m[0][0];
        if (n == 2) return m[0][0]*m[1][1] - m[0][1]*m[1][0];
        double det = 0;
        for (int p = 0; p < n; p++) {
            double[][] sub = new double[n-1][n-1];
            for (int i = 1; i < n; i++) {
                int c = 0;
                for (int j = 0; j < n; j++) {
                    if (j == p) continue;
                    sub[i-1][c++] = m[i][j];
                }
            }
            det += Math.pow(-1, p) * m[0][p] * determinant(sub, n-1);
        }
        return det;
    }
}