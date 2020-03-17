package com.jetteam.daisylibrary;


/***/
public interface LoggerInterface {
    void setLogTag(String tag);
    String getLogTag();
    void infoLog(String msg);
    void failLog(String msg);
    void exceptionLog(Exception e, String msg);
}
