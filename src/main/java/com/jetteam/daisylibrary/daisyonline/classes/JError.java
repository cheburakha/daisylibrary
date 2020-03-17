package com.jetteam.daisylibrary.daisyonline.classes;


import org.json.JSONObject;


/***/
public class JError {
    Integer a;
    String b;
    String c;
    String d;
    String e;
    String f;
    String g;

    public JError(Integer num, String str, String str2, String str3, String str4, String str5, String str6) {
        this.a = num;
        this.b = str == null ? "" : str;
        this.c = str2 == null ? "" : str2;
        this.d = str3 == null ? "" : str3;
        this.e = str4 == null ? "" : str4;
        this.f = str5 == null ? "" : str5;
        this.g = str6 == null ? "" : str6;
    }

    public JSONObject a() {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("dt", this.b);
            jSONObject.put("email", this.c);
            jSONObject.put("module", this.d);
            jSONObject.put("message", this.e);
            jSONObject.put("name", this.f);
            jSONObject.put("stacktrace", this.g);
            return jSONObject;
        } catch (Exception e2) {
            return null;
        }
    }
}
