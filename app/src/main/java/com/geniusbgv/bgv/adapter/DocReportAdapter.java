package com.geniusbgv.bgv.adapter;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.DocUploadActivity;
import com.geniusbgv.bgv.model.DocModel;

import java.util.ArrayList;

public class DocReportAdapter extends RecyclerView.Adapter<DocReportAdapter.MyViewHolder> {
    ArrayList<DocModel>itemList=new ArrayList<>();
    Activity context;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.document_raw,viewGroup,false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, final int i) {
        myViewHolder.tvVerficationType.setText(itemList.get(i).getVerificationType());
        myViewHolder.tvCheckType.setText(itemList.get(i).getCheckType());
        myViewHolder.tvQty.setText(itemList.get(i).getNumber());
        myViewHolder.imgDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(itemList.get(i).getFileURl()));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(browserIntent);
            }
        });
        myViewHolder.llDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((DocUploadActivity)context ).deletePopUp(itemList.get(i).getVerificationType().replaceAll("\\s+", "%20"));;
            }
        });


    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvVerficationType,tvCheckType,tvQty;
        ImageView imgDoc;
        LinearLayout llDelete;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVerficationType=(TextView)itemView.findViewById(R.id.tvVerficationType);
            tvCheckType=(TextView)itemView.findViewById(R.id.tvCheckType);
            tvQty=(TextView)itemView.findViewById(R.id.tvQty);
            imgDoc=(ImageView)itemView.findViewById(R.id.imgDoc);
            llDelete=(LinearLayout)itemView.findViewById(R.id.llDelete);
        }
    }

    public DocReportAdapter(ArrayList<DocModel> itemList, Activity context) {
        this.itemList = itemList;
        this.context = context;
    }


}
