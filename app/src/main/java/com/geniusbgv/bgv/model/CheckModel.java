package com.geniusbgv.bgv.model;

public class CheckModel {
    String CandidateID,JobCardID,VerificationType,FullFileName,DocumentType,FeedbackFlag,DocStatus,remarks;

    public CheckModel(String candidateID, String jobCardID, String verificationType, String fullFileName, String documentType, String feedbackFlag, String docStatus, String remarks) {
        CandidateID = candidateID;
        JobCardID = jobCardID;
        VerificationType = verificationType;
        FullFileName = fullFileName;
        DocumentType = documentType;
        FeedbackFlag = feedbackFlag;
        DocStatus = docStatus;
        this.remarks = remarks;
    }

    public String getCandidateID() {
        return CandidateID;
    }

    public void setCandidateID(String candidateID) {
        CandidateID = candidateID;
    }

    public String getJobCardID() {
        return JobCardID;
    }

    public void setJobCardID(String jobCardID) {
        JobCardID = jobCardID;
    }

    public String getVerificationType() {
        return VerificationType;
    }

    public void setVerificationType(String verificationType) {
        VerificationType = verificationType;
    }

    public String getFullFileName() {
        return FullFileName;
    }

    public void setFullFileName(String fullFileName) {
        FullFileName = fullFileName;
    }

    public String getDocumentType() {
        return DocumentType;
    }

    public void setDocumentType(String documentType) {
        DocumentType = documentType;
    }

    public String getFeedbackFlag() {
        return FeedbackFlag;
    }

    public void setFeedbackFlag(String feedbackFlag) {
        FeedbackFlag = feedbackFlag;
    }

    public String getDocStatus() {
        return DocStatus;
    }

    public void setDocStatus(String docStatus) {
        DocStatus = docStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
