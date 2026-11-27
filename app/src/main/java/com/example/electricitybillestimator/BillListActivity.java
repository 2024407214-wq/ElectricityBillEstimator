package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BillListActivity extends AppCompatActivity {

    ListView listViewBills;
    DataHelper dbHelper;
    String[] displayList;
    int[] billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);
        setTitle("Monthly Bill History");

        listViewBills = findViewById(R.id.listViewBills);
        dbHelper = new DataHelper(this);
        RefreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList(); // Automatically refreshes after edit or delete
    }

    public void RefreshList() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills", null);

        displayList = new String[cursor.getCount()];
        billIds = new int[cursor.getCount()];

        for (int i = 0; i < cursor.getCount(); i++) {
            cursor.moveToPosition(i);
            billIds[i] = cursor.getInt(0); // id
            String month = cursor.getString(1); // month
            double finalCost = cursor.getDouble(5); // final_cost
            displayList[i] = String.format("%s  -  RM %.2f", month, finalCost);
        }
        cursor.close();

        if (displayList.length == 0) {
            Toast.makeText(this, "No saved records found.", Toast.LENGTH_SHORT).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewBills.setAdapter(adapter);

        // Open Detail / Edit / Delete page when clicked
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(BillListActivity.this, DetailBillActivity.class);
            intent.putExtra("BILL_ID", billIds[position]);
            startActivity(intent);
        });
    }
}