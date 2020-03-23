package com.jetteam.daisylibrary.daisyonline;


import javax.net.ssl.*;
import java.io.IOException;
import java.security.cert.X509Certificate;
import org.apache.http.conn.ssl.X509HostnameVerifier;


/***/
public class CustomHostnameVerifier implements X509HostnameVerifier {
    // https://stackoverflow.com/a/30662610
    @Override
    public void verify(String host, SSLSocket ssl) throws IOException {}

    @Override
    public void verify(String host, X509Certificate cert) throws SSLException {}

    @Override
    public void verify(String host, String[] cns, String[] subjectAlts) throws SSLException {}

    @Override
    public boolean verify(String hostname, SSLSession session) {
        HostnameVerifier hv = HttpsURLConnection.getDefaultHostnameVerifier();
        return hv.verify(hostname, session);
    }
}
