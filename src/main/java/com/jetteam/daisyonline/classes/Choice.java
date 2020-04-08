package com.jetteam.daisyonline.classes;


/***/
public class Choice {
    /* Variables */
    private String label;
    private String id;
    private boolean isInput = false;

    /** Constructor */
    public Choice(String label, String id) {
        this.label = label;
        this.id = id;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public boolean getIsInput() { return isInput; }
    public void setIsInput(boolean input) { isInput = input; }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", label: " + this.label + ", id: " + this.id;
    }
}
