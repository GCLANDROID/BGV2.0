package com.geniusbgv.bgv.utility;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {
    private SharedPreferences _pref;
    private static final String PREF_FILE = "com.deus";
    private SharedPreferences.Editor _editorPref;

    @SuppressLint("CommitPrefEdits")
    public PrefManager(Context context) {
        _pref = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        _editorPref = _pref.edit();
    }


    public void saveEmpName(String EmpName){
        _editorPref.putString("EmpName", EmpName);
        _editorPref.commit();
    }

    public String getEmpName(){
        return _pref.getString("EmpName","");
    }

    public void saveLoginTime(String LoginTime){
        _editorPref.putString("LoginTime", LoginTime);
        _editorPref.commit();
    }

    public String getLoginTime(){
        return _pref.getString("LoginTime","");
    }


    public void saveBranchId(String BranchId){
        _editorPref.putString("BranchId", BranchId);
        _editorPref.commit();
    }

    public String getBranchId(){
        return _pref.getString("BranchId","");
    }

    public void saveLoginId(String LoginId){
        _editorPref.putString("LoginId", LoginId);
        _editorPref.commit();
    }

    public String getLoginId(){
        return _pref.getString("LoginId","");
    }

    public void saveSecureId(String SecureID){
        _editorPref.putString("SecureId", SecureID);
        _editorPref.commit();
    }

    public String getSecureId(){
        return _pref.getString("SecureId","");
    }



    public void saveUserId(String UserId){
        _editorPref.putString("UserId", UserId);
        _editorPref.commit();
    }

    public String getUserId(){
        return _pref.getString("UserId","");
    }

    public void savePassWord(String PassWord){
        _editorPref.putString("PassWord", PassWord);
        _editorPref.commit();
    }

    public String getPassWord(){
        return _pref.getString("PassWord","");
    }


    public void saveIntenTFlag(String IntenTFlag){
        _editorPref.putString("IntenTFlag", IntenTFlag);
        _editorPref.commit();
    }

    public String getIntenTFlag(){
        return _pref.getString("IntenTFlag","");
    }

    public void savecheckflag(String checkflag){
        _editorPref.putString("checkflag", checkflag);
        _editorPref.commit();
    }

    public String getcheckflag(){
        return _pref.getString("checkflag","");
    }

    public void saveCandName(String CandName){
        _editorPref.putString("CandName", CandName);
        _editorPref.commit();
    }

    public String getCandName(){
        return _pref.getString("CandName","");
    }

    public void saveCandId(String CandId){
        _editorPref.putString("CandId", CandId);
        _editorPref.commit();
    }

    public String getCandCandId(){
        return _pref.getString("CandId","");
    }

    public void saveCandidateId(String CandidateId){
        _editorPref.putString("CandidateId", CandidateId);
        _editorPref.commit();
    }

    public String getCandidateId(){
        return _pref.getString("CandidateId","");
    }



    public void saveAddress(String Address){
        _editorPref.putString("Address", Address);
        _editorPref.commit();
    }

    public String getAddress(){
        return _pref.getString("Address","");
    }


    public void saveFeedBackId(String FeedBackId){
        _editorPref.putString("FeedBackId", FeedBackId);
        _editorPref.commit();
    }

    public String getFeedBackId(){
        return _pref.getString("FeedBackId","");
    }



    public void saveClintId(String saveClintId){
        _editorPref.putString("saveClintId", saveClintId);
        _editorPref.commit();
    }

    public String getsaveClintId(){
        return _pref.getString("saveClintId","");
    }

    public void saveSubmitFlag(String SubmitFlag){
        _editorPref.putString("SubmitFlag", SubmitFlag);
        _editorPref.commit();
    }

    public String getSubmitFlag(){
        return _pref.getString("SubmitFlag","");
    }
    public void savePermamnentautoIncId(String PermamnentAuc){
        _editorPref.putString("PermamnentAuc", PermamnentAuc);
        _editorPref.commit();
    }

    public String getPermamnentautoIncId(){
        return _pref.getString("PermamnentAuc","");
    }

    public void savePresentautoIncId(String PresentAuc){
        _editorPref.putString("PresentAuc", PresentAuc);
        _editorPref.commit();
    }

    public String getPresentautoIncId(){
        return _pref.getString("PresentAuc","");
    }


    public void saveAddFlag(String AddFlag){
        _editorPref.putString("AddFlag", AddFlag);
        _editorPref.commit();
    }

    public String getAddFlag(){
        return _pref.getString("AddFlag","");
    }

    public void saveUserRole(String UserRole){
        _editorPref.putString("UserRole", UserRole);
        _editorPref.commit();
    }

    public String getUserRole(){
        return _pref.getString("UserRole","");
    }

    public void saveCIFFlag(String CIFFlag){
        _editorPref.putString("CIFFlag", CIFFlag);
        _editorPref.commit();
    }

    public String getCIFFlag(){
        return _pref.getString("CIFFlag","");
    }

    public void saveDocSubmitFlag(String DocSubmitFlag){
        _editorPref.putString("DocSubmitFlag", DocSubmitFlag);
        _editorPref.commit();
    }

    public String getDocSubmitFlag(){
        return _pref.getString("DocSubmitFlag","");
    }

    public void saveAddressFormSubmitFlag(String AddressFormSubmitFlag){
        _editorPref.putString("AddressFormSubmitFlag", AddressFormSubmitFlag);
        _editorPref.commit();
    }

    public String getAddressFormSubmitFlag(){
        return _pref.getString("AddressFormSubmitFlag","");
    }

    public void saveAddressT(String AddressT){
        _editorPref.putString("AddressT", AddressT);
        _editorPref.commit();
    }

    public String getAddressT(){
        return _pref.getString("AddressT","");
    }


    public void saveAccessToken(String access_token){
        _editorPref.putString("access_token", access_token);
        _editorPref.commit();
    }

    public String getAccessToken(){
        return _pref.getString("access_token","");
    }

    public void saveCIF_Flag(String CIF_FLAG){
        _editorPref.putString("CIF_FLAG", CIF_FLAG);
        _editorPref.commit();
    }

    public String getCIF_Flag(){
        return _pref.getString("CIF_FLAG","");
    }

    public void saveConsentText(String ConsentText){
        _editorPref.putString("consent_text", ConsentText);
        _editorPref.commit();
    }

    public String getConsentText(){
        return _pref.getString("consent_text","");
    }
}
