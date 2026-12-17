package com.christophermicallef.messagegateway.to;

public class Message {

    private String text;
    private String emailAddress;

    public Message() {
    }

    public Message(String text, String emailAddress) {
        this.text = text;
        this.emailAddress = emailAddress;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    @Override
    public String toString() {
        return "Message{" +
                "text='" + text + '\'' +
                ", emailAddress='" + emailAddress + '\'' +
                '}';
    }
}
