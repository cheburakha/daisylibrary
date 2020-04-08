package com.jetteam.daisyonline;


/***/
public final class SOAPRequests {
    /***/
    public static final String logOn =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
            "<SOAP-ENV:Header />" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">" +
                "<do:logOn>" +
                    "<do:username>%1$s</do:username>" +
                    "<do:password>%2$s</do:password>" +
                "</do:logOn>" +
            "</SOAP-ENV:Body>" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String logOff =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
            "<SOAP-ENV:Header />" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">" +
                "<do:logOff></do:logOff>" +
            "</SOAP-ENV:Body>" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getServiceAttributes =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
            "<SOAP-ENV:Header />" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">" +
                "<do:getServiceAttributes />" +
            "</SOAP-ENV:Body>" +
        "</SOAP-ENV:Envelope>";



    /***/
    public static final String setReadingSystemAttributesEssential =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:kxo=\"http://www.daisy.org/DRM/2005/KeyExchange\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:bm=\"http://www.daisy.org/z3986/2005/bookmark/\" xmlns:xenc=\"http://www.w3.org/2001/04/xmlenc#\" xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
            "<SOAP-ENV:Body>\n" +
                "<do:setReadingSystemAttributes>\n" +
                    "<do:readingSystemAttributes>\n" +
                        "<do:manufacturer>av3715.ru (%1$s)</do:manufacturer>\n" +   // manufacturer
                        "<do:model>av3715.ru Pocket Reader (%2$s)</do:model>\n" +   // model
                        "<do:serialNumber>%3$s</do:serialNumber>\n" +               // serial
                        "<do:version>%4$s (Android %5$s)</do:version>\n" +          // version / release
                        "<do:config>\n" +
                            "<do:supportsMultipleSelections>false</do:supportsMultipleSelections>\n" +
                            "<do:preferredUILanguage>ru-RU</do:preferredUILanguage>\n" +
                            "<do:supportedContentFormats>\n" +
                                "<do:contentFormat>ANSI/NISO Z39.86-2002</do:contentFormat>\n" +
                                "<do:contentFormat>ANSI/NISO Z39.86-2005</do:contentFormat>\n" +
                                "<do:contentFormat>DAISY 2.0</do:contentFormat>\n" +
                                "<do:contentFormat>Daisy 2.02</do:contentFormat>\n" +
                            "</do:supportedContentFormats>\n" +
                            "<do:supportedContentProtectionFormats>\n" +
                            "<do:protectionFormat>PDTB2</do:protectionFormat>\n" +
                            "</do:supportedContentProtectionFormats>\n" +
                            "<do:supportedMimeTypes>\n" +
                                "<do:mimeType type=\"audio/mpeg\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/plain\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/xml\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/html\"></do:mimeType>\n" +
                            "</do:supportedMimeTypes>\n" +
                            "<do:supportedInputTypes>\n" +
                            "</do:supportedInputTypes>\n" +
                            "<do:requiresAudioLabels>false</do:requiresAudioLabels>\n" +
                        "</do:config>\n" +
                    "</do:readingSystemAttributes>\n" +
                "</do:setReadingSystemAttributes>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String setReadingSystemAttributesExtended =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:kxo=\"http://www.daisy.org/DRM/2005/KeyExchange\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:bm=\"http://www.daisy.org/z3986/2005/bookmark/\" xmlns:xenc=\"http://www.w3.org/2001/04/xmlenc#\" xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
            "<SOAP-ENV:Body>\n" +
                "<do:setReadingSystemAttributes>\n" +
                    "<do:readingSystemAttributes>\n" +
                        "<do:manufacturer>av3715.ru (%1$s)</do:manufacturer>\n" +   // manufacturer
                        "<do:model>av3715.ru Pocket Reader (%2$s)</do:model>\n" +   // model
                        "<do:serialNumber>%3$s</do:serialNumber>\n" +               // serial
                        "<do:version>%4$s (Android %5$s)</do:version>\n" +          // version / release
                        "<do:config>\n" +
                            "<do:supportsMultipleSelections>false</do:supportsMultipleSelections>\n" +
                            "<do:preferredUILanguage>ru-RU</do:preferredUILanguage>\n" +
                            "<do:supportedContentFormats>\n" +
                                "<do:contentFormat>ANSI/NISO Z39.86-2002</do:contentFormat>\n" +
                                "<do:contentFormat>ANSI/NISO Z39.86-2005</do:contentFormat>\n" +
                                "<do:contentFormat>DAISY 2.0</do:contentFormat>\n" +
                                "<do:contentFormat>Daisy 2.02</do:contentFormat>\n" +
                            "</do:supportedContentFormats>\n" +
                            "<do:supportedContentProtectionFormats>\n" +
                            "<do:protectionFormat>PDTB2</do:protectionFormat>\n" +
                            "</do:supportedContentProtectionFormats>\n" +
                            "<do:supportedMimeTypes>\n" +
                                "<do:mimeType type=\"audio/mpeg\"></do:mimeType>\n" +
                                "<do:mimeType type=\"audio/x-lkf\"></do:mimeType>\n" +
                                "<do:mimeType type=\"application/smil\"></do:mimeType>\n" +
                                "<do:mimeType type=\"application/lgk\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/plain\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/xml\"></do:mimeType>\n" +
                                "<do:mimeType type=\"text/html\"></do:mimeType>\n" +
                            "</do:supportedMimeTypes>\n" +
                            "<do:supportedInputTypes>\n" +
                                "<do:input type=\"TEXT_ALPHANUMERIC\"></do:input>\n" +
                                "<do:input type=\"TEXT_NUMERIC\"></do:input>\n" +
                                "<do:input type=\"TEXT_AUDIO\"></do:input>\n" +
                            "</do:supportedInputTypes>\n" +
                            "<do:requiresAudioLabels>false</do:requiresAudioLabels>\n" +
                        "</do:config>\n" +
                    "</do:readingSystemAttributes>\n" +
                "</do:setReadingSystemAttributes>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getContentList =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:getContentList>\n" +
                    "<do:id>%1$s</do:id>\n" +   // id
                    "<do:firstItem>0</do:firstItem>\n" +
                    "<do:lastItem>-1</do:lastItem>\n" +
                "</do:getContentList>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getQuestions =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:getQuestions xmlns=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                    "<do:userResponses>\n" +
                        "<do:userResponse questionID=\"%1$s\" value=\"%2$s\" />\n" +
                    "</do:userResponses>\n" +
                "</do:getQuestions>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getContentResources =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:getContentResources>\n" +
                    "<do:contentID>%1$s</do:contentID>\n" + // content id
                "</do:getContentResources>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getContentMetadata =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:getContentMetadata>\n" +
                    "<do:contentID>%1$s</do:contentID>\n" + // content id
                "</do:getContentMetadata>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String issueContent =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:issueContent>\n" +
                    "<do:contentID>%1$s</do:contentID>\n" + // content id (pub_1)
                "</do:issueContent>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String returnContent =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:returnContent>\n" +
                    "<do:contentID>%1$s</do:contentID>\n" + // content id
                "</do:returnContent>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String getBookmarks =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:getBookmarks>\n" +
                    "<do:contentID>%s</do:contentID>\n" +
                "</do:getBookmarks>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";

    /***/
    public static final String setBookmarks =
        "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "<SOAP-ENV:Header />\n" +
            "<SOAP-ENV:Body xmlns:do=\"http://www.daisy.org/ns/daisy-online/\">\n" +
                "<do:setBookmarks>\n" +
                    "<do:contentID>%s</do:contentID>\n" +
                    "<do:bookmarkSet>%s</do:bookmarkSet>\n" +
                "</do:setBookmarks>\n" +
            "</SOAP-ENV:Body>\n" +
        "</SOAP-ENV:Envelope>";
}
