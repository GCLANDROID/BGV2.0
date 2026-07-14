package com.geniusbgv.bgv.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.AnsReportActivity;
import com.geniusbgv.bgv.model.FeedBackReportModule;

import java.util.ArrayList;

//import io.reactivex.annotations.NonNull;


public class FeedBackReportAdapter extends RecyclerView.Adapter<FeedBackReportAdapter.MyViewHolder> {
    ArrayList<FeedBackReportModule>itemList=new ArrayList<>();
    Context context;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.feedback_report_raw,viewGroup,false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        myViewHolder.tvDate.setText(itemList.get(i).getDate());
        myViewHolder.tvTime.setText(itemList.get(i).getTime());
        myViewHolder.tvClientName.setText(itemList.get(i).getClintName());

        myViewHolder.tvContactPerson.setText(itemList.get(i).getCpName());
        myViewHolder.tvEmailId.setText(itemList.get(i).getCpEmail());
        myViewHolder.tvPhnNumber.setText(itemList.get(i).getCpMob());
        myViewHolder.tvAddress.setText(itemList.get(i).getAddress());
        myViewHolder.llFeedBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(context, AnsReportActivity.class);
                intent.putExtra("grpId",itemList.get(i).getGrpAnswer());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });

        myViewHolder.tvRemark.setText(itemList.get(i).getRemark());
        if (itemList.get(i).getRemark().equals("")){
            myViewHolder.llRemark.setVisibility(View.GONE);
        }else {
            myViewHolder.llRemark.setVisibility(View.VISIBLE);
        }

        myViewHolder.tvRating.setText(itemList.get(i).getAverageRating());






    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate,tvClientName,tvTime,tvContactPerson,tvEmailId,tvPhnNumber,tvAddress,tvRemark,tvRating;
        LinearLayout llClient,llDate,llFeedBack,llRemark;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            llClient=(LinearLayout)itemView.findViewById(R.id.llClient);
            tvDate=(TextView)itemView.findViewById(R.id.tvDate);
            tvClientName=(TextView)itemView.findViewById(R.id.tvClientName);
            tvTime=(TextView)itemView.findViewById(R.id.tvTime);
            tvContactPerson=(TextView)itemView.findViewById(R.id.tvContactPerson);
            tvEmailId=(TextView)itemView.findViewById(R.id.tvEmailId);
            tvPhnNumber=(TextView)itemView.findViewById(R.id.tvPhnNumber);
            tvAddress=(TextView)itemView.findViewById(R.id.tvAddress);
            tvRemark=(TextView)itemView.findViewById(R.id.tvRemark);

            llDate=(LinearLayout)itemView.findViewById(R.id.llDate);
            llFeedBack=(LinearLayout)itemView.findViewById(R.id.llFeedBack);
            llRemark=(LinearLayout)itemView.findViewById(R.id.llRemark);
            tvRating=(TextView)itemView.findViewById(R.id.tvRating);



        }
    }

    public FeedBackReportAdapter(ArrayList<FeedBackReportModule> itemList, Context context) {
        this.itemList = itemList;
        this.context = context;
    }
}
