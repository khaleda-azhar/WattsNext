package com.example.wattsnext;

import android.os.Bundle;

import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;


public class BillDetailActivity extends BaseActivity {

    TextView tvDetailMonth, tvDetailUnit, tvDetailTotalCharges, tvDetailRebate, tvDetailFinalCost;
    Button btnEdit, btnDelete, btnBackList;

    DatabaseHelper myDb;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);
        setTitle("Watt's Next");

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnit = findViewById(R.id.tvDetailUnit);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBackList = findViewById(R.id.btnBackList);

        myDb = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("billId", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill record not found", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            loadBillDetails();
        }

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(BillDetailActivity.this, EditBillActivity.class);
                intent.putExtra("billId", billId);
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete();
            }
        });

        btnBackList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1) {
            loadBillDetails();
        }
    }

    private void loadBillDetails() {
        Cursor cursor = myDb.getBillById(billId);

        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT));
            double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL_CHARGES));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL_COST));

            tvDetailMonth.setText("Month: " + month);
            tvDetailUnit.setText("Unit Used: " + unit + " kWh");
            tvDetailTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
            tvDetailRebate.setText(String.format("Rebate: %.0f%%", rebate));
            tvDetailFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
        } else {
            Toast.makeText(this, "No details found", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private void confirmDelete() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Bill");
        builder.setMessage("Are you sure you want to delete this bill record?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                boolean isDeleted = myDb.deleteBill(billId);

                if (isDeleted) {
                    Toast.makeText(BillDetailActivity.this, "Bill deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(BillDetailActivity.this, "Failed to delete bill", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });

        builder.show();
    }
}