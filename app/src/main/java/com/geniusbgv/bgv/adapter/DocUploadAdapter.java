package com.geniusbgv.bgv.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.cifform.CiFDocUploadActivity;
import com.geniusbgv.bgv.model.DocumentUploadModel;

import java.util.ArrayList;


public class DocUploadAdapter extends RecyclerView.Adapter<DocUploadAdapter.MyViewHolder> {
    private static final String TAG = "DocUploadAdapter";
    ArrayList<DocumentUploadModel> itemList = new ArrayList<>();
    Activity activity;
    int editflag;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.cif_doc_upload_raw, viewGroup, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, @SuppressLint("RecyclerView") final int i) {
        myViewHolder.tvDoc.setText(itemList.get(i).getDocumentType());
        if (itemList.get(i).jobCardID.equals(".jpg") || itemList.get(i).jobCardID.equals(".jpeg") || itemList.get(i).jobCardID.equals(".png")) {
            Log.e(TAG, "onBindViewHolder: called");
            byte[] decodedString = Base64.decode(itemList.get(i).getFullFileName(), Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

            myViewHolder.imgAttachImage.setImageBitmap(decodedByte);
        } else {
            myViewHolder.imgAttachImage.setImageResource(R.drawable.pdf);
        }

        myViewHolder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((CiFDocUploadActivity)activity).showAlertDialog(i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDoc;
        ImageView imgAttachImage,imgEdit;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDoc=(TextView)itemView.findViewById(R.id.tvDoc);
            imgAttachImage=(ImageView) itemView.findViewById(R.id.imgAttach);
            imgEdit=(ImageView) itemView.findViewById(R.id.imgEdit);
        }
    }

    public DocUploadAdapter(ArrayList<DocumentUploadModel> itemList, Activity activity,int editflag) {
        this.itemList = itemList;
        this.activity = activity;
        this.editflag=editflag;
    }
}
