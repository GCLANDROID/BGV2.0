package com.geniusbgv.bgv.model;

public class DocModel {
    String verificationType,checkType,number,fileURl;

    public DocModel(String verificationType, String checkType, String number,String fileUrl) {
        this.verificationType = verificationType;
        this.checkType = checkType;
        this.number = number;
        this.fileURl=fileUrl;
    }

    public String getVerificationType() {
        return verificationType;
    }

    public void setVerificationType(String verificationType) {
        this.verificationType = verificationType;
    }

    public String getCheckType() {
        return checkType;
    }

    public void setCheckType(String checkType) {
        this.checkType = checkType;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getFileURl() {
        return fileURl;
    }

    public void setFileURl(String fileURl) {
        this.fileURl = fileURl;
    }
}
