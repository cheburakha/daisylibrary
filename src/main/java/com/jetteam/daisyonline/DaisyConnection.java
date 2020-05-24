package com.jetteam.daisyonline;


import com.jetteam.daisyonline.classes.*;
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
        HttpResponse executed = null;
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
            this.httpContext.setAttribute("http.cookie-store", this.cookies);
            HttpPost httpPost = new HttpPost( creds.getAddress() );
            StringEntity stringEntity = new StringEntity(soapBody, "UTF-8");
            stringEntity.setChunked(false);
            httpPost.setEntity(stringEntity);
            httpPost.addHeader("Accept-Encoding", "identity");
            httpPost.addHeader("SOAPAction", "/" + action);
            httpPost.setHeader("Content-Type", "text/xml; charset=utf-8");
            if (isDebugging) logger.infoLog("doRequest, SOAP body: " + String.format("%1$s", soapBody));
            if ( (executed = defaultHttpClient.execute(httpPost, this.httpContext)) != null ) {
                int code = executed.getStatusLine().getStatusCode();
                if (code == 200 || code == 206) {
                    reqeustState = STATE.OK;
                    entity = executed.getEntity();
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
        logger.infoLog( String.format("getQuestions, questionId/value: \"%s\"/\"%s\"", questionId, value) );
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
                        if (isAutoLoadingRefs) {
                            logger.infoLog( String.format("autoloading refs is on, getting reference by id \"%s\"", reference.getId()) );
                            return this.getContentList(reference.getId());
                        }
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
        logger.infoLog("getContentList, id: " + id);
        ContentList list = null;
        if ( this.isConnected() ) {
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
        logger.infoLog("getContentMeta, resourceId: " + resourceId);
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
        logger.infoLog("getContentResources, resourceId: " + resourceId);
        ArrayList<BookResource> resources = null;
        if ( this.isConnected() ) {
            String response = doRequest("getContentResources", String.format(SOAPRequests.getContentResources, resourceId));
            if (isDebugging) logger.infoLog("getContentResources, response: " + response);
            if ( this.checkResponse(response) ) {
                resources = new ArrayList<>();
                Matcher rsMatcher = SOAPPatterns.resource.matcher(response);
                int index = -1;
                while ( rsMatcher.find() ) {
                    // url, mimeType, size, localURI
                    BookResource resource = new BookResource(rsMatcher.group(1), rsMatcher.group(2), Long.parseLong(rsMatcher.group(3)), rsMatcher.group(4), ++index);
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
}
