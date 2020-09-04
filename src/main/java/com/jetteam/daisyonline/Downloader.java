package com.jetteam.daisyonline;


import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicHttpRequest;

import java.io.*;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.StringTokenizer;
import java.util.TimeZone;


/***/
public class Downloader {
    /* Variables */
    private String assetsPath;
    private LoggerInterface logger;
    private boolean isRunning;

    public String getAssetsPath() { return assetsPath; }
    public void setAssetsPath(String assetsPath) { this.assetsPath = assetsPath; }

    public LoggerInterface getLogger() { return logger; }
    public void setLogger(LoggerInterface logger) { this.logger = logger; }

    public boolean getIsRunning() { return isRunning; }
    public void setRunning(boolean isRunning) { this.isRunning = isRunning; }

    /***/
    public File resolveAssetsFolder() {
        File assetsDir = null;
        if ( this.getAssetsPath() != null && this.getAssetsPath().length() > 0 ) {
            assetsDir = new File(this.assetsPath);
            if ( !assetsDir.exists() ) {
                if ( !assetsDir.mkdirs() ) {
                    logger.failLog("resolveAssetsDir, error creating assets path");
                    return null;
                }
            }
            if ( !assetsDir.isDirectory() ) {
                logger.failLog("resolveAssetsDir, assets path is not directory");
                return null;
            }
        }
        return assetsDir;
    }

    /***/
    public File resolveBookFolder(File assetsFolder, String url) throws MalformedURLException {
        if ( assetsFolder != null ) {
            File f = new File( new URL(url).getPath() );
            File bookDir = new File( assetsFolder, f.getParent() );
            logger.infoLog("got resolved folders: " + bookDir.getAbsolutePath());
            if ( !bookDir.exists() ) {
                if ( !bookDir.mkdirs() ) {
                    logger.failLog("resolveBookFolder, error creating book path");
                    return null;
                }
            }
            if ( !bookDir.isDirectory() ) {
                logger.failLog("resolveBookFolder, book path is not directory");
                return null;
            }
            return bookDir;
        } else {
            logger.failLog("resolveBookFolder, blank assets or url");
            return null;
        }
    }

    /***/
    public static String resolveFileName(String url) throws MalformedURLException {
        return new File( new URL(url).getPath() ).getName();
    }

    /***/
    public File resolveMediaFile(String url) throws MalformedURLException {
        File assetsFolder = resolveAssetsFolder();
        File bookFolder = resolveBookFolder(assetsFolder, url);
        String fileName = resolveFileName(url);
        File mediaFile = null;
        if ( assetsFolder == null ) logger.failLog("resolveMediaFile, assets folder is null");
        else if ( bookFolder == null ) logger.failLog("resolveMediaFile, book folder is null");
        else if ( fileName == null || fileName.length() == 0 ) logger.failLog("resolveMediaFile, fileName is null");
        else mediaFile = new File(bookFolder, fileName);
        return mediaFile;
    }

    /***/
    public File download(String url, String destPath) {
        FileOutputStream fos = null;
        BufferedInputStream in = null;
        File downloaded = null;
        isRunning = true;
        try {
            logger.infoLog("download, starting from url: " + url);
            fos = new FileOutputStream(destPath);
            byte[] data = new byte[512];
            int count;
            in = new BufferedInputStream( new URL(url).openStream() );
            while((count = in.read(data,0,512)) != -1) {
                if (!isRunning) return null;
                fos.write(data, 0, count);
            }
            // Finished
            downloaded = new File(destPath);
            logger.infoLog("download, finished file: " + destPath);
        } catch (Exception gene) {
            gene.printStackTrace();
            logger.failLog("download, got exception");
        } finally {
            if (fos != null) try { fos.close(); } catch (IOException oute) {
                oute.printStackTrace();
            }
            if (in != null) try { in.close(); } catch (IOException ine) {
                ine.printStackTrace();
            }
        }
        return downloaded;
    }

