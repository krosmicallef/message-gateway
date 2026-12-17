package com.christophermicallef.messagegateway.to;

public record JokeMessage(String emailAddress, String text) {

    public Message toMessage() {
        return new Message(text, emailAddress);
    }
}
