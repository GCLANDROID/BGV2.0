package com.geniusbgv.bgv.model;

import org.json.JSONException;
import org.json.JSONObject;

public class SetGetJsonData {
    String Relation,MemberName,Occupation;

    public SetGetJsonData(String relation, String memberName, String occupation) {
        Relation = relation;
        MemberName = memberName;
        Occupation = occupation;
    }

    public JSONObject getJSONObject() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("Relation", Relation);
            obj.put("MemberName", MemberName);
            obj.put("Occupation", Occupation);
        } catch (JSONException e) {

        }
        return obj;
    }
}
