package com.geniusbgv.bgv.model;

public class CandidatelistModel {
    String candidateName,candidateID,reportFlag,ClientName;

    public CandidatelistModel(String candidateName, String candidateID,String reportflag,String ClientName) {
        this.candidateName = candidateName;
        this.candidateID = candidateID;
        this.reportFlag=reportflag;
        this.ClientName=ClientName;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateID() {
        return candidateID;
    }

    public void setCandidateID(String candidateID) {
        this.candidateID = candidateID;
    }

    public String getReportFlag() {
        return reportFlag;
    }

    public void setReportFlag(String reportFlag) {
        this.reportFlag = reportFlag;
    }

    public String getClientName() {
        return ClientName;
    }

    public void setClientName(String clientName) {
        ClientName = clientName;
    }
}
