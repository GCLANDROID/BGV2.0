package com.geniusbgv.bgv.model;

public class DocumentUploadModel {
    /*String SubVerificationType,image;

    public String getSubVerificationType() {
        return SubVerificationType;
    }

    public void setSubVerificationType(String subVerificationType) {
        SubVerificationType = subVerificationType;
    }



    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }*/

    public String $id;
    public String candidateID;
    public String jobCardID;
    public String verificationType;
    public String fullFileName;
    public String uploadedBy;
    public String loginId;
    public int iD;
    public String documentType;
    public int documentCount;


    public DocumentUploadModel(String $id, String candidateID, String jobCardID, String verificationType, String fullFileName, String uploadedBy, String loginId, int iD, String documentType, int documentCount) {
        this.$id = $id;
        this.candidateID = candidateID;
        this.jobCardID = jobCardID;
        this.verificationType = verificationType;
        this.fullFileName = fullFileName;
        this.uploadedBy = uploadedBy;
        this.loginId = loginId;
        this.iD = iD;
        this.documentType = documentType;
        this.documentCount = documentCount;
    }


    public String get$id() {
        return $id;
    }

    public void set$id(String $id) {
        this.$id = $id;
    }

    public String getCandidateID() {
        return candidateID;
    }

    public void setCandidateID(String candidateID) {
        this.candidateID = candidateID;
    }

    public String getJobCardID() {
        return jobCardID;
    }

    public void setJobCardID(String jobCardID) {
        this.jobCardID = jobCardID;
    }

    public String getVerificationType() {
        return verificationType;
    }

    public void setVerificationType(String verificationType) {
        this.verificationType = verificationType;
    }

    public String getFullFileName() {
        return fullFileName;
    }

    public void setFullFileName(String fullFileName) {
        this.fullFileName = fullFileName;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public int getiD() {
        return iD;
    }

    public void setiD(int iD) {
        this.iD = iD;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public int getDocumentCount() {
        return documentCount;
    }

    public void setDocumentCount(int documentCount) {
        this.documentCount = documentCount;
    }
}
