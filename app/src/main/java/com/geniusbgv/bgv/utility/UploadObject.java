package com.geniusbgv.bgv.utility;

import com.google.gson.annotations.SerializedName;

/**
 * Created by robert on 8/16/17.
 */

public class UploadObject {
    @SerializedName("responseData")
    String responseData;
    @SerializedName("responseText")
    public String responseText;
    @SerializedName("responseStatus")
    public boolean responseStatus;
    @SerializedName("responseCode")
    public int responseCode;




   /* public UploadObject(String responseText, String responseStatus, int responseCode, String jsPassword) {
        this.responseText = responseText;
        this.responseStatus = responseStatus;
        ResponseCode = responseCode;
        JsPassword = jsPassword;
    }*/



    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public boolean isResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(boolean responseStatus) {
        this.responseStatus = responseStatus;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }

    public String getResponseData() {
        return responseData;
    }

    public void setResponseData(String responseData) {
        this.responseData = responseData;
    }

    public UploadObject(String responseData, String responseText, boolean responseStatus, int responseCode) {
        this.responseData = responseData;
        this.responseText = responseText;
        this.responseStatus = responseStatus;
        this.responseCode = responseCode;
    }
}

