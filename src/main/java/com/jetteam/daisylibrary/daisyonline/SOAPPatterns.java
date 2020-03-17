package com.jetteam.daisylibrary.daisyonline;


import java.util.regex.Pattern;


/***/
public final class SOAPPatterns {
    /***/
    public static final Pattern multipleChoiceQuestion =
            Pattern.compile("<(?:ns1:)?questions>\\s*<(?:ns1:)?multipleChoiceQuestion id=\"([^\"]+)\">\\s*<(?:ns1:)?label>\\s*<(?:ns1:)?text>([^<>]+)</(?:ns1:)?text>\\s*(?:<(?:ns1:)?audio[^<>]*/>)?\\s*</(?:ns1:)?label>\\s*<(?:ns1:)?choices>(.*)</(?:ns1:)choices>");

    /***/
    public static final Pattern choice =
            Pattern.compile("<(?:ns1:)?choice id=\"([^\"]+)\">\\s*<(?:ns1:)?label>\\s*<(?:ns1:)?text>([^<>]+)</(?:ns1:)?text>\\s*(?:<(?:ns1:)?audio[^<>]*/>)?\\s*</ns1:label>\\s*</(?:ns1:)?choice>");

    /***/
    public static final Pattern question =
            Pattern.compile("<contentListRef>(.+?)</contentListRef>", Pattern.DOTALL);

    /***/
    public static final Pattern inputQuestion =
            Pattern.compile("<(?:ns1:)?questions>\\s*<(?:ns1:)?inputQuestion id=\"([^\"]+)\">\\s*<(?:ns1:)?inputTypes>\\s*<(?:ns1:)?input type=\"TEXT_ALPHANUMERIC\"/>\\s*</(?:ns1:)?inputTypes>\\s*<(?:ns1:)?label>\\s*<(?:ns1:)?text>([^<>]+)</(?:ns1:)?text>\\s*(?:<(?:ns1:)?audio[^<>]*/>)?\\s*</(?:ns1:)?label>\\s*</(?:ns1:)?inputQuestion>\\s*</(?:ns1:)?questions>");

    /***/
    public static final Pattern contentList =
            Pattern.compile("<(?:ns1:)?contentList [^<>]*id=\"([^\"]+)\"[^<>]*>\\s*<(?:ns1:)?label>\\s*<(?:ns1:)?text>([^<>]+)</(?:ns1:)?text>\\s*</(?:ns1:)?label>(.*)</(?:ns1:)?contentList>");

    /***/
    public static final Pattern contentItem =
            Pattern.compile("<(?:ns1:)?contentItem id=\"([^\"]+)\">\\s*<(?:ns1:)?label>\\s*<ns1:text>([^<>]+)</(?:ns1:)?text>\\s*</(?:ns1:)?label>\\s*</(?:ns1:)?contentItem>");

    /***/
    public static final Pattern book =
            Pattern.compile("<[^<>]*title>([^<>]+)</[^<>]*title>.*<[^<>]*identifier>([^<>]+)</[^<>]*identifier>");

    /***/
    public static final Pattern bookMeta =
            Pattern.compile("<[^<>]*meta name=\"([^\"]+)\" content=\"([^\"]+)\"/>", 32);

    /***/
    public static final Pattern resource =
            Pattern.compile("<ns1:resource uri=\"([^\"]+)\" mimeType=\"([^\"]+)\" size=\"([^\"]+)\" localURI=\"([^\"]+)\"/>");

    /***/
    public static final Pattern issueContent =
            Pattern.compile("<ns1:issueContentResult>(.+?)</ns1:issueContentResult>", Pattern.DOTALL);

    /***/
    public static final Pattern returnContent =
            Pattern.compile("<ns1:returnContentResult>(.+?)</ns1:returnContentResult>", Pattern.DOTALL);

    /***/
    public static final String ERROR = "INCORRECT REQUEST";

    /***/
    public static final Pattern BOOKFOLDER =
            Pattern.compile("/books/([A-Za-z0-9]+)/\\s*([A-Za-z0-9_.]+)" , Pattern.DOTALL);
}
