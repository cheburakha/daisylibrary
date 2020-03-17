package com.jetteam.daisylibrary.daisyonline.classes;


/***/
public class BookResource {
    /* Constants */
    public static final String LGK = ".lgk", LKF = ".lkf", MP3 = ".mp3";
    public enum TYPE { PLAYLIST, ENCRYPTEDFILE, FILE, };

    /* Variables */
    private String url;
    private String mimeType;
    private Long size;
    private String localURI;

    /***/
    public BookResource(String url, String mimeType, Long size, String localURI) {
        this.url = url;
        this.mimeType = mimeType;
        this.size = size;
        this.localURI = localURI;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", url: " + this.url;
    }
}
