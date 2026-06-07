package com.example.wattsnext;

import android.os.Bundle;

import android.database.Cursor;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.view.ViewGroup;


public class EditBillActivity extends BaseActivity {

    Spinner spinnerEditMonth;
    EditText etEditUnit;
    SeekBar seekBarEditRebate;
    TextView tvEditRebate;
    Button btnUpdateBill, btnCancelEdit;

    DatabaseHelper myDb;
    int billId;
    int rebatePercentage = 0;

    String[] months = {
            "Choose month",
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);
        setTitle("Watt's Next");

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnit = findViewById(R.id.etEditUnit);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebate = findViewById(R.id.tvEditRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        myDb = new DatabaseHelper(this);

        setupMonthSpinner();
        setupRebateSeekBar();

        billId = getIntent().getIntExtra("billId", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill record not found", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            loadCurrentBill();
        }

        btnUpdateBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateBill();
            }
        });

        btnCancelEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void setupMonthSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                months
        ) {
            @Override
            public boolean isEnabled(int position) {
                // Disable the first item, which is "Choose month"
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;

                if (position == 0) {
                    textView.setTextColor(Color.GRAY);
                } else {
                    textView.setTextColor(Color.BLACK);
                }

                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(adapter);
    }

    private void setupRebateSeekBar() {
        seekBarEditRebate.setMax(5);

        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercentage = progress;
                tvEditRebate.setText("Rebate: " + rebatePercentage + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Not used
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Not used
            }
        });
    }

    private void loadCurrentBill() {
        Cursor cursor = myDb.getBillById(billId);

        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT));
            int rebate = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));

            etEditUnit.setText(String.valueOf(unit));

            int monthPosition = getMonthPosition(month);
            spinnerEditMonth.setSelection(monthPosition);

            rebatePercentage = rebate;
            seekBarEditRebate.setProgress(rebatePercentage);
            tvEditRebate.setText("Rebate: " + rebatePercentage + "%");
        } else {
            Toast.makeText(this, "Bill details not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private int getMonthPosition(String month) {
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(month)) {
                return i;
            }
        }

        return 0;
    }

    private void updateBill() {
        String unitText = etEditUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            etEditUnit.setError("Please enter electricity unit used");
            etEditUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1) {
            etEditUnit.setError("Unit used must be at least 1 kWh");
            etEditUnit.requestFocus();
            return;
        }

        if (unit > 1000) {
            etEditUnit.setError("Unit used cannot exceed 1000 kWh");
            etEditUnit.requestFocus();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();

        if (month.equals("Choose month")) {
            Toast.makeText(this, "Please choose a month", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalCharges = calculateTotalCharges(unit);
        double finalCost = totalCharges - (totalCharges * rebatePercentage / 100);

        boolean isUpdated = myDb.updateBill(
                billId,
                month,
                unit,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (isUpdated) {
            Toast.makeText(this, "Bill updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update bill", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateTotalCharges(int unit) {
        double total = 0.0;

        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        return total;
    }
}