package com.geniusbgv.bgv.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.cifform.EmploymentHistoryActivity;
import com.geniusbgv.bgv.model.EmployeeHistoryModel;

import java.io.IOException;
import java.util.ArrayList;

public class EmployeeHistoryAdapter extends RecyclerView.Adapter<EmployeeHistoryAdapter.MyViewHolder>{
    Context context;
    ArrayList<EmployeeHistoryModel> empHistoryList;

    public EmployeeHistoryAdapter(Context context, ArrayList<EmployeeHistoryModel> empHistoryList) {
        this.context = context;
        this.empHistoryList = empHistoryList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView= LayoutInflater.from(parent.getContext()).inflate(R.layout.employee_previous_details_item,parent,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.employerhistory_emp_name.setText(empHistoryList.get(position).getEmployerName());
        holder.employerhostory_emp_locationofposting.setText(empHistoryList.get(position).getPostingLocation());
        holder.employmenthistory_emp_currentcontactnumber.setText(empHistoryList.get(position).getContactNo());
        holder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    ((EmploymentHistoryActivity) context).setData(position);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return empHistoryList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView employerhistory_emp_name,employerhostory_emp_locationofposting,employmenthistory_emp_currentcontactnumber;
        ImageView imgEdit;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            employerhistory_emp_name = itemView.findViewById(R.id.employerhistory_emp_name);
            employerhostory_emp_locationofposting = itemView.findViewById(R.id.employerhostory_emp_locationofposting);
            employmenthistory_emp_currentcontactnumber = itemView.findViewById(R.id.employmenthistory_emp_currentcontactnumber);
            imgEdit = itemView.findViewById(R.id.imgEdit);
        }
    }
}
