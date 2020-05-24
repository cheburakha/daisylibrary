package com.jetteam.daisyonline;


/***/
public interface LoggerInterface {
    void setTag(String tag);
    String getTag();
    void infoLog(String msg);
    void failLog(String msg);
    void exceptionLog(Exception e, String msg);
}
