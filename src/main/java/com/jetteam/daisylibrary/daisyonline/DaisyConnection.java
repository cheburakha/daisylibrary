package com.jetteam.daisylibrary.daisyonline;


import com.jetteam.daisylibrary.LoggerInterface;
import com.jetteam.daisylibrary.daisyonline.classes.*;
import org.apache.http.HttpEntity;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.cookie.Cookie;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicHttpRequest;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;


/***/
public class DaisyConnection {
    /***/
    public enum STATE { DISCONNECTED, CONNECTING, REJECTED, CONNECTED, };

    /* Constants */
    private final int timeout = 15000;

    /* Variables */
    private String address, username, password;
    private String manufacturer = "samsung", model = "SM-G9700",
            release = "10", serial = "null", version = "0.3.5";
    private long sessionId = -1;
    private STATE state = STATE.DISCONNECTED;
    private boolean // Flags
            isLogged = false,
            isDismissed = false,
            isRequestingInput = false;

    private HttpContext httpContext;
    private BasicCookieStore cookies;
    private ArrayList<ContentList> menu;
    private LoggerInterface logger;

    /** Constructor */
    public DaisyConnection() {
        this.httpContext = new BasicHttpContext();
        this.cookies = new BasicCookieStore();
        this.menu = new ArrayList<>();
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getRelease() { return release; }
    public void setRelease(String release) { this.release = release; }

    public LoggerInterface getLogger() { return logger; }
    public void setLogger(LoggerInterface logger) { this.logger = logger; }

    public STATE getState() { return state; }

    /***/
    public boolean isConnected() { return this.isLogged && this.sessionId != -1; }

    /***/
    private boolean checkResponse(@Nullable String response) {
        if (response == null || response.contains(SOAPPatterns.ERROR)) {
            logger.failLog("checkResponse fail, response is:\n" + response);
            return false;
        }
        else return true;
    }

    /***/
    private String doRequest(String action, String soapBody) {
        String response = null;
        HttpResponse execute = null;
        DefaultHttpClient defaultHttpClient = new DefaultHttpClient();

        // defaultHttpClient.getConnectionManager().getSchemeRegistry().register( new Scheme("https", SSLSocketFactory.getSocketFactory(), 443) );
        SSLSocketFactory socketFactory = SSLSocketFactory.getSocketFactory();
        socketFactory.setHostnameVerifier(new CustomHostnameVerifier());
        Scheme scheme = (new Scheme("https", socketFactory, 443));
        defaultHttpClient.getConnectionManager().getSchemeRegistry().register(scheme);

        HttpParams params = defaultHttpClient.getParams();
        HttpConnectionParams.setConnectionTimeout(params, timeout);
        HttpConnectionParams.setSoTimeout(params, timeout);
        try {
            if ( action.equals("getm3u") ) {
                HttpGet httpGet = new HttpGet(soapBody);
                this.httpContext.setAttribute("http.cookie-store", this.cookies);
                execute = defaultHttpClient.execute(httpGet, this.httpContext);
                int statusCode = execute.getStatusLine().getStatusCode();
                if (statusCode == 200) {
                    HttpEntity entity = execute.getEntity();
                    if (entity != null) response = EntityUtils.toString(entity);
                    else logger.failLog("doRequest, getm3u entity is null");
                }
                else logger.failLog("doRequest, error response code: "+ statusCode);
            } else {
                HttpPost httpPost = new HttpPost(address);
                StringEntity stringEntity = new StringEntity(soapBody, "UTF-8");
                stringEntity.setChunked(false);
                httpPost.setEntity(stringEntity);
                httpPost.addHeader("Accept-Encoding", "identity");
                httpPost.addHeader("SOAPAction", "/" + action);
                httpPost.setHeader("Content-Type", "text/xml; charset=utf-8");
                // logInfo("doRequest, SOAP body: " + String.format("%1$s", new Object[]{soapBody}));
                try {
                    this.httpContext.setAttribute("http.cookie-store", this.cookies);
                    execute = defaultHttpClient.execute(httpPost, this.httpContext);
                    if (execute.getStatusLine().getStatusCode() == 200) {
                        HttpEntity entity2 = execute.getEntity();
                        response = entity2 != null ? EntityUtils.toString(entity2) : null;
                    }
                    else logger.failLog("doRequest, Failed to download file");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    /***/
    private long extractSessionId() {
        for (Cookie cookie : this.cookies.getCookies()) {
            logger.infoLog("extractSessionId, cookie: " + cookie.getName() + "=" + cookie.getValue());
            if (cookie.getName().equals("dosessionid")) return Long.parseLong( cookie.getValue() );
        }
        return -1;
    }

    /***/
    public boolean logOn() {
        if ( this.address == null || this.username == null || this.password == null || this.address.length() == 0 || this.username.length() == 0 ) {
            logger.infoLog("logOn, empty credentials");
        } else if ( !this.isLogged ) {
            String response = doRequest("logOn", String.format(SOAPRequests.logOn, this.username, this.password));
            if (response == null) {
                logger.failLog("logOn, error: response is null");
            } else if ( response.contains("<ns1:logOnResult>false</ns1:logOnResult>") ) {
                this.state = STATE.REJECTED;
                logger.failLog("logOn, error: rejected");
            } else {
                if ( doRequest("getServiceAttributes", SOAPRequests.getServiceAttributes) != null ) {
                     if ( doRequest("setReadingSystemAttributes", String.format(SOAPRequests.setReadingSystemAttributes, manufacturer, model, serial, version, release)) != null ) {
                         this.isLogged = true;
                         this.state = STATE.CONNECTED;
                         this.sessionId = this.extractSessionId();
                         logger.infoLog("logOn, success, id is: " + sessionId);
                     }
                }
            }
        } else {
            logger.infoLog("logOn, already logged");
        }
        return this.isConnected();
    }

    /***/
    public boolean logOff() {
        if ( this.isLogged ) {
            String response = doRequest("logOff", SOAPRequests.logOff);
            this.isLogged = false;
            this.sessionId = -1;
            this.state = STATE.DISCONNECTED;
            if ( this.checkResponse(response) && response.contains("<ns1:logOffResult>true</ns1:logOffResult>") ) {
                logger.infoLog("logOff, success");
            }
        } else {
            logger.infoLog("logOff, already logged off");
        }
        return this.isLogged;
    }

    /***/
    public String getCurrentLibraryApkLink() {
        return "http://av3715.ru/library/reception/android/av3715PocketReader.apk";
    }

    /***/
    private String parseQuestion(@NotNull String response) {
        String question = null;
        Matcher questionMatcher = SOAPPatterns.question.matcher(response);
        if (questionMatcher.find()) question = questionMatcher.group(1);
        return question;
    }

    /***/
    private ArrayList<ContentList> parseChoices(String response) {
        if (response != null) {
            isRequestingInput = false;
            menu.clear();
            try {
                String parentId = "?", parentLabel = "?";
                Matcher multipleChoiceMatcher = SOAPPatterns.multipleChoiceQuestion.matcher(response);
                if (multipleChoiceMatcher.find()) {
                    parentId = multipleChoiceMatcher.group(1);
                    parentLabel = multipleChoiceMatcher.group(2);
                    logger.infoLog("parseChoices, menu line found: " + parentId + " " +  parentLabel);

                    Matcher choiceMatcher = SOAPPatterns.choice.matcher(multipleChoiceMatcher.group(3));
                    while (choiceMatcher.find()) {
                        String id = choiceMatcher.group(1), label = choiceMatcher.group(2);
                        logger.infoLog("parseChoices, menu section found: " + id + " " +  label);
                        menu.add( new ContentList(id, label) );
                    }
                }
                try {
                    Matcher inputMatcher = SOAPPatterns.inputQuestion.matcher(response);
                    if (inputMatcher.find()) {
                        parentId = inputMatcher.group(1);
                        parentLabel = inputMatcher.group(1);
                        isRequestingInput = true;
                        logger.infoLog("parseChoices, input detected: " + parentId + " " + parentLabel);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                    logger.failLog("parseChoices, got exception");
                }
            } catch (Exception e3) {
                e3.printStackTrace();
                logger.failLog("parseChoices, got exception");
            }
        }
        return menu;
    }

    /***/
    private ContentList parseContentList(@NotNull String response) {
        ContentList list = null;
        try {
            Matcher listMatcher = SOAPPatterns.contentList.matcher(response);
            if (listMatcher.find()) {
                String parentId = listMatcher.group(1), parentLabel = listMatcher.group(2);
                logger.infoLog("parseContentList, contentList ID=" + parentId + " label: " + parentLabel);
                list = new ContentList(parentId, parentLabel);

                Matcher itemMatcher = SOAPPatterns.contentItem.matcher(listMatcher.group(3));
                ArrayList<ContentItem> items = new ArrayList<>();
                while (itemMatcher.find()) {
                    String id = itemMatcher.group(1), label = itemMatcher.group(2);
                    logger.infoLog("parseContentList, item found: " + id + " " +  label);
                    items.add( new ContentItem(id, label) );
                }
                list.setItems(items);
                // if ( list.getLabel().equals("issued") ) {
                //     Iterator it = list.getItems().iterator();
                //     while (it.hasNext()) {}
                // }
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.failLog("parseContentList, got exception");
            this.uploadExceptions();
        }
        return list;
    }

    /***/
    public ArrayList<ContentList> getRoot() {
        ArrayList<ContentList> list = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentList", SOAPRequests.getContentListDefault);
            logger.infoLog("getRoot, response: " + response);
            if ( this.checkResponse(response) ) list = this.parseChoices(response);
        } else {
            logger.infoLog("getRoot, not logged");
        }
        return list;
    }

    /***/
    public ArrayList<ContentList> getBack() {
        ArrayList<ContentList> list = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentList", String.format(SOAPRequests.getContentListQuestion, "back", ""));
            logger.infoLog("getBack, response: " + response);

            if ( this.checkResponse(response) ) list = this.parseChoices(response);
        } else {
            logger.infoLog("getBack, not logged");
        }
        return list;
    }

    /***/
    public ContentList getSectionInfoById(String id) {
        ContentList list = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentList", String.format(SOAPRequests.getContentList, id) );
            logger.infoLog("getSectionInfoById, response: " + response);

            if ( this.checkResponse(response) ) list = this.parseContentList(response);
        } else {
            logger.infoLog("getSectionInfoById, not logged");
        }
        return list;
    }

    /***/
    public ContentList getSection(String id) {
        ContentList list = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentList", String.format(SOAPRequests.getContentListQuestion, "root", id) );
            logger.infoLog("getSection, response: " + response);

            if ( this.checkResponse(response) ) {
                String question = this.parseQuestion(response);
                if (question != null) list = this.getSectionInfoById(question);
                else list = this.parseContentList(response);
            }
        } else {
            logger.infoLog("getSection, not logged");
        }
        return list;
    }

    /***/
    public Book getContentMeta(String resourceId) {
        Book book = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentMetadata", String.format(SOAPRequests.getContentMetadata, resourceId));
            logger.infoLog("getContentMeta, response: " + response);

            if ( this.checkResponse(response) && response.contains("ns1:content") ) {
                Matcher bookMatcher = SOAPPatterns.book.matcher(response);
                if (bookMatcher.find()) {
                    book = new Book(resourceId);
                    book.setContentId(bookMatcher.group(2));
                    book.setTitle(bookMatcher.group(1));

                    Matcher bookMetaMatcher = SOAPPatterns.bookMeta.matcher(response);
                    while (bookMetaMatcher.find()) {
                        logger.infoLog("doBookInfo, meta_pattern groupCount: " + bookMetaMatcher.groupCount());
                        logger.infoLog("doBookInfo, group(1): " + bookMetaMatcher.group(1));
                        book.setUserRate( Integer.parseInt(bookMetaMatcher.group(2)) );
                    }
                }
            }
        } else {
            logger.infoLog("getContentMeta, not logged");
        }
        return book;
    }

    /***/
    public ArrayList<BookResource> getContentResources(String resourceId) {
        ArrayList<BookResource> resources = null;
        if ( this.isLogged && this.sessionId != -1 ) {
            String response = doRequest("getContentResources", String.format(SOAPRequests.getContentResources, resourceId));
            logger.infoLog("getContentResources, response: " + response);

            if ( this.checkResponse(response) ) {
                resources = new ArrayList<BookResource>();
                Matcher rsMatcher = SOAPPatterns.resource.matcher(response);
                while ( rsMatcher.find() ) {
                    // url, mimeType, size, localURI
                    BookResource resource = new BookResource(rsMatcher.group(1), rsMatcher.group(2), Long.parseLong(rsMatcher.group(3)), rsMatcher.group(4));
                    logger.infoLog("getContentResources, resource found: " + resource.toString());
                    resources.add( resource );
                }
            }
        } else {
            logger.infoLog("getContentResources, not logged");
        }
        return resources;
    }

    /***/
    public boolean issueContent(String resourceId) {
        boolean isIssued = false;
        if ( this.isConnected() ) {
            String response = doRequest("issueContent" , String.format(SOAPRequests.issueContent, resourceId));
            logger.infoLog("issueContent, response: " + response);

            if ( this.checkResponse(response) ) {
                Matcher issueMatcher = SOAPPatterns.issueContent.matcher(response);
                if (issueMatcher.find()) isIssued = Boolean.parseBoolean( issueMatcher.group(1) );
            }
        } else {
            logger.infoLog("issueContent, not logged");
        }
        return isIssued;
    }

    /***/
    public boolean returnContent(String resourceId) {
        boolean isReturned = false;
        if ( this.isConnected() ) {
            String response = doRequest("returnContent" , String.format(SOAPRequests.returnContent, resourceId));
            logger.infoLog("returnContent, response: " + response);

            if ( this.checkResponse(response) ) {
                Matcher returnMatcher = SOAPPatterns.returnContent.matcher(response);
                if (returnMatcher.find()) isReturned = Boolean.parseBoolean( returnMatcher.group(1) );
            }
        } else {
            logger.infoLog("returnContent, not logged");
        }
        return isReturned;
    }

    /***/
    public ContentList search(String requestString) {
        ContentList list = null;
        logger.infoLog("search, requestString: " + requestString);
        if ( this.isConnected() ) {
            String response = doRequest("searchRequest", String.format(SOAPRequests.getContentListQuestion, "searchrequest", requestString));
            logger.infoLog("search, response: " + response);

            if ( this.checkResponse(response) ) {
                String question = this.parseQuestion(response);
                if (question != null) list = this.getSectionInfoById(question);
                else list = this.parseContentList(response);
            }
        } else {
            logger.infoLog("search, not logged");
        }
        return list;
    }

    /***/
    public void rate() {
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

    /***/
    private HttpResponse doDownloadRequest(String uri, String firstHeader) {
        HttpResponse httpResponse = null;
        DefaultHttpClient defaultHttpClient = new DefaultHttpClient();
        HttpGet httpGet = new HttpGet(uri);
        if (firstHeader.length() > 0) httpGet.addHeader("Range", firstHeader);
        httpGet.addHeader("Cookie", "android=true;rate=0;dosessionid=" + this.sessionId);
        logger.infoLog("doDownloadRequest, starting download ...");
        try {
            httpResponse = defaultHttpClient.execute(httpGet);
            logger.infoLog("doDownloadRequest, downloaded");
        } catch (Exception e) {
            e.printStackTrace();
            logger.failLog("doDownloadRequest, error downloading: " + e);
        }
        return httpResponse;
    }

    /***/
    public Vector uploadExceptions(JError... jVarArr) {
        logger.infoLog("HTTPPut, upload exceptions to " + "http://78.107.252.224/do/log_exceptions.php");
        try {
           // if (jVarArr[0] != null) {
           //     a.a(jVarArr[0]);
           // }
           // Vector a2 = a.a();
           // if (a2.size() != 0) {
           //     DefaultHttpClient defaultHttpClient = new DefaultHttpClient();
           //     HttpPost httpPost = new HttpPost("http://78.107.252.224/do/log_exceptions.php");
           //     JSONArray jSONArray = new JSONArray();
           //     Vector vector = new Vector();
           //     for (int i = 0; i < a2.size(); i++) {
           //         jSONArray.put(((j) a2.get(i)).a());
           //         vector.add(((j) a2.get(i)).a);
           //     }
           //     JSONObject jSONObject = new JSONObject();
           //     jSONObject.put("model", Build.MODEL);
           //     jSONObject.put("manufacturer", Build.MANUFACTURER);
           //     jSONObject.put("build_version", Build.VERSION.RELEASE);
           //     jSONObject.put("version", i.e);
           //     jSONObject.put("exceptions", jSONArray);
           //     httpPost.setEntity(new StringEntity(jSONObject.toString()));
           //     Log.v("HTTPPut", "Connect to " + "http://78.107.252.224/do/log_exceptions.php" + "...");
           //     HttpResponse execute = defaultHttpClient.execute(httpPost);
           //     if (execute == null) {
           //         Log.e("HTTPGet", "Response is null");
           //     } else if (execute.getStatusLine().getStatusCode() == 200) {
           //         a.a(vector);
           //     } else {
           //         Log.d("HTTPPut", "Incorrect response code: " + execute.getStatusLine().getStatusCode());
           //     }
           // }
        } catch (Exception e) {
            logger.failLog("HTTPPut, Exception");
            e.printStackTrace();
        }

        return null;
    }

}
