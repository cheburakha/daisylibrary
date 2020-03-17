package com.jetteam.daisylibrary.daisyonline.classes;


/***/
public class ContentItem {
    /* Variables */
    private String id;
    private String label;

    /** Constructor */
    public ContentItem(String id, String name) {
        this.id = id;
        this.label = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", label: " + this.label + ", id: " + this.id;
    }
}
