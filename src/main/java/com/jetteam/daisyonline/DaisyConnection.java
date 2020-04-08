package com.jetteam.daisyonline;


import com.jetteam.daisyonline.classes.*;
import javafx.application.Platform;
import javafx.scene.paint.Color;
import javafx.util.Pair;
import org.apache.http.HttpEntity;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ConnectTimeoutException;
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
    public enum STATE {
        DISCONNECTED, CONNECTING, DISCONNECTING, REJECTED, CONNECTED,
        NONE, OK, FAIL, REQUESTINGINPUT, TIMEOUT,
    };

    /* Constants */
    private final static int timeout = 15000;

    /* Variables */
    private String
            manufacturer = "samsung", model = "SM-G9700",
            release = "10", serial = "null", version = "0.3.5";
    private long sessionId = -1;
    private String phpSessId = null;

    private boolean
            isAutoLoadingRefs = false,
            isDebugging = false;

    private STATE connectionState = STATE.DISCONNECTED;
    private STATE reqeustState = STATE.NONE;

    private CredsManager creds;
    private HttpContext httpContext;
    private BasicCookieStore cookies;

    private LoggerInterface logger;

    /** Constructor */
    public DaisyConnection() {
        this.httpContext = new BasicHttpContext();
        this.cookies = new BasicCookieStore();
    }

    /* Getters/Setters */
    public CredsManager getCreds() { return this.creds; }
    public void setCreds(CredsManager creds) { this.creds = creds; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getRelease() { return release; }
    public void setRelease(String release) { this.release = release; }

    public LoggerInterface getLogger() { return logger; }
    public void setLogger(LoggerInterface logger) { this.logger = logger; }

    public STATE getConnectionState() { return connectionState; }
    public STATE getReqeustState() { return reqeustState; }

    public boolean getIsAutoLoadingRefs() { return isAutoLoadingRefs; }
    public void setIsAutoLoadingRefs(boolean isAutoLoadingRefs) { this.isAutoLoadingRefs = isAutoLoadingRefs; }

    public boolean getIsDebugging() { return isDebugging; }
    public void setIsDebugging(boolean isDebugging) { this.isDebugging = isDebugging; }

    /***/
    public boolean isConnected() { return this.connectionState == STATE.CONNECTED && (this.sessionId != -1 || this.phpSessId != null); }

    /***/
    private boolean checkResponse(@Nullable String response) {
        if (
                response == null || response.contains(SOAPPatterns.ERROR) || response.contains(SOAPPatterns.ERROREXECUTE) ||
                response.contains(SOAPPatterns.NOTFOUND) || response.contains(SOAPPatterns.FAULTCODE)
        ) {
            logger.failLog("checkResponse fail, response is:\n" + response);
            return false;
        }
        else return true;
    }

    /***/
    private String doRequest(String action, String soapBody) {
        String response = null;
        HttpResponse execute = null;
        HttpEntity entity = null;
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
            } else {
                HttpPost httpPost = new HttpPost( creds.getAddress() );
                StringEntity stringEntity = new StringEntity(soapBody, "UTF-8");
                stringEntity.setChunked(false);
                httpPost.setEntity(stringEntity);
                httpPost.addHeader("Accept-Encoding", "identity");
                httpPost.addHeader("SOAPAction", "/" + action);
                httpPost.setHeader("Content-Type", "text/xml; charset=utf-8");
                // logger.infoLog("doRequest, SOAP body: " + String.format("%1$s", soapBody));
                this.httpContext.setAttribute("http.cookie-store", this.cookies);
                execute = defaultHttpClient.execute(httpPost, this.httpContext);
            }
            if (execute != null) {
                int code = execute.getStatusLine().getStatusCode();
                if (code == 200 || code == 206) {
                    reqeustState = STATE.OK;
                    entity = execute.getEntity();
                    if (entity != null) response = EntityUtils.toString(entity);
                    else logger.failLog("doRequest, response entity is null");
                } else {
                    reqeustState = STATE.FAIL;
                    logger.failLog("doRequest, error response code: "+ code);
                }
            }
        } catch (ConnectTimeoutException te) {
            reqeustState = STATE.TIMEOUT;
            te.printStackTrace();
        } catch (Exception fe) {
            reqeustState = STATE.FAIL;
            fe.printStackTrace();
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
    @Nullable
    private String extractPHPSessID() {
        for (Cookie cookie : this.cookies.getCookies()) {
            if (cookie.getName().equals("PHPSESSID")) return String.valueOf(cookie.getValue());
        }
        return null;
    }

    /***/
    public boolean logOn() {
        if ( this.creds == null || !this.creds.isVAlid() ) {
            logger.infoLog("logOn, empty credentials");
        } else if ( this.connectionState == STATE.CONNECTING ) {
            logger.infoLog("logOn, already connecting");
        } else if ( this.connectionState != STATE.CONNECTED ) {
            String response = doRequest("logOn", String.format(SOAPRequests.logOn, this.creds.getUsername(), this.creds.getPassword()));
            if (isDebugging) logger.infoLog("logOn, logOn response: " + response);
            if (response == null) {
                logger.failLog("logOn, error: logOn response is null");
            } else if ( response.contains("<ns1:logOnResult>false</ns1:logOnResult>") ) {
                this.connectionState = STATE.REJECTED;
                logger.failLog("logOn, error: rejected");
            } else {
                response = doRequest("getServiceAttributes", SOAPRequests.getServiceAttributes);
                if (isDebugging) logger.infoLog("logOn, getServiceAttributes response: " + response);
                if ( response != null ) {
                    response = doRequest("setReadingSystemAttributes",
                            String.format(
                                    this.creds.isNonStandart() ? SOAPRequests.setReadingSystemAttributesExtended : SOAPRequests.setReadingSystemAttributesEssential,
                                    manufacturer, model, serial, version, release
                            )
                    );
                    if (isDebugging) logger.infoLog("logOn, setReadingSystemAttributes response: " + response);
                    if ( response != null ) {
                        this.connectionState = STATE.CONNECTED;
                        this.sessionId = this.extractSessionId();
                        this.phpSessId = this.extractPHPSessID();
                        logger.infoLog("logOn, success, id is: " + sessionId + "/" + phpSessId);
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
        if ( this.connectionState == STATE.DISCONNECTING) {
            logger.infoLog("logOff, already disconnecting");
        } else if ( this.connectionState == STATE.CONNECTED ) {
            this.connectionState = STATE.DISCONNECTING;
            String response = doRequest("logOff", SOAPRequests.logOff);
            this.cookies.clear();
            this.sessionId = -1;
            this.phpSessId = null;
            this.connectionState = STATE.DISCONNECTED;
            if ( this.checkResponse(response) && response.contains("<ns1:logOffResult>true</ns1:logOffResult>") ) {
                logger.infoLog("logOff, success");
            }
        } else {
            logger.infoLog("logOff, already logged off");
        }
        return this.isConnected();
    }

    /***/
    public String getCurrentLibraryApkLink() {
        return "http://av3715.ru/library/reception/android/av3715PocketReader.apk";
    }

    /***/
    private ContentListReference parseContentListRef(@NotNull String response) {
        ContentListReference reference = null;
        Matcher contentListRefMatcher = SOAPPatterns.contentListRef.matcher(response);
        if (contentListRefMatcher.find()) reference = new ContentListReference(contentListRefMatcher.group(1));
        return reference;
    }

    /***/
    private ResponseResult parseResult(@NotNull String response) {
        ResponseResult result = null;
        Matcher responseMatcher = SOAPPatterns.questionsResponse.matcher(response);
        if ( responseMatcher.find() ) result = new ResponseResult(responseMatcher.group(1));
        return result;
    }

    /***/
    private Choice parseInput(@NotNull String response) {
        Choice inputChoice = null;
        Matcher inputMatcher = SOAPPatterns.inputQuestion.matcher(response);
        if (inputMatcher.find()) {
            inputChoice = new Choice(inputMatcher.group(1), inputMatcher.group(1));
            inputChoice.setIsInput(true);
        }
        return inputChoice;
    }

    /***/
    private MultipleChoiceQuestion parseChoices(@NotNull String response) {
        MultipleChoiceQuestion multipleChoiceQuestion = null;
        Matcher multipleChoiceMatcher = SOAPPatterns.questionsResponseMultipleChoice.matcher(response);
        if ( multipleChoiceMatcher.find() ) {
            String parentId = multipleChoiceMatcher.group(1), parentLabel = multipleChoiceMatcher.group(2);
            if (isDebugging) logger.infoLog("parseChoices, question with choices found: " + parentLabel + "/" + parentId);

            Matcher choiceMatcher = SOAPPatterns.choice.matcher(multipleChoiceMatcher.group(3));
            ArrayList<Choice> choices = new ArrayList<>();
            while (choiceMatcher.find()) {
                String id = choiceMatcher.group(1), label = choiceMatcher.group(2);
                if (isDebugging) logger.infoLog("parseChoices, choice found: " + id + " " +  label);
                choices.add( new Choice(label, id) );
            }
            if (parentLabel != null && parentId != null)
                multipleChoiceQuestion = new MultipleChoiceQuestion(new Choice(parentLabel, parentId), choices);
        }
        return multipleChoiceQuestion;
    }

    /***/
    private ContentList parseContentList(@NotNull String response) {
        ContentList list = null;
        try {
            Matcher listMatcherLabeled = SOAPPatterns.contentListLabeled.matcher(response);
            Matcher listMatcher = SOAPPatterns.contentList.matcher(response);
            String parentId = null, parentLabel = null;
            ArrayList<ContentItem> items = null;

            if ( listMatcherLabeled.find() ) {
                parentId = listMatcherLabeled.group(1);
                parentLabel = listMatcherLabeled.group(2);
                if (isDebugging) logger.infoLog("parseContentList, labeled contentList ID=" + parentId + " label: " + parentLabel);
                list = new ContentList(parentId, parentLabel);

                Matcher itemMatcher = SOAPPatterns.contentItem.matcher(listMatcherLabeled.group(3));
                items = new ArrayList<>();
                while (itemMatcher.find()) {
                    String id = itemMatcher.group(1), label = itemMatcher.group(2);
                    if (isDebugging) logger.infoLog("parseContentList, item found: " + id + " " +  label);
                    items.add( new ContentItem(id, label) );
                }
                list.setItems(items);
                // if ( list.getLabel().equals("issued") ) {
                //     Iterator it = list.getItems().iterator();
                //     while (it.hasNext()) {}
                // }
            } else if ( listMatcher.find() ) {
                parentId = listMatcher.group(1);
                if (isDebugging) logger.infoLog("parseContentList, contentList ID=" + parentId);
                list = new ContentList(parentId, "defaultLabel");
                Matcher itemMatcher = SOAPPatterns.contentItem.matcher(listMatcher.group(2));
                items = new ArrayList<>();
                while (itemMatcher.find()) {
                    String id = itemMatcher.group(1), label = itemMatcher.group(2);
                    if (isDebugging) logger.infoLog("parseContentList, item found: " + id + " " +  label);
                    items.add( new ContentItem(id, label) );
                }
                list.setItems(items);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.failLog("parseContentList, got exception");
        }
        return list;
    }

    /***/
    public Object getQuestions(String questionId, String value) {
        if ( this.isConnected() ) {
            String response = doRequest("getContentList", String.format(SOAPRequests.getQuestions, questionId, value));
            if (isDebugging) logger.infoLog("getQuestions, response: " + response);
            if ( this.checkResponse(response) ) {
                try {
                    Choice inputChoice;
                    MultipleChoiceQuestion multipleChoiceQuestion;
                    ContentListReference reference;
                    ResponseResult result;
                    if ( (inputChoice = this.parseInput(response)) != null ) {
                        reqeustState = STATE.REQUESTINGINPUT;
                        if (isDebugging) logger.infoLog("getQuestions, input detected: " + inputChoice);
                        return inputChoice;
                    } else if ( (result = this.parseResult(response)) != null ) {
                        if (isDebugging) logger.infoLog("getQuestions, found result: " + result);
                        return result;
                    } else if ( (multipleChoiceQuestion = this.parseChoices(response)) != null ) {
                        if (isDebugging) logger.infoLog("getQuestions, found multipleChoiceQuestion: " + multipleChoiceQuestion);
                        return multipleChoiceQuestion;
                    } else if ( (reference = this.parseContentListRef(response)) != null ) {
                        if (isDebugging) logger.infoLog("getQuestions, found contentListRef: " + reference);
                        if (isAutoLoadingRefs) return this.getContentList(reference.getId());
                        else return reference;
                    } else return null;

                } catch (Exception e) {
                    e.printStackTrace();
                    logger.failLog("getQuestions, got exception");
                    return null;
                }
            } else return null;
        } else {
            logger.failLog("getQuestions, not logged");
            return null;
        }
    }

    /***/
    public ContentList getContentList(String id) {
        ContentList list = null;
        if ( this.isConnected() ) {
            logger.infoLog("getContentList, id: " + id);
            String response = doRequest("getContentList", String.format(SOAPRequests.getContentList, id) );
            if (isDebugging) logger.infoLog("getContentList, response: " + response);
            if ( this.checkResponse(response) ) list = this.parseContentList(response);
        } else {
            logger.failLog("getContentList, not logged");
        }
        return list;
    }

    /***/
    public Book getContentMeta(String resourceId) {
        Book book = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentMetadata", String.format(SOAPRequests.getContentMetadata, resourceId));
            if (isDebugging) logger.infoLog("getContentMeta, response: " + response);
            if ( this.checkResponse(response) ) {
                Matcher bookMatcher = SOAPPatterns.book.matcher(response);
                if (bookMatcher.find()) {
                    book = new Book(resourceId);
                    book.setContentId(bookMatcher.group(2));
                    book.setTitle(bookMatcher.group(1));
                    logger.infoLog("getContentMeta, book found: " + book);

                    Matcher bookMetaMatcher = SOAPPatterns.bookMeta.matcher(response);
                    while (bookMetaMatcher.find()) {
                        logger.infoLog("doBookInfo, meta_pattern groupCount: " + bookMetaMatcher.groupCount());
                        logger.infoLog("doBookInfo, group(1): " + bookMetaMatcher.group(1));
                        book.setUserRate( Integer.parseInt(bookMetaMatcher.group(2)) );
                    }
                }
            }
        } else {
            logger.failLog("getContentMeta, not logged");
        }
        return book;
    }

    /***/
    public ArrayList<BookResource> getContentResources(String resourceId) {
        ArrayList<BookResource> resources = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentResources", String.format(SOAPRequests.getContentResources, resourceId));
            if (isDebugging) logger.infoLog("getContentResources, response: " + response);
            if ( this.checkResponse(response) ) {
                resources = new ArrayList<>();
                Matcher rsMatcher = SOAPPatterns.resource.matcher(response);
                while ( rsMatcher.find() ) {
                    // url, mimeType, size, localURI
                    BookResource resource = new BookResource(rsMatcher.group(1), rsMatcher.group(2), Long.parseLong(rsMatcher.group(3)), rsMatcher.group(4));
                    logger.infoLog("getContentResources, resource found: " + resource.toString());
                    resources.add( resource );
                }
            }
        } else {
            logger.failLog("getContentResources, not logged");
        }
        return resources;
    }

    /***/
    public Book getContentItemFullInfo(ContentItem item) {
        logger.infoLog("getContentItemFullInfo, item: " + item);
        Book book = null;

        if ( this.isConnected() ) {
            if (item != null && item.getId() != null)
            book = this.getContentMeta(item.getId());
            if (book != null) {
                ArrayList<BookResource> resources = this.getContentResources(item.getId());
                if (resources != null) book.setResources( resources );
                else logger.failLog("getContentItemFullInfo, no resources found!");
            } else {
                logger.failLog("getContentItemFullInfo, no book found!");
            }
        } else {
            logger.failLog("getContentItemFullInfo, not logged");
        }
        return book;
    }

    /***/
    public boolean issueContent(String resourceId) {
        logger.infoLog("issueContent, resourceId: " + resourceId);
        boolean isIssued = false;
        if ( this.isConnected() ) {
            String response = doRequest("issueContent" , String.format(SOAPRequests.issueContent, resourceId));
            if (isDebugging) logger.infoLog("issueContent, response: " + response);
            if ( this.checkResponse(response) ) {
                Matcher issueMatcher = SOAPPatterns.issueContent.matcher(response);
                if (issueMatcher.find()) isIssued = Boolean.parseBoolean( issueMatcher.group(1) );
            }
        } else {
            logger.failLog("issueContent, not logged");
        }
        return isIssued;
    }

    /***/
    public boolean returnContent(String resourceId) {
        logger.infoLog("returnContent, resourceId: " + resourceId);
        boolean isReturned = false;
        if ( this.isConnected() ) {
            String response = doRequest("returnContent" , String.format(SOAPRequests.returnContent, resourceId));
            if (isDebugging) logger.infoLog("returnContent, response: " + response);
            if ( this.checkResponse(response) ) {
                Matcher returnMatcher = SOAPPatterns.returnContent.matcher(response);
                if (returnMatcher.find()) isReturned = Boolean.parseBoolean( returnMatcher.group(1) );
            }
        } else {
            logger.failLog("returnContent, not logged");
        }
        return isReturned;
    }

    /***/
    public String getBookmarks(String id) {
        logger.infoLog("getBookmarks, id: " + id);
        String bookmarkSet = null;
        if ( this.isConnected() ) {
            String response = doRequest("getBookmarks" , String.format(SOAPRequests.getBookmarks, id));
            logger.infoLog("getBookmarks, response: " + response);
            // TODO: implement getBookmarks
            if ( this.checkResponse(response) ) {
                // Matcher getBookmarksMatcher = SOAPPatterns.getBookmarks.matcher(response);
                // if (getBookmarksMatcher.find()) bookmarkSet = getBookmarksMatcher.group(1);
            }
        } else {
            logger.failLog("getBookmarks, not logged");
        }
        return bookmarkSet;
    }

    /***/
    public boolean setBookmarks(String id, String bookmarkSet) {
        logger.infoLog("setBookmarks, resourceId: " + id);
        boolean isSet = false;
        if ( this.isConnected() ) {
            String response = doRequest("setBookmarks" , String.format(SOAPRequests.setBookmarks, id, bookmarkSet));
            logger.infoLog("setBookmarks, response: " + response);
            // TODO: implement setBookmarks
            if ( this.checkResponse(response) ) {
                // Matcher setBookmarksMatcher = SOAPPatterns.setBookmarks.matcher(response);
                // if (setBookmarksMatcher.find()) isSet = Boolean.parseBoolean( setBookmarksMatcher.group(1) );
            }
        } else {
            logger.failLog("setBookmarks, not logged");
        }
        return isSet;
    }


    /***/
    public boolean rate(ContentItem item, String rateValue) {
        logger.infoLog("rate, resourceId: " + item.getId());
        boolean isRated = false;
        if ( this.isConnected() ) {
            // TODO: implement rate
        } else {
            logger.failLog("rate, not logged");
        }
        return isRated;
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
        httpGet.addHeader("Cookie", String.format("android=true;rate=0;dosessionid=%s;PHPSESSID=%s", this.sessionId, this.phpSessId));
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

}
