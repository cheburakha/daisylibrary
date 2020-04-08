package com.jetteam.daisyonline.classes;


/***/
public class ContentListReference {
    /* Variables */
    private String id;

    public ContentListReference(String id) {
        this.id = id;
    }

    public String getId() { return id; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", id: " + this.id;
    }
}
