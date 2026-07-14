package com.geniusbgv.bgv.adapter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.AddressVerficationFormActivity;
import com.geniusbgv.bgv.activity.CheckingActivity;
import com.geniusbgv.bgv.model.CheckModel;

import java.util.ArrayList;


public class CheckAdapter extends RecyclerView.Adapter<CheckAdapter.MyViewHolder> {
    ArrayList<CheckModel> checkList = new ArrayList<>();
    Activity activity;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.check_raw, viewGroup, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {

        myViewHolder.tvVerificationName.setText(checkList.get(i).getVerificationType());
        myViewHolder.tvDocName.setText("Provided Document: " + checkList.get(i).getDocumentType());
        if (checkList.get(i).getVerificationType().equals("Reference Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_ref);
        }
        if (checkList.get(i).getVerificationType().equals("Global Database Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_globalcheck);
        }
        if (checkList.get(i).getVerificationType().equals("CIBIL Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_cibilcheck);
        }
        if (checkList.get(i).getVerificationType().equals("Identity Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_identitycheck);
        }
        if (checkList.get(i).getVerificationType().equals("Professional Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_professionalcheck);
        }
        if (checkList.get(i).getVerificationType().equals("Residential Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_residentialcheck);
        }
        if (checkList.get(i).getVerificationType().equals("OFAC Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_ofaccheck);
        }
        if (checkList.get(i).getVerificationType().equals("Educational Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_educational);
        }
        if (checkList.get(i).getVerificationType().equals("Court Record Check")) {
            myViewHolder.imgCheck.setImageResource(R.drawable.ic_court);
        }

        myViewHolder.tvDocStatus.setText("In-Sufficient");

        //Residetial check

        if (checkList.get(i).getVerificationType().equals("Residential Check")) {
            myViewHolder.llNOT.setVisibility(View.GONE);
            myViewHolder.llDocStatus.setVisibility(View.VISIBLE);
            myViewHolder.llFeedBack.setVisibility(View.VISIBLE);
            myViewHolder.llDocument.setVisibility(View.VISIBLE);


        } else {
            myViewHolder.llNOT.setVisibility(View.VISIBLE);
            myViewHolder.tvDocName.setTextColor(Color.parseColor("#e9e7e7"));
            myViewHolder.tvFeedBack.setTextColor(Color.parseColor("#e9e7e7"));
            myViewHolder.tvVerificationName.setTextColor(Color.parseColor("#e9e7e7"));
            myViewHolder.imgDoc.setVisibility(View.GONE);
            myViewHolder.switch_button.setVisibility(View.GONE);
            myViewHolder.llDocStatus.setVisibility(View.GONE);
            myViewHolder.tvSuf.setVisibility(View.GONE);
            myViewHolder.tvInSuf.setVisibility(View.GONE);
            myViewHolder.llFeedBack.setVisibility(View.GONE);
            myViewHolder.llDocument.setVisibility(View.GONE);

        }


        myViewHolder.imgDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((CheckingActivity)activity ).openOutBrowser(i);
            }
        });

        myViewHolder.llFeedBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                    Intent intent=new Intent(activity, AddressVerficationFormActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                    myViewHolder.tvFeed.setVisibility(View.VISIBLE);
                    myViewHolder.progress_bar.setVisibility(View.GONE);



            }
        });

        myViewHolder.switch_button.setTextOff("OFF");
        myViewHolder.switch_button.setTextOn("ON");
        myViewHolder.switch_button.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    myViewHolder.llFeedBack.setVisibility(View.VISIBLE);
                    myViewHolder.tvDocStatus.setVisibility(View.GONE);
                }else {
                    ((CheckingActivity)activity ).closeDialog(i);
                    myViewHolder.llFeedBack.setVisibility(View.GONE);
                    myViewHolder.tvDocStatus.setVisibility(View.VISIBLE);
                }
            }
        });

        if (checkList.get(i).getDocStatus().equals("Sufficient")){
            myViewHolder.switch_button.setChecked(true);
            myViewHolder.llDocStatus.setVisibility(View.VISIBLE);
            myViewHolder.tvDocStatus.setVisibility(View.GONE);
        }else {
            myViewHolder.switch_button.setChecked(false);
            myViewHolder.llDocStatus.setVisibility(View.GONE);
            myViewHolder.tvDocStatus.setVisibility(View.VISIBLE);
        }

        myViewHolder.imgCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((CheckingActivity)activity ).openDialog();
            }
        });



    }

    @Override
    public int getItemCount() {
        return checkList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvVerificationName, tvDocName, tvFeedBack,tvDocStatus,tvSuf,tvInSuf,tvFeed;
        ImageView imgCheck, imgDoc,imgCancel;
        LinearLayout llNOT,llDocStatus,llFeedBack,llDocument;
        Switch switch_button;
        ProgressBar progress_bar;
        LinearLayout llReport;



        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCheck = (ImageView) itemView.findViewById(R.id.imgCheck);
            imgDoc = (ImageView) itemView.findViewById(R.id.imgDoc);

            tvVerificationName = (TextView) itemView.findViewById(R.id.tvVerificationName);
            tvDocName = (TextView) itemView.findViewById(R.id.tvDocName);
            tvFeedBack = (TextView) itemView.findViewById(R.id.tvFeedBack);
            tvDocStatus=(TextView)itemView.findViewById(R.id.tvDocStatus);

            llNOT = (LinearLayout) itemView.findViewById(R.id.llNOT);
            switch_button=(Switch)itemView.findViewById(R.id.simpleSwitch);

            llDocStatus=(LinearLayout)itemView.findViewById(R.id.llDocStatus);

            imgCancel=(ImageView)itemView.findViewById(R.id.imgCancel);

            tvSuf=(TextView)itemView.findViewById(R.id.tvSuf);
            tvInSuf=(TextView)itemView.findViewById(R.id.tvInSuf);

            llFeedBack=(LinearLayout)itemView.findViewById(R.id.llFeedBack);
            llDocument=(LinearLayout)itemView.findViewById(R.id.llDocument);

            tvFeed=(TextView)itemView.findViewById(R.id.tvFeed);
            progress_bar=(ProgressBar)itemView.findViewById(R.id.progress_bar);



        }
    }

    public CheckAdapter(ArrayList<CheckModel> checkList, Activity activity) {
        this.checkList = checkList;
        this.activity = activity;
    }


}
