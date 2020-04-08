package com.jetteam.daisyonline.classes;


/***/
public class ResponseResult {
    /* Variables */
    private String text;

    /** Constructor */
    public ResponseResult(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", text: " + this.text;
    }
}
