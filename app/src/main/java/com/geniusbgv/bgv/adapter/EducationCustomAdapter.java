package com.geniusbgv.bgv.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.cifform.EducationalInformation;
import com.geniusbgv.bgv.model.EducationModel;

import java.util.ArrayList;

public class EducationCustomAdapter extends RecyclerView.Adapter<EducationCustomAdapter.EducationCustomHolder> {
   ArrayList<EducationModel>itemList;
    public Context ec;
    public EducationalInformation.EducationClickListener mEducationClickListener;
    public EducationCustomAdapter(ArrayList<EducationModel>itemList, Context ec) {
        this.itemList = itemList;
        this.ec = ec;
    }

    @NonNull
    @Override
    public EducationCustomHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row= LayoutInflater.from(parent.getContext()).inflate(R.layout.education_rowlayout,parent,false);
        EducationCustomHolder obj=new EducationCustomHolder(row);
        return obj;
    }

    @Override
    public void onBindViewHolder(@NonNull EducationCustomHolder holder, int position) {
        holder.tvExamName.setText(itemList.get(position).getEduName());
        holder.tvUniversity.setText(itemList.get(position).getBoardName());
        holder.tvYear.setText(itemList.get(position).getYear());
        holder.tvMarks.setText(itemList.get(position).getMarksObtained());
        holder.llMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try{
                    mEducationClickListener.onClick(position);
                } catch (Exception e){}
            }
        });

    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class EducationCustomHolder extends RecyclerView.ViewHolder {
        TextView tvExamName,tvUniversity,tvYear,tvMarks;
        LinearLayout llMain;
        public EducationCustomHolder(@NonNull View itemView) {
            super(itemView);
            tvExamName=itemView.findViewById(R.id.tvExamName);
            tvUniversity=itemView.findViewById(R.id.tvUniversity);
            tvYear=itemView.findViewById(R.id.tvYear);
            tvMarks=itemView.findViewById(R.id.tvMarks);
            llMain=itemView.findViewById(R.id.llMain);
        }
    }

    public void setEducationClickListener(EducationalInformation.EducationClickListener mEducationClickListener) {
        this.mEducationClickListener = mEducationClickListener;
    }
}