    /***/
    public File downloadFile(String url) {
        File downloaded = null;
        if (url != null && url.length() > 0) {
            try {
                File destFile = this.resolveMediaFile(url);
                if (destFile != null) {
                    if (!destFile.exists()) {
                        logger.infoLog( String.format("loading \"%s\"", url) );
                        downloaded = this.download(url, destFile.getAbsolutePath());
                        if (downloaded == null) destFile.delete();
                    } else {
                        logger.infoLog( String.format("file \"%s\" already exists", destFile.getAbsolutePath()) );
                        downloaded = destFile;
                    }
                } else {
                    logger.failLog( String.format("cannot resolve path from url \"%s\"", url) );
                }
            } catch (Exception e) {
                e.printStackTrace();
                logger.failLog( String.format("error loading \"%s\"", url) );
            }
        }
        return downloaded;
    }

    int i, j;
    String k, l;
    boolean fileExitst = true;
    private ServerSocket serverSocket;

    private int localPort = 0;

    /***/
    public void startSocket() {
        try {
            int port = this.localPort;
            byte[] bArr = new byte[4];
            bArr[0] = Byte.MAX_VALUE;
            bArr[3] = 1;
            this.serverSocket = new ServerSocket(port, 0, InetAddress.getByAddress(bArr));
            this.serverSocket.setSoTimeout(5000);
            this.localPort = this.serverSocket.getLocalPort();
            logger.infoLog("startSocket, port " + this.localPort + " obtained");
        } catch (IOException e) {
            e.printStackTrace();
            logger.failLog("startSocket, got exception");
        }
    }

