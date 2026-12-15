package com.christophermicallef.messagegateway;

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

    public String getEmailAddress() {
        return emailAddress;
    }

    @Override
    public String toString() {
        return "Message{" +
                "text='" + text + '\'' +
                ", emailAddress='" + emailAddress + '\'' +
                '}';
    }
}
