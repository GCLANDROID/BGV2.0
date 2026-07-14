package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.PrefManager;

public class CaseDashboardActivity extends AppCompatActivity {

    LinearLayout llAdd,llManage;
    ImageView imgBack,imgHome;
    String userRole;
    PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case_dashboard);
        initView();
        onClick();
    }

    private void initView(){
        prefManager=new PrefManager(CaseDashboardActivity.this);
        llAdd=(LinearLayout)findViewById(R.id.llAdd);
        llManage=(LinearLayout)findViewById(R.id.llManage);

        imgBack=(ImageView)findViewById(R.id.imgBack);
        imgHome=(ImageView)findViewById(R.id.imgHome);


    }

    private void onClick(){
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent integer=new Intent(CaseDashboardActivity.this,ClientDashBoardActivity.class);
                startActivity(integer);
                finish();
            }
        });

        llAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent integer=new Intent(CaseDashboardActivity.this,AddCaseActivity.class);
                integer.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(integer);

            }
        });
        llManage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent integer=new Intent(CaseDashboardActivity.this,ManageCaseActivity.class);
                integer.putExtra("role",userRole);
                integer.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(integer);
            }
        });
    }


}
