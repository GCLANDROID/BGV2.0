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
import com.geniusbgv.bgv.activity.cifform.RefrenceCheck;
import com.geniusbgv.bgv.model.RefernceCheckModel;

import java.util.ArrayList;

public class RefernceCheckAdapter extends RecyclerView.Adapter<RefernceCheckAdapter.EducationCustomHolder> {
    ArrayList<RefernceCheckModel>itemList;
    public Context ec;
    RefrenceCheck.ItemClickListener itemClickListener;
    public RefernceCheckAdapter(ArrayList<RefernceCheckModel>itemList, Context ec) {
        this.itemList = itemList;
        this.ec = ec;
    }

    @NonNull
    @Override
    public EducationCustomHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row= LayoutInflater.from(parent.getContext()).inflate(R.layout.referncecheck_raw,parent,false);
        EducationCustomHolder obj=new EducationCustomHolder(row);
        return obj;
    }

    @Override
    public void onBindViewHolder(@NonNull EducationCustomHolder holder, int position) {
        holder.tvNumber.setText(itemList.get(position).getNumber());
        holder.tvName.setText(itemList.get(position).getName());
        holder.tvEmail.setText(itemList.get(position).getEmail());
        holder.llMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    //itemClickListener.onClick(position);
                    ((RefrenceCheck) ec).editItem(position);
                    notifyDataSetChanged();

                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class EducationCustomHolder extends RecyclerView.ViewHolder {
        TextView tvName,tvNumber,tvEmail;
        LinearLayout llMain;
        public EducationCustomHolder(@NonNull View itemView) {
            super(itemView);
            tvName=itemView.findViewById(R.id.tvName);
            tvNumber=itemView.findViewById(R.id.tvNumber);
            tvEmail=itemView.findViewById(R.id.tvEmail);
            llMain=itemView.findViewById(R.id.llMain);
        }
    }

    public void setItemClickListener(RefrenceCheck.ItemClickListener itemClickListener) {
        this.itemClickListener = itemClickListener;
    }
}
