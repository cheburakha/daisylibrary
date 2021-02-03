package com.jetteam.daisyonline.classes;


/***/
public class BookResource {
    /* Variables */
    private String url;
    private String mimeType;
    private Long size;
    private String localURI;
    private int index = -1;

    /***/
    public BookResource(String url, String mimeType, Long size, String localURI, int index) {
        this.url = url;
        this.mimeType = mimeType;
        this.size = size;
        this.localURI = localURI;
        this.index = index;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }

    public Long getSize() { return size; }

    public String getLocalURI() { return localURI; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", url: " + this.url;
    }
}
