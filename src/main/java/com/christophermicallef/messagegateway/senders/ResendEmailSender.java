package com.christophermicallef.messagegateway.senders;

import com.christophermicallef.messagegateway.to.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Sends plain-text email through the Resend HTTP API. */
@Component
public class ResendEmailSender implements MessageSender {

    private static final Logger log = LoggerFactory.getLogger(ResendEmailSender.class);
    private static final String RESEND_EMAILS_ENDPOINT = "https://api.resend.com/emails";

    private final RestClient restClient;
    private final String apiKey;
    private final String fromAddress;
    private final String subject;

    public ResendEmailSender(
            RestClient.Builder restClientBuilder,
            @Value("${app.resend.api-key:}") String apiKey,
            @Value("${app.resend.from:}") String fromAddress,
            @Value("${app.resend.subject:Message}") String subject) {
        this.restClient = restClientBuilder.baseUrl(RESEND_EMAILS_ENDPOINT).build();
        this.apiKey = apiKey;
        this.fromAddress = fromAddress;
        this.subject = subject;
    }

    @Override
    public void send(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message must not be null");
        }
        if (isBlank(apiKey)) {
            throw new IllegalStateException("Resend API key is missing; configure app.resend.api-key");
        }
        if (isBlank(fromAddress)) {
            throw new IllegalStateException("Resend sender address is missing; configure app.resend.from");
        }
        if (isBlank(message.getEmailAddress())) {
            throw new IllegalArgumentException("Message recipient email address must not be blank");
        }
        if (message.getText() == null) {
            throw new IllegalArgumentException("Message text must not be null");
        }

        log.info("Sending email via Resend: from={}, to={}, subject={}",
                fromAddress, message.getEmailAddress(), subject);

        restClient.post()
                .uri("")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "from", fromAddress,
                        "to", message.getEmailAddress(),
                        "subject", subject,
                        "text", message.getText()))
                .retrieve()
                .toBodilessEntity();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
