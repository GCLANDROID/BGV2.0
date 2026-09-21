package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.geniusbgv.bgv.R;

public class AddressVerficationOptionActivity extends AppCompatActivity implements View.OnClickListener {
    LinearLayout lnPresentAddress,lnPermanentAddress,lnOthers;
    ImageView imgBack,imgHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.addressverfication_option_activity);
        initView();

    }
    private void initView(){
        lnPermanentAddress=(LinearLayout)findViewById(R.id.lnPermanentAddress);
        lnPresentAddress=(LinearLayout)findViewById(R.id.lnPresentAddress);
        lnOthers=(LinearLayout)findViewById(R.id.lnOthers);
        imgBack=(ImageView)findViewById(R.id.imgBack);
        imgHome=(ImageView)findViewById(R.id.imgHome);
        lnPermanentAddress.setOnClickListener(this);
        lnPresentAddress.setOnClickListener(this);
        imgBack.setOnClickListener(this);
        imgHome.setOnClickListener(this);
        lnOthers.setOnClickListener(this);
    }
    @Override
    public void onClick(View v) {
        if (v == lnPermanentAddress) {
            Intent intent = new Intent(AddressVerficationOptionActivity.this, AddressVerficationFormActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("verficationoption","Permanent Address");
            intent.putExtra("addressTypeID",1);
            startActivity(intent);
        }else if (v==lnPresentAddress){
            Intent intent = new Intent(AddressVerficationOptionActivity.this, AddressVerficationFormActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("verficationoption","Present Address");
            intent.putExtra("addressTypeID",0);
            startActivity(intent);
        }else if (v==lnOthers){
            Intent intent = new Intent(AddressVerficationOptionActivity.this, AddressVerficationFormActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("verficationoption","Others Address");
            intent.putExtra("addressTypeID",2);
            startActivity(intent);
        }else if (v==imgHome){
            Intent intent = new Intent(AddressVerficationOptionActivity.this, CandidateDashboardActivity.class);
            startActivity(intent);
            finish();
        }else if (v==imgBack){
            onBackPressed();
        }
    }
}
