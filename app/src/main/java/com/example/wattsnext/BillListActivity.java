package com.example.wattsnext;

import android.os.Bundle;

import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class BillListActivity extends BaseActivity {

    ListView listViewBills;
    Button btnBackHome;
    DatabaseHelper myDb;
    ArrayList<String> billList;
    ArrayList<Integer> billIdList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);
        setTitle("Watt's Next");

        listViewBills = findViewById(R.id.listViewBills);
        btnBackHome = findViewById(R.id.btnBackHome);

        myDb = new DatabaseHelper(this);

        loadBills();

        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                int selectedBillId = billIdList.get(position);

                Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
                intent.putExtra("billId", selectedBillId);
                startActivity(intent);
            }
        });

        btnBackHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }
    private void loadBills() {
        billList = myDb.getAllBillsForList();
        billIdList = myDb.getAllBillIds();

        if (billList.size() == 0) {
            Toast.makeText(this, "No saved bills found", Toast.LENGTH_SHORT).show();
        }

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
    }
}