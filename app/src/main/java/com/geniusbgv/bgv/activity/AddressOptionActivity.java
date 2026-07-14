package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.geniusbgv.bgv.R;

public class AddressOptionActivity extends AppCompatActivity {
    LinearLayout llPermanent, llPresent;
    ImageView imgPermanent, imgPresent;
    int perFlag = 0, preFlag = 0;
    LinearLayout llSubmit;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_option);
        initView();
        onClick();
    }

    private void initView() {
        llPermanent = (LinearLayout) findViewById(R.id.llPermanent);
        llPresent = (LinearLayout) findViewById(R.id.llPresent);
        imgPermanent = (ImageView) findViewById(R.id.imgPermanent);
        imgPresent = (ImageView) findViewById(R.id.imgPresent);
        llSubmit = (LinearLayout) findViewById(R.id.llSubmit);
        progressDialog=new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
    }

    private void onClick() {
        llPresent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgPresent.getVisibility()==View.GONE) {
                    imgPresent.setVisibility(View.VISIBLE);
                    preFlag = 1;
                }else {
                    imgPresent.setVisibility(View.GONE);
                    preFlag = 0;
                }
            }
        });

        llPermanent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgPermanent.getVisibility()==View.GONE) {
                    imgPermanent.setVisibility(View.VISIBLE);
                    perFlag = 1;
                }else {
                    imgPermanent.setVisibility(View.GONE);
                    perFlag = 0;
                }
            }
        });

        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preFlag == 1 && perFlag==1) {
                    progressDialog.show();
                    Intent intent=new Intent(AddressOptionActivity.this, AddressVerficationFormActivity.class);
                    intent.putExtra("both","1");
                    startActivity(intent);


                } else if (perFlag == 1 && preFlag==0) {
                    progressDialog.show();
                    Intent intent=new Intent(AddressOptionActivity.this, AddressVerficationFormActivity.class);
                    intent.putExtra("both","0");
                    startActivity(intent);
                } else if (preFlag == 1 && perFlag == 0) {
                    progressDialog.show();
                    Intent intent=new Intent(AddressOptionActivity.this,PresentAddressActivity.class);
                    startActivity(intent);
                } else {
                    Log.d("saikat","4");
                }
            }
        });
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        progressDialog.dismiss();
    }
}
