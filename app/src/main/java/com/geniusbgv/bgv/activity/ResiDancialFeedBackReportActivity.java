package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.fargment.PoliticalFragment;
import com.geniusbgv.bgv.fargment.PresentAddReportFragment;
import com.geniusbgv.bgv.fargment.PresentPicFragment;
import com.geniusbgv.bgv.fargment.Report1Fragment;
import com.geniusbgv.bgv.fargment.Report2Fragment;
import com.geniusbgv.bgv.fargment.Report3Fragment;
import com.geniusbgv.bgv.utility.PrefManager;

public class ResiDancialFeedBackReportActivity extends AppCompatActivity {
    ImageView imgBack,imgHome;
    Fragment fragment,fragment2,fargment3;
    PrefManager prefManager;
    TextView tvReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resi_dancial_feed_back_report);
        initialize();
        onClick();
    }
    private void initialize(){
        prefManager=new PrefManager(ResiDancialFeedBackReportActivity.this);
        imgBack=(ImageView)findViewById(R.id.imgBack);
        imgHome=(ImageView)findViewById(R.id.imgHome);

        String candid=getIntent().getStringExtra("candidateid");
        String canname=getIntent().getStringExtra("canname");
        prefManager.saveCandId(candid);
        prefManager.saveCandName(canname);
        tvReport=(TextView)findViewById(R.id.tvReport);
        loadfirstFragment();

    }


    private void loadfirstFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fragment=new Report1Fragment();
        transaction.replace(R.id.frameLayout, fragment);
        transaction.commit();
        tvReport.setText("Permanent Address Report");


    }

    public  void load2ndFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fragment2=new Report2Fragment();
        transaction.replace(R.id.frameLayout, fragment2);
        transaction.commit();
        tvReport.setText("Family Details Report");


    }


    public  void load3rdFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fargment3=new Report3Fragment();
        transaction.replace(R.id.frameLayout, fargment3);
        transaction.commit();
        tvReport.setText("Premanent Address image(s) Report");


    }


    public  void loadPresentAddFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fargment3=new PresentAddReportFragment();
        transaction.replace(R.id.frameLayout, fargment3);
        transaction.commit();
        tvReport.setText("Present Address Report");


    }


    public  void loadPresentPicFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fargment3=new PresentPicFragment();
        transaction.replace(R.id.frameLayout, fargment3);
        transaction.commit();
        tvReport.setText("Present Address image(s) Report");


    }

    public  void loadPoliticalFragment() {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        fargment3=new PoliticalFragment();
        transaction.replace(R.id.frameLayout, fargment3);
        transaction.commit();
        tvReport.setText("Political or Trade Union Report");


    }

    private void onClick(){
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(ResiDancialFeedBackReportActivity.this,UserDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

}
