package com.example.wattsnext;

import android.os.Bundle;

import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.graphics.Color;
import android.view.ViewGroup;

public class MainActivity extends BaseActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekBarRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnSaveBill, btnClear, btnViewBills, btnAbout;

    DatabaseHelper myDb;

    int rebatePercentage = 0;
    String currentMonth = "";
    int currentUnit = 0;
    double currentTotalCharges = 0.0;
    double currentFinalCost = 0.0;
    boolean hasCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("WattsNext");

        myDb = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSaveBill = findViewById(R.id.btnSaveBill);
        btnClear = findViewById(R.id.btnClear);
        btnViewBills = findViewById(R.id.btnViewBills);
        btnAbout = findViewById(R.id.btnAbout);

        setupMonthSpinner();
        setupRebateSeekBar();

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        btnSaveBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBill();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clearForm();
            }
        });

        btnViewBills.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, BillListActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setupMonthSpinner() {
        String[] months = {
                "Choose month",
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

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
                    // Make "Choose month" look disabled
                    textView.setTextColor(Color.GRAY);
                } else {
                    textView.setTextColor(Color.BLACK);
                }

                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);
    }

    private void setupRebateSeekBar() {
        seekBarRebate.setMax(5);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercentage = progress;
                tvRebate.setText("Rebate: " + rebatePercentage + "%");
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

    private void calculateBill() {
        String unitText = etUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            etUnit.setError("Please enter electricity unit used");
            etUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1) {
            etUnit.setError("Unit used must be at least 1 kWh");
            etUnit.requestFocus();
            return;
        }

        if (unit > 1000) {
            etUnit.setError("Unit used cannot exceed 1000 kWh");
            etUnit.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();

        if (month.equals("Choose month")) {
            Toast.makeText(this, "Please choose a month", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalCharges = calculateTotalCharges(unit);
        double finalCost = totalCharges - (totalCharges * rebatePercentage / 100);

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost After Rebate: RM %.2f", finalCost));

        currentMonth = month;
        currentUnit = unit;
        currentTotalCharges = totalCharges;
        currentFinalCost = finalCost;
        hasCalculated = true;

        Toast.makeText(this, "Bill calculated. Tap Save Bill if you want to save it.", Toast.LENGTH_SHORT).show();
    }

    private void saveBill() {
        if (!hasCalculated) {
            Toast.makeText(this, "Please calculate the bill first before saving", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isInserted = myDb.insertBill(
                currentMonth,
                currentUnit,
                currentTotalCharges,
                rebatePercentage,
                currentFinalCost
        );

        if (isInserted) {
            Toast.makeText(this, "Bill saved successfully", Toast.LENGTH_SHORT).show();
            hasCalculated = false;
        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        spinnerMonth.setSelection(0);
        etUnit.setText("");
        seekBarRebate.setProgress(0);

        rebatePercentage = 0;
        tvRebate.setText("Rebate: 0%");

        tvTotalCharges.setText("Total Charges: RM 0.00");
        tvFinalCost.setText("Final Cost After Rebate: RM 0.00");

        currentMonth = "";
        currentUnit = 0;
        currentTotalCharges = 0.0;
        currentFinalCost = 0.0;
        hasCalculated = false;

        etUnit.clearFocus();

        Toast.makeText(this, "Form cleared", Toast.LENGTH_SHORT).show();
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