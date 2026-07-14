package com.geniusbgv.bgv.activity.cifform;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.AppData;

public class DocumentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document);
        int pos=getIntent().getIntExtra("pos",0);
        AppData.docpos=pos;
        onBackPressed();



    }


}
