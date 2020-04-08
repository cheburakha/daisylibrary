package com.jetteam.daisyonline.classes;


import java.util.ArrayList;


/***/
public class MultipleChoiceQuestion {
    /* Variables */
    private Choice question;
    private ArrayList<Choice> choices;

    /** Constructor */
    public MultipleChoiceQuestion(Choice question, ArrayList<Choice> choices) {
        this.question = question;
        this.choices = choices;
    }

    public Choice getQuestion() { return question; }
    public void setQuestion(Choice question) { this.question = question; }

    public ArrayList<Choice> getChoices() { return this.choices; }
    public void setChoices(ArrayList<Choice> choices) { this.choices = choices; }
}
