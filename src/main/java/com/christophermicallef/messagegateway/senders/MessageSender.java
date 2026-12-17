package com.christophermicallef.messagegateway.senders;

import com.christophermicallef.messagegateway.to.Message;

/** Sends a message through a configured delivery channel. */
public interface MessageSender {

    void send(Message message);
}
