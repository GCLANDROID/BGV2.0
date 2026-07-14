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
import com.geniusbgv.bgv.activity.CheckingActivity;
import com.geniusbgv.bgv.activity.ResiDancialFeedBackReportActivity;
import com.geniusbgv.bgv.model.CandidatelistModel;

import java.util.ArrayList;


public class CandidateListAdapter extends RecyclerView.Adapter<CandidateListAdapter.MyViewHolder> {
    ArrayList<CandidatelistModel>candidateList=new ArrayList<>();
    Context context;
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.candidate_raw,viewGroup,false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, final int i) {
        myViewHolder.tvCandidateName.setText(candidateList.get(i).getCandidateName());
        myViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, CheckingActivity.class);
                intent.putExtra("candidateid", candidateList.get(i).getCandidateID());
                intent.putExtra("canname", candidateList.get(i).getCandidateName());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });

        if (candidateList.get(i).getReportFlag().equals("Y")){
            myViewHolder.llReport.setVisibility(View.VISIBLE);
        }else {
            myViewHolder.llReport.setVisibility(View.GONE);
        }

        myViewHolder.llReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ResiDancialFeedBackReportActivity.class);
                intent.putExtra("candidateid", candidateList.get(i).getCandidateID());
                intent.putExtra("canname", candidateList.get(i).getCandidateName());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });
        myViewHolder.tvClinetName.setText(candidateList.get(i).getCandidateID());



    }

    @Override
    public int getItemCount() {
        return candidateList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvCandidateName,tvClinetName;
        LinearLayout llReport;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCandidateName=(TextView)itemView.findViewById(R.id.tvCandidateName);
            llReport=(LinearLayout)itemView.findViewById(R.id.llReport);
            tvClinetName=(TextView)itemView.findViewById(R.id.tvClinetName);

        }
    }

    public CandidateListAdapter(ArrayList<CandidatelistModel> candidateList, Context context) {
        this.candidateList = candidateList;
        this.context = context;
    }

    public void updateList(ArrayList<CandidatelistModel> list){
        candidateList = list;
        notifyDataSetChanged();
    }
}