    /***/
    private HttpRequest streamProxy(Socket socket) {
        HttpRequest basicHttpRequest = null;
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String readLine = bufferedReader.readLine();
            logger.infoLog("streamProxy, request: " + readLine);
            String readLine2 = bufferedReader.readLine();
            this.i = 0;
            this.k = "0";
            this.l = "0";
            String str = readLine2, rangeBytesStr = "";
            while (str.length() > 0) {
                logger.infoLog("streamProxy, request header: " + str);
                String readLine3 = bufferedReader.readLine();
                if (readLine3.toUpperCase().contains("RANGE:")) {
                    String trim = readLine3.substring(readLine3.indexOf(58) + 1).trim();
                    if ( trim.indexOf("bytes=") == 0 ) {
                        this.k = trim.substring(trim.indexOf(61) + 1);
                        if (this.k.indexOf(45) > 0) {
                            this.k = this.k.substring(0, this.k.indexOf(45));
                            int parseInt = Integer.parseInt(this.k);
                            int bytesOver = parseInt % 512;
                            if (bytesOver > 0) {
                                this.i = bytesOver;
                                int rangeBytes = parseInt - (parseInt % 512);
                                this.l = String.format("%1$d", rangeBytes);
                                trim = String.format("bytes=%1$d-", rangeBytes);
                                logger.infoLog("streamProxy, " + String.format("Align range to %1$d", rangeBytes));
                            }
                        }
                    }
                    rangeBytesStr = trim;
                    str = readLine3;
                } else {
                    str = readLine3;
                }
            }
            if (readLine == null) {
                logger.infoLog("streamProxy, Proxy client closed connection without a request.");
            } else {
                StringTokenizer stringTokenizer = new StringTokenizer(readLine);
                String nextToken = stringTokenizer.nextToken();
                String nextToken2 = stringTokenizer.nextToken();
                logger.infoLog("streamProxy, nextToken2: " + nextToken2);
                String substring = nextToken2.substring(1);
                String str3 = "";
                if (substring.lastIndexOf(".") > 0) {
                    str3 = substring.substring(substring.lastIndexOf(".") + 1).toLowerCase();
                }
                String str4 = str3.equals("mp3") ? substring.substring(0, substring.length() - 3) + "lkf" : substring;
                logger.infoLog("streamProxy, realUri: " + str4);
                basicHttpRequest = new BasicHttpRequest(nextToken, str4);
                if (rangeBytesStr.length() > 0) {
                    logger.infoLog("streamProxy, add range header: " + rangeBytesStr);
                    basicHttpRequest.addHeader("Range", rangeBytesStr);
                }
            }
        } catch (Exception e2) {
            e2.printStackTrace();
            logger.failLog("streamProxy, Error parsing request: " + e2);
        }
        return basicHttpRequest;
    }

    /***/
    public String customDate() {
        Calendar instance = Calendar.getInstance();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return simpleDateFormat.format(instance.getTime());
    }

    /***/
    // private void processRequest(HttpRequest httpRequest, Socket socket) {
    //     HttpResponse basicHttpResponse;
    //     InputStream fileInputStream;
    //     String str, str2;
    //     if (httpRequest != null) {
    //         logger.infoLog("processRequest, starting ...");
    //         String uri = httpRequest.getRequestLine().getUri();
    //         Header firstHeader = httpRequest.getFirstHeader("Range");
    //         logger.failLog("processRequest, check local file " + uri);
    //         File mediaFile = getMediaFile(uri);
    //         if ( !mediaFile.exists() ) {
    //             this.fileExitst = false;
    //             logger.infoLog("processRequest, downloading...");
    //             basicHttpResponse = doDownloadRequest(uri, firstHeader != null ? firstHeader.getValue() : "");
    //             if (basicHttpResponse != null) {
    //                 fileInputStream = basicHttpResponse.getEntity().getContent();
    //             } else {
    //                 return;
    //             }
    //         } else {
    //             this.fileExitst = true;
    //             logger.infoLog("processRequest, Using local file. Skip " + this.l + " bytes");
    //             basicHttpResponse = Integer.parseInt(this.l) > 0 ? new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 206, (String) null)) : new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 200, (String) null));
    //             basicHttpResponse.addHeader("Date", customDate());
    //             basicHttpResponse.addHeader("Server", "Apache/2.2.26 (Unix) mod_ssl/2.2.26 OpenSSL/1.0.1g DAV/2 mod_scgi/1.14 PHP/5.5.9");
    //             basicHttpResponse.addHeader("X-Powered-By", "PHP/5.5.9");
    //             basicHttpResponse.addHeader("Cache-Control", "public");
    //             basicHttpResponse.addHeader("Accept-Ranges", "bytes");
    //             basicHttpResponse.addHeader("Content-Length", new StringBuilder().append(mediaFile.length() - ((long) Integer.parseInt(this.l))).toString());
    //             basicHttpResponse.addHeader("Content-Range", "bytes " + this.l + "-" + (mediaFile.length() - 1) + "/" + mediaFile.length());
    //             basicHttpResponse.addHeader("Keep-Alive", "timeout=5, max=100");
    //             basicHttpResponse.addHeader("Connection", "Keep-Alive");
    //             basicHttpResponse.addHeader("Content-Type", "audio/x-lkf");
    //             fileInputStream = new FileInputStream(mediaFile);
    //             fileInputStream.skip((long) Integer.parseInt(this.l));
    //         }
    //         BasicHttpResponse basicHttpResponse2 = new BasicHttpResponse(basicHttpResponse.getStatusLine());
    //         basicHttpResponse2.setHeaders(basicHttpResponse.getAllHeaders());
    //         logger.infoLog("processRequest, reading headers");
    //         StringBuilder sb = new StringBuilder();
    //         sb.append(basicHttpResponse2.getStatusLine().toString());
    //         sb.append("\n");
    //         int parseInt = Integer.parseInt(this.l);
    //         for (Header header : basicHttpResponse2.getAllHeaders()) {
    //             String name = header.getName();
    //             String value = header.getValue();
    //             logger.infoLog("Header: " + String.valueOf(name) + ": " + value);
    //             if (name.equals("Content-Type")) value = "audio/mpeg";
    //             if (this.i > 0) {
    //                 if (name.equals("Content-Range")) {
    //                     value = value.replace("bytes " + this.l + "-", "bytes " + this.k + "-");
    //                     logger.infoLog("fix content range " + this.l + "->" + this.k);
    //                 }
    //                 if (name.equals("Content-Length")) {
    //                     String format = String.format("%1$d", Integer.valueOf(Integer.parseInt(value) - this.i));
    //                     logger.infoLog("processRequest, fix content length " + value + "->" + format);
    //                     value = format;
    //                 }
    //             }
    //             if (name.equals("Content-Range") && value.indexOf(47) > 0) {
    //                 this.j = Integer.parseInt(value.substring(value.indexOf(47) + 1));
    //             }
    //             sb.append(name).append(": ").append(value).append("\n");
    //         }
    //         sb.append("\n");
    //         logger.infoLog("fixed header: " + sb.toString());
    //         logger.infoLog("headers done");
    //         try {
    //             byte[] bytes = sb.toString().getBytes();
    //             logger.infoLog("send response header to client");
    //             socket.getOutputStream().write(bytes, 0, bytes.length);
    //             logger.infoLog("start streaming");
    //             byte[] bArr = new byte[512], bArr2 = new byte[512], bArr3 = new byte[512], bArr4 = new byte[512];
    //             u uVar = new u(bArr3, bArr4);
    //             long j2 = 0;
    //             int i2 = parseInt, i3 = 0;
    //             while (this.f) {
    //                 int read = fileInputStream.read(bArr, i3, bArr.length - i3);
    //                 if (read == -1) break;
    //                 if (this.fileExitst && read > 0) {
    //                     for (int i4 = 0; i4 < read; i4++) {
    //                         bArr[i3 + i4] = (byte) ((bArr[i3 + i4] ^ b[(i2 + i4) & 15]) & 255);
    //                     }
    //                 }
    //                 int i5 = i3 + read, i6 = 0, i7 = 0;
    //                 while (i6 + 512 <= i5) {
    //                     System.arraycopy(bArr, i6, bArr3, 0, 512);
    //                     uVar.a();
    //                     System.arraycopy(bArr4, 0, bArr2, i7, 512);
    //                     i7 += 512;
    //                     i6 += 512;
    //                 }
    //                 if (i5 > i6) System.arraycopy(bArr, i6, bArr, 0, i5);
    //                 int i8 = i5 - i6;
    //                 if (i7 > this.i) {
    //                     if (this.i > 0) {
    //                         logger.infoLog("processRequest, " + String.format("Skip %1$d bytes", Integer.valueOf(this.i)));
    //                     }
    //                     socket.getOutputStream().write(bArr2, this.i, i7 - this.i);
    //                     j2 += (long) (i7 - this.i);
    //                     this.i = 0;
    //                 }
    //                 int i9 = i2 + read;
    //                 if (i9 == this.j && i8 > 0) {
    //                     logger.infoLog(c, String.format("Flush %1$d bytes at end of stream", new Object[]{Integer.valueOf(i8)}));
    //                     socket.getOutputStream().write(bArr, 0, i8);
    //                 }
    //                 i2 = i9;
    //                 i3 = i8;
    //             }
    //         } catch (Exception e2) {
    //             e2.printStackTrace();
    //             logger.failLog("processRequest, got exception");
    //         } finally {
    //             logger.infoLog("processRequest, closing socket");
    //             socket.close();
    //         }
    //     }
    // }

//    /***/
//    private HttpResponse doDownloadRequest(String uri, String firstHeader) {
//        HttpResponse httpResponse = null;
//        DefaultHttpClient defaultHttpClient = new DefaultHttpClient();
//        HttpGet httpGet = new HttpGet(uri);
//        if (firstHeader.length() > 0) httpGet.addHeader("Range", firstHeader);
//        httpGet.addHeader("Cookie", String.format("android=true;rate=0;dosessionid=%s;PHPSESSID=%s", this.sessionId, this.phpSessId));
//        logger.infoLog("doDownloadRequest, starting download ...");
//        try {
//            httpResponse = defaultHttpClient.execute(httpGet);
//            logger.infoLog("doDownloadRequest, downloaded");
//        } catch (Exception e) {
//            e.printStackTrace();
//            logger.failLog("doDownloadRequest, error downloading: " + e);
//        }
//        return httpResponse;
//    }
}
