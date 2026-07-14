package com.geniusbgv.bgv.model;

public class Question1Model {
    String question,questionid,answervalue;
    private boolean isSelected = false;

    public Question1Model(String question, String questionid) {
        this.question = question;
        this.questionid = questionid;

    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public String getQuestionid() {
        return questionid;
    }

    public void setQuestionid(String questionid) {
        this.questionid = questionid;
    }


    public String getAnswervalue() {
        return answervalue;
    }

    public void setAnswervalue(String answervalue) {
        this.answervalue = answervalue;
    }


}
