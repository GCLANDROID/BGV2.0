package com.geniusbgv.bgv.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.DocUploadActivity;
import com.geniusbgv.bgv.model.ManageCaseModel;

import java.util.ArrayList;


public class ManageCaseAdapter extends RecyclerView.Adapter<ManageCaseAdapter.MyViewHolder> {
    ArrayList<ManageCaseModel>itemList=new ArrayList<>();
    Context context;
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.manage_case_raw,viewGroup,false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, final int i) {
       myViewHolder.tvCanName.setText(itemList.get(i).getCanName());
       myViewHolder.tvEntryDate.setText(itemList.get(i).getEntryDate());
       myViewHolder.tvMob.setText(itemList.get(i).getCanMob());
       myViewHolder.tvEmail.setText(itemList.get(i).getCanEmail());
       myViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               Intent intent=new Intent(context, DocUploadActivity.class);
               intent.putExtra("candId",itemList.get(i).getCaseId());
               intent.putExtra("intFlag","1");
               intent.putExtra("jobcardId",itemList.get(i).getCompanyId());
               intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
               context.startActivity(intent);
           }
       });



    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvCanName,tvEntryDate,tvMob,tvEmail;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCanName=(TextView)itemView.findViewById(R.id.tvCanName);
            tvEntryDate=(TextView)itemView.findViewById(R.id.tvEntryDate);
            tvMob=(TextView)itemView.findViewById(R.id.tvMob);
            tvEmail=(TextView)itemView.findViewById(R.id.tvEmail);

        }
    }

    public ManageCaseAdapter(ArrayList<ManageCaseModel> itemList, Context context) {
        this.itemList = itemList;
        this.context = context;
    }
}
