package com.geniusbgv.bgv.model;

public class FeedBackReportModule {
    String date,time,clintName,cpName,cpEmail,cpMob,address,grpAnswer,remark,averageRating;

    public FeedBackReportModule(String date, String time, String clintName,  String cpName,  String cpEmail, String cpMob, String address, String grpAnswer, String remark,String avgRating ) {
        this.date = date;
        this.time = time;
        this.clintName = clintName;
        this.cpName = cpName;
        this.cpEmail = cpEmail;
        this.cpMob = cpMob;
        this.address = address;
        this.grpAnswer=grpAnswer;
        this.remark=remark;
        this.averageRating=avgRating;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getClintName() {
        return clintName;
    }

    public void setClintName(String clintName) {
        this.clintName = clintName;
    }


    public String getCpName() {
        return cpName;
    }

    public void setCpName(String cpName) {
        this.cpName = cpName;
    }


    public String getCpEmail() {
        return cpEmail;
    }

    public void setCpEmail(String cpEmail) {
        this.cpEmail = cpEmail;
    }

    public String getCpMob() {
        return cpMob;
    }

    public void setCpMob(String cpMob) {
        this.cpMob = cpMob;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGrpAnswer() {
        return grpAnswer;
    }

    public void setGrpAnswer(String grpAnswer) {
        this.grpAnswer = grpAnswer;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(String averageRating) {
        this.averageRating = averageRating;
    }
}
