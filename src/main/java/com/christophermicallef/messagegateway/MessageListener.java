package com.christophermicallef.messagegateway;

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
            topics = "${app.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listen(String payload) {
        try {
            Message message = objectMapper.readValue(payload, Message.class);
            log.info("Received message: {}", message.getText());
            messageSender.send(message);
        } catch (JsonProcessingException exception) {
            log.error("Could not deserialize Kafka payload as Message. Payload: {}", payload, exception);
        }
    }
}
