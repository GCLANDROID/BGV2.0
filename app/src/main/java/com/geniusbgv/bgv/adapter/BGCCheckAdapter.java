package com.geniusbgv.bgv.adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.cifform.CiFDocUploadActivity;
import com.geniusbgv.bgv.model.BGCChecksModel;

import java.util.ArrayList;


public class BGCCheckAdapter extends RecyclerView.Adapter<BGCCheckAdapter.MyViewHolder> {
    ArrayList<BGCChecksModel> checkList = new ArrayList<>();
    Activity activity;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.bgc_checks_raw, viewGroup, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {

        myViewHolder.tvCheck.setText(checkList.get(i).getVerficationName());
        if (checkList.get(i).getVerficationID().equals("0")){
            myViewHolder.imgGo.setVisibility(View.GONE);
        }else {
            myViewHolder.imgGo.setVisibility(View.VISIBLE);
        }

        myViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkList.get(i).getVerficationID().equals("0")){

                }else {
                    Intent intent=new Intent(activity, CiFDocUploadActivity.class);
                    intent.putExtra("verficationID",checkList.get(i).getVerficationID());
                    intent.putExtra("verfication",checkList.get(i).getVerficationName());
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                }
            }
        });




    }

    @Override
    public int getItemCount() {
        return checkList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvCheck;
        ImageView imgGo;




        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            tvCheck=(TextView)itemView.findViewById(R.id.tvCheck);
            imgGo=(ImageView) itemView.findViewById(R.id.imgGo);



        }
    }

    public BGCCheckAdapter(ArrayList<BGCChecksModel> checkList, Activity activity) {
        this.checkList = checkList;
        this.activity = activity;
    }


}
