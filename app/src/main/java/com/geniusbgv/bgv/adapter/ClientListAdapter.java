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
import com.geniusbgv.bgv.activity.CandidateActivity;
import com.geniusbgv.bgv.model.ClientModel;

import java.util.ArrayList;


public class ClientListAdapter extends RecyclerView.Adapter<ClientListAdapter.MyViewHolder> {
    ArrayList<ClientModel>clientList=new ArrayList<>();
    Context context;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.clientraw_raw,viewGroup,false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, final int i) {
        myViewHolder.tvClientName.setText(clientList.get(i).getClientName());
        myViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(context,CandidateActivity.class);
                intent.putExtra("clintid",clientList.get(i).getClientId());
                intent.putExtra("clintname",clientList.get(i).getClientName());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });




    }

    @Override
    public int getItemCount() {
        return clientList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvClientName;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClientName=(TextView)itemView.findViewById(R.id.tvClientName);

        }
    }

    public ClientListAdapter(ArrayList<ClientModel> clientList, Context context) {
        this.clientList = clientList;
        this.context = context;

    }

    public void updateList(ArrayList<ClientModel> list){
        clientList = list;
        notifyDataSetChanged();
    }




}
