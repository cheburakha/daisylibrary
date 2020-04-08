package com.jetteam.daisyonline.classes;


import java.util.ArrayList;


/***/
public class ContentList {
    /* Variables */
    private String id;
    private String label;

    private ArrayList<ContentItem> items;

    /** Constructor */
    public ContentList(String id, String name) {
        this.id = id;
        this.label = name;

        this.items = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public ArrayList<ContentItem> getItems() { return items; }
    public void setItems(ArrayList<ContentItem> items) { this.items = items; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", label: " + this.label + ", id: " + this.id;
    }
}
