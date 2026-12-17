package com.christophermicallef.messagegateway.to;

public record VerificationCodeMessage(String email, String code) {

    public Message toMessage() {
        return new Message(code, email);
    }
}
