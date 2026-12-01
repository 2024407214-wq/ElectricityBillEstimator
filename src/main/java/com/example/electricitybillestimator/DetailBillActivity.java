package com.example.electricitybillestimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailBillActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText editDetailUnit, editDetailRebate;
    TextView tvDetailTotal, tvDetailFinal;
    Button btnUpdate, btnDelete, btnBack;
    DataHelper dbHelper;
    int billId;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_bill);
        setTitle("Bill Details");

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editDetailUnit = findViewById(R.id.editDetailUnit);
        editDetailRebate = findViewById(R.id.editDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills WHERE id = " + billId, null);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double unit = cursor.getDouble(2);
            double rebate = cursor.getDouble(3);
            double totalCharges = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerDetailMonth.setSelection(i);
                    break;
                }
            }
            editDetailUnit.setText(String.valueOf(unit));
            editDetailRebate.setText(String.valueOf(rebate));
            tvDetailTotal.setText(String.format("Total Charges: RM %.2f", totalCharges));
            tvDetailFinal.setText(String.format("Final Cost After Rebate: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateBill() {
        String unitStr = editDetailUnit.getText().toString().trim();
        String rebateStr = editDetailRebate.getText().toString().trim();

        if (TextUtils.isEmpty(unitStr) || TextUtils.isEmpty(rebateStr)) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        double unit = Double.parseDouble(unitStr);
        double rebate = Double.parseDouble(rebateStr);

        if (unit < 1 || unit > 1000) {
            editDetailUnit.setError("Unit must be between 1 and 1000 kWh");
            return;
        }
        if (rebate < 0 || rebate > 5) {
            editDetailRebate.setError("Rebate must be between 0% and 5%");
            return;
        }

        double totalCharges = MainActivity.calculateTariff(unit);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));
        String month = spinnerDetailMonth.getSelectedItem().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE bills SET month='" + month + "', unit=" + unit +
                ", rebate=" + rebate + ", total_charges=" + totalCharges +
                ", final_cost=" + finalCost + " WHERE id=" + billId);

        Toast.makeText(this, "Bill successfully updated!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.execSQL("DELETE FROM bills WHERE id = " + billId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}