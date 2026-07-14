package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.geniusbgv.bgv.R;

public class LoginDashboardActivity extends AppCompatActivity {
    LinearLayout llUserID,llQRCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_dashboard);
        initView();
        onClick();
    }
    private void initView(){
        llUserID=(LinearLayout)findViewById(R.id.llUserID);
        llQRCode=(LinearLayout)findViewById(R.id.llQRCode);

    }

    private void onClick(){
        llUserID.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginDashboardActivity.this,LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        llQRCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginDashboardActivity.this,QRCodeScannerActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}