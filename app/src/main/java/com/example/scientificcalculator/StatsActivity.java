package com.example.scientificcalculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        EditText etData = findViewById(R.id.etData);
        TextView tvOut = findViewById(R.id.tvStatsResult);
        Button btnCalc = findViewById(R.id.btnCalcStats);

        btnCalc.setOnClickListener(v -> {
            try {
                String[] parts = etData.getText().toString().trim().split("[,\\s]+");
                double[] data = new double[parts.length];
                for (int i = 0; i < parts.length; i++)
                    data[i] = Double.parseDouble(parts[i]);

                double mean = mean(data);
                double median = median(data);
                double sd = stdDev(data, mean);
                double sum = sum(data);
                double variance = sd * sd;

                tvOut.setText(String.format(
                        "Count    : %d\n" +
                                "Sum      : %.4f\n" +
                                "Mean     : %.4f\n" +
                                "Median   : %.4f\n" +
                                "Variance : %.4f\n" +
                                "Std Dev  : %.4f\n" +
                                "Min      : %.4f\n" +
                                "Max      : %.4f",
                        data.length, sum, mean, median, variance, sd,
                        Arrays.stream(data).min().getAsDouble(),
                        Arrays.stream(data).max().getAsDouble()));
            } catch (Exception e) {
                tvOut.setText("Invalid input.\nUse format: 1,2,3,4 or 1 2 3 4");
            }
        });
    }

    private double sum(double[] d) {
        double s = 0;
        for (double x : d) s += x;
        return s;
    }

    private double mean(double[] d) {
        return sum(d) / d.length;
    }

    private double median(double[] d) {
        double[] c = d.clone();
        Arrays.sort(c);
        int n = c.length;
        return n % 2 == 0 ? (c[n/2 - 1] + c[n/2]) / 2.0 : c[n/2];
    }

    private double stdDev(double[] d, double mean) {
        double sum = 0;
        for (double x : d) sum += (x - mean) * (x - mean);
        return Math.sqrt(sum / d.length);
    }
}
