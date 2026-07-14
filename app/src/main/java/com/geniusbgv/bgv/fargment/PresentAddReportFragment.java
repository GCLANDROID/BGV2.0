package com.geniusbgv.bgv.fargment;


import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Html;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.ResiDancialFeedBackReportActivity;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;



/**
 * A simple {@link Fragment} subclass.
 */
public class PresentAddReportFragment extends Fragment {


    View view;
    LinearLayout llSubmit;
    EditText etName;
    PrefManager prefManager;
    EditText  etForm, etTo;
    ImageView imgOwned, imgRented, imgPG;

    ImageView imgVoter, imgPAN, imgAadhar, imgPassport, imgDriving, imgOther;
    EditText etRealtion, etPoliceStation, etConctNo, etVerfierName, etVerFierCont;
    ImageView imgPic;
    Button btnClick;
    ImageView imgSign;
    String period_form="";
    String period_to="";
    String cuuaddress;
    TextView tvTo,tvForm;
    int MY_SOCKET_TIMEOUT_MS=40000;
    TextView etVerFierAddress,etAddress;
    AlertDialog alert1;
    LinearLayout llResidanceType;
    TextView tvResiType;
    TextView tvDocType;
    LinearLayout llDocType,llDocPic;
    TextView tvComment,tvReportStatus;
    String canId="";
    LinearLayout llComment,llStatus;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view= inflater.inflate(R.layout.fragment_presentaddreport, container, false);
        intialize();
        getResidanceList();
        onClick();
        return view;
    }

    private void intialize() {
        prefManager = new PrefManager(getContext());
        llSubmit = (LinearLayout) view.findViewById(R.id.llSubmit);
        etName = (EditText) view.findViewById(R.id.etName);
        etName.setText(prefManager.getCandName());
        etName.setEnabled(false);
        // 1 second, in milliseconds
        etAddress = (TextView) view.findViewById(R.id.etAddress);
        etAddress.setEnabled(false);


        etForm = (EditText) view.findViewById(R.id.etForm);
        etTo = (EditText) view.findViewById(R.id.etTo);

        imgRented = (ImageView) view.findViewById(R.id.imgRented);
        imgOwned = (ImageView) view.findViewById(R.id.imgOwned);
        imgPG = (ImageView) view.findViewById(R.id.imgPG);

        imgVoter = (ImageView) view.findViewById(R.id.imgVoter);
        imgPAN = (ImageView) view.findViewById(R.id.imgPAN);
        imgAadhar = (ImageView) view.findViewById(R.id.imgAadhar);
        imgPassport = (ImageView) view.findViewById(R.id.imgPassport);
        imgDriving = (ImageView) view.findViewById(R.id.imgDriving);
        imgOther = (ImageView) view.findViewById(R.id.imgOther);



        etRealtion = (EditText) view.findViewById(R.id.etRealtion);
        etRealtion.setEnabled(false);
        etPoliceStation = (EditText) view.findViewById(R.id.etPoliceStation);
        etPoliceStation.setEnabled(false);
        etConctNo = (EditText) view.findViewById(R.id.etConctNo);
        etConctNo.setEnabled(false);
        etVerfierName = (EditText) view.findViewById(R.id.etVerfierName);
        etVerfierName.setEnabled(false);
        etVerFierAddress = (TextView) view.findViewById(R.id.etVerFierAddress);
        etVerFierAddress.setEnabled(false);

        etVerFierCont = (EditText) view.findViewById(R.id.etVerFierCont);
        etVerFierCont.setEnabled(false);
        imgPic = (ImageView) view.findViewById(R.id.imgPic);



        imgSign=(ImageView) view.findViewById(R.id.imgSign);

        String next = "<font color='#EE0000'>*</font>";

        TextView tvCanName=(TextView)view.findViewById(R.id.tvCanName);
        String canName="Candidate Name:";
        tvCanName.setText(Html.fromHtml(canName ));

        TextView tvFullAddress=(TextView)view.findViewById(R.id.tvFullAddress);
        String fullAddress="Full Address:";
        tvFullAddress.setText(Html.fromHtml(fullAddress ));

        TextView tvPeriod=(TextView)view.findViewById(R.id.tvPeriod);
        String periodOfStay="Period Of Stay:";
        tvPeriod.setText(Html.fromHtml(periodOfStay));

        TextView tvResidence=(TextView)view.findViewById(R.id.tvResidence);
        String residance="Type of Residence:";
        tvResidence.setText(Html.fromHtml(residance));

        TextView tvPolice=(TextView)view.findViewById(R.id.tvPolice);
        String police="Police Station:";
        tvPolice.setText(Html.fromHtml(police));

        TextView tvContact=(TextView)view.findViewById(R.id.tvContact);
        String contact="Contact No:";
        tvContact.setText(Html.fromHtml(contact ));

        TextView tvVeriFierName=(TextView)view.findViewById(R.id.tvVeriFierName);
        String verifierName="Verifier Name:";
        tvVeriFierName.setText(Html.fromHtml(verifierName ));

        TextView tvVerifierAddr=(TextView)view.findViewById(R.id.tvVerifierAddr);
        String verAddr="Verifier Address:";
        tvVerifierAddr.setText(Html.fromHtml(verAddr ));

        TextView tvVerContact=(TextView)view.findViewById(R.id.tvVerContact);
        String verContact="Contact Number:";
        tvVerContact.setText(Html.fromHtml(verContact));

        TextView tvRealation=(TextView)view.findViewById(R.id.tvRealation);
        String realation="Relationship with Candidate:";
        tvRealation.setText(Html.fromHtml(realation ));

        tvForm=(TextView)view.findViewById(R.id.tvFrom);
        tvTo=(TextView)view.findViewById(R.id.tvTo);

        llResidanceType=(LinearLayout)view.findViewById(R.id.llResidanceType);
        tvResiType=(TextView)view.findViewById(R.id.tvResiType);

        llDocType=(LinearLayout)view.findViewById(R.id.llDocType);
        tvDocType=(TextView)view.findViewById(R.id.tvDocType);
        llDocPic=(LinearLayout)view.findViewById(R.id.llDocPic);
        tvComment=(TextView)view.findViewById(R.id.tvComment);
        tvReportStatus=(TextView)view.findViewById(R.id.tvReportStatus);
        llComment=(LinearLayout)view.findViewById(R.id.llComment);
        llStatus=(LinearLayout)view.findViewById(R.id.llStatus);
        if (prefManager.getUserRole().equals("candidate")){
            canId=prefManager.getUserId();
            llComment.setVisibility(View.GONE);
            llStatus.setVisibility(View.GONE);
            etName.setText(prefManager.getEmpName());
        }else {
            canId=prefManager.getCandCandId();
            llComment.setVisibility(View.VISIBLE);
            llStatus.setVisibility(View.VISIBLE);
            etName.setText(prefManager.getCandName());
        }


    }


    private void getResidanceList() {
        String localurl=AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+canId+"&address_type=Present%20Address";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(getContext());
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String address = obj.optString("address").replace("\\\\\\", "");
                                    Log.d("ccuu",address);
                                    etAddress.setText(address);

                                    String periodofsaty_from = obj.optString("periodofsaty_from");
                                    tvForm.setText(periodofsaty_from);

                                    String periodofsaty_to=obj.optString("periodofsaty_to");
                                    tvTo.setText(periodofsaty_to);

                                    String residencetype=obj.optString("residencetype");

                                    if (residencetype.equals("Own")){
                                        imgOwned.setVisibility(View.VISIBLE);
                                        llResidanceType.setVisibility(View.VISIBLE);
                                        tvResiType.setVisibility(View.GONE);

                                    }else if (residencetype.equals("Rented")){
                                        imgRented.setVisibility(View.VISIBLE);
                                        llResidanceType.setVisibility(View.VISIBLE);
                                        tvResiType.setVisibility(View.GONE);
                                    }else if (residencetype.equals("PG")){
                                        imgPG.setVisibility(View.VISIBLE);
                                        llResidanceType.setVisibility(View.VISIBLE);
                                        tvResiType.setVisibility(View.GONE);
                                    }else {
                                        imgRented.setVisibility(View.GONE);
                                        imgOwned.setVisibility(View.GONE);
                                        imgPG.setVisibility(View.GONE);
                                        llResidanceType.setVisibility(View.GONE);
                                        tvResiType.setVisibility(View.VISIBLE);

                                    }

                                    String policestation=obj.optString("policestation");
                                    etPoliceStation.setText(policestation);

                                    String IDProofType=obj.optString("IDProofType");

                                    if (IDProofType.equals("Voter Card")){
                                        imgVoter.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else if (IDProofType.equals("Pan Card")){
                                        imgPAN.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else if (IDProofType.equals("Aadhar Card")){
                                        imgAadhar.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else if (IDProofType.equals("Passport")){
                                        imgPassport.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else if (IDProofType.equals("Driving")){
                                        imgDriving.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else if (IDProofType.equals("Other")){
                                        imgDriving.setVisibility(View.VISIBLE);
                                        llDocType.setVisibility(View.VISIBLE);
                                        tvDocType.setVisibility(View.GONE);

                                    }else {
                                        llDocType.setVisibility(View.GONE);
                                        tvDocType.setVisibility(View.VISIBLE);
                                    }

                                    String IDProofType_file=obj.optString("IDProofType_file");
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] imageBytes = baos.toByteArray();
                                    imageBytes = Base64.decode(IDProofType_file, Base64.DEFAULT);
                                    Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                    imgPic.setImageBitmap(decodedImage);
                                    if (!IDProofType_file.equals("")){
                                        imgPic.setVisibility(View.VISIBLE);
                                        llDocPic.setVisibility(View.VISIBLE);
                                    }else {
                                        imgPic.setVisibility(View.GONE);
                                        llDocPic.setVisibility(View.GONE);
                                    }

                                    String verifiername=obj.optString("verifiername");
                                    etVerfierName.setText(verifiername);

                                    String verifieraddress=obj.optString("verifieraddress").replace("\\\\\\", "");;
                                    etVerFierAddress.setText(verifieraddress);

                                    String verifiercontactno=obj.optString("verifiercontactno");
                                    etVerFierCont.setText(verifiercontactno);

                                    String candidaterelationship=obj.optString("candidaterelationship");
                                    etRealtion.setText(candidaterelationship);


                                    String candidatecontactno=obj.optString("candidatecontactno");
                                    etConctNo.setText(candidatecontactno);
                                    String verifiersignaturefile=obj.optString("verifiersignaturefile");



                                    if (!verifiersignaturefile.equals("")){

                                        imgSign.setVisibility(View.VISIBLE);

                                    }else {

                                        imgSign.setVisibility(View.GONE);

                                    }

                                    String comments=obj.optString("comments");
                                    tvComment.setText(comments);
                                    String reportStatus=obj.optString("reportStatus");
                                    tvReportStatus.setText(reportStatus);



                                    ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
                                    byte[] imageBytes1 = baos1.toByteArray();
                                    imageBytes1 = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage1 = BitmapFactory.decodeByteArray(imageBytes1, 0, imageBytes1.length);
                                    imgSign.setImageBitmap(decodedImage1);


                                }


                            } else {

                                etAddress.setText("");
                                etVerFierAddress.setText("");
                                tvForm.setText("");


                                imgRented.setVisibility(View.GONE);
                                imgOwned.setVisibility(View.GONE);
                                imgPG.setVisibility(View.GONE);
                                etPoliceStation.setText("");

                                imgVoter.setVisibility(View.GONE);
                                imgAadhar.setVisibility(View.GONE);
                                imgPAN.setVisibility(View.GONE);
                                imgPassport.setVisibility(View.GONE);
                                imgDriving.setVisibility(View.GONE);
                                imgOther.setVisibility(View.GONE);

                                imgPic.setImageResource(R.drawable.noimage);
                                etVerfierName.setText("");
                                etVerFierCont.setText("");
                                etRealtion.setText("");
                                etConctNo.setText("");


                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.dismiss();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());
                showInternetAlert();
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ResiDancialFeedBackReportActivity) getActivity()).loadPresentPicFragment();
            }
        });
    }

    private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getContext(), R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.slowinternet_dialog, null);
        dialogBuilder.setView(dialogView);
        Button btnTry = (Button) dialogView.findViewById(R.id.btnTry);
        btnTry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                alert1.dismiss();
                getResidanceList();
            }
        });
        alert1 = dialogBuilder.create();
        alert1.setCancelable(true);
        Window window = alert1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert1.show();
    }

}
