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
import com.geniusbgv.bgv.model.SetGet;

import java.util.ArrayList;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.CustomHolder> {

    public ArrayList<SetGet> mArraylist;
    public Context c;
    String cname;
    public CustomAdapter(ArrayList<SetGet> mArraylist, Context c){
        this.mArraylist=mArraylist;
        this.c=c;
    }
    @NonNull
    @Override
    public CustomHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row= LayoutInflater.from(parent.getContext()).inflate(R.layout.rowlayout,parent,false);
        CustomHolder obj=new CustomHolder(row);
        return obj;
    }

    @Override
    public void onBindViewHolder(@NonNull CustomHolder holder, final int position) {
        SetGet sg=mArraylist.get(position);
        String relation=sg.getRelation();
        final String name=sg.getName();
        String profession=sg.getProffession();
        holder.tv1.setText(relation);
        holder.tv2.setText(name);
        holder.tv3.setText(profession);
    }

    @Override
    public int getItemCount() {
        return mArraylist.size();
    }

    public class CustomHolder extends RecyclerView.ViewHolder {
        TextView tv1,tv2,tv3;
        LinearLayout llEdit;
        public CustomHolder(@NonNull View itemView) {
            super(itemView);
            tv1=itemView.findViewById(R.id.relation_child_data);
            tv2=itemView.findViewById(R.id.name_child_data);
            tv3=itemView.findViewById(R.id.proffession_child_data);
            llEdit=(LinearLayout)itemView.findViewById(R.id.llEdit);
        }
    }

    public void updateList(String name){
        cname = name;
        notifyDataSetChanged();
    }
}
