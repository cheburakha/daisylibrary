package com.jetteam.daisylibrary.daisyonline.classes;


import java.util.ArrayList;


/***/
public class Book {
    /* Variables */
    private String contentId; // like "b48211"
    private String title;
    private String language; // ru-RU locale alike
    private String description;
    private String narrator;
    private Long size;
    private Integer userRate;

    private boolean isIssued = false; // is in favourites

    private ArrayList<BookResource> resources;

    /** Constructor */
    public Book(String contentId) {
        this.contentId = contentId;

        this.resources = new ArrayList<BookResource>();
    }

    public Integer getUserRate() { return userRate; }
    public void setUserRate(Integer userRate) { this.userRate = userRate; }

    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public ArrayList<BookResource> getResources() { return resources; }
    public void setResources(ArrayList<BookResource> resources) { this.resources = resources; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", title: " + this.title;
    }
}
