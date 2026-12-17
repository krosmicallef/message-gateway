package com.christophermicallef.messagegateway;

import com.christophermicallef.messagegateway.to.JokeMessage;
import com.christophermicallef.messagegateway.to.Message;
import com.christophermicallef.messagegateway.to.MessageType;
import com.christophermicallef.messagegateway.to.VerificationCodeMessage;
import com.christophermicallef.messagegateway.senders.MessageSender;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MessageListener {

    private static final Logger log = LoggerFactory.getLogger(MessageListener.class);

    private final ObjectMapper objectMapper;
    private final MessageSender messageSender;

    public MessageListener(ObjectMapper objectMapper, MessageSender messageSender) {
        this.objectMapper = objectMapper;
        this.messageSender = messageSender;
    }

    @KafkaListener(
            topics = "${app.kafka.jokes-sender-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listen(String payload) {
        process(payload, MessageType.JOKE);
    }

    @KafkaListener(
            topics = "${app.kafka.subscriber-codes-jokes-sender-topic:joke-subscriber-codes}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listenForSubscriberCodes(String payload) {
        process(payload, MessageType.VERIFICATION_CODE);
    }

    private void process(String payload, MessageType messageType) {
        try {
            Message message = switch (messageType) {
                case JOKE -> {
                    JokeMessage jokeMessage = objectMapper.readValue(payload, JokeMessage.class);
                    yield jokeMessage == null ? null : jokeMessage.toMessage();
                }
                case VERIFICATION_CODE -> {
                    VerificationCodeMessage verificationCodeMessage =
                            objectMapper.readValue(payload, VerificationCodeMessage.class);
                    yield verificationCodeMessage == null ? null : verificationCodeMessage.toMessage();
                }
            };
            if (message == null) {
                log.error("Kafka {} payload decoded to null. Expected a JSON object; payload: {}", messageType, payload);
                return;
            }
            log.info("Received {} message", messageType);
            messageSender.send(message);
        } catch (JsonProcessingException exception) {
            log.error("Could not deserialize Kafka {} payload. Payload: {}", messageType, payload, exception);
        }
    }
}
