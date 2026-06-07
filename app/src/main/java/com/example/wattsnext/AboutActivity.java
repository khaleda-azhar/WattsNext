package com.example.wattsnext;

import android.os.Bundle;

import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;


public class AboutActivity extends BaseActivity {

    TextView tvGithubUrl;
    Button btnBackAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle("Watt's Next");

        tvGithubUrl = findViewById(R.id.tvGithubUrl);
        btnBackAbout = findViewById(R.id.btnBackAbout);

        tvGithubUrl.setMovementMethod(LinkMovementMethod.getInstance());

        btnBackAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}