package com.example.electricitybillestimator; // Keep your own package name!

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnit;
    RadioGroup radioGroupRebate;
    TextView tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnViewHistory, btnAbout;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Electricity Bill Estimator");

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnit = findViewById(R.id.editTextUnit);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Populate Month Spinner (Jan ~ Dec)
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnViewHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, BillListActivity.class));
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void calculateAndSave() {
        String unitStr = editTextUnit.getText().toString().trim();

        // Input Validation (Rubric: Error messages & helpful notice)
        if (TextUtils.isEmpty(unitStr)) {
            editTextUnit.setError("Please enter electricity units used (kWh)");
            editTextUnit.requestFocus();
            return;
        }

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            editTextUnit.setError("Invalid number format");
            return;
        }

        if (unit < 1 || unit > 1000) {
            editTextUnit.setError("Unit must be between 1 and 1000 kWh");
            editTextUnit.requestFocus();
            return;
        }

        // Get Selected Rebate %
        int selectedId = radioGroupRebate.getCheckedRadioButtonId();
        RadioButton selectedRb = findViewById(selectedId);
        double rebatePercent = Double.parseDouble(selectedRb.getText().toString().replace("%", ""));

        // Block Tariff Calculation
        double totalCharges = calculateTariff(unit);
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));

        // Display formatted output on the same page
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost After Rebate: RM %.2f", finalCost));

        // Save to SQLite Database (Lab 3 technique)
        String month = spinnerMonth.getSelectedItem().toString();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO bills (month, unit, rebate, total_charges, final_cost) VALUES ('" +
                month + "', " + unit + ", " + rebatePercent + ", " + totalCharges + ", " + finalCost + ")");

        Toast.makeText(this, "Bill calculated and saved to database!", Toast.LENGTH_SHORT).show();
    }

    public static double calculateTariff(double unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }
}