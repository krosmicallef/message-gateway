# Message Gateway

A Java 21 / Spring Boot application that consumes email requests from Kafka and
sends them through the Resend API. It listens to two topics, each with its own
payload format so the message types can evolve independently.

## Requirements

- Java 21+
- Maven 3.6+ (or use your IDE's Maven integration)
- A Kafka broker reachable at `localhost:9092`
- A Resend API key and a verified sender address

The project is configured for a local Docker Kafka broker running in KRaft mode.

## Configuration

Edit `src/main/resources/application.yml` or override the values with environment
variables or command-line arguments:

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: message-consumer-group
      auto-offset-reset: earliest
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer

app:
  kafka:
    jokes-sender-topic: joke-sender-topic
    subscriber-codes-jokes-sender-topic: joke-subscriber-codes
  resend:
    api-key: ${RESEND_API_KEY:}
    from: ${RESEND_FROM:onboarding@resend.dev}
    subject: ${RESEND_SUBJECT:Message}
```

`RESEND_API_KEY`, `RESEND_FROM`, and `RESEND_SUBJECT` configure email delivery.
The sender address must be valid for your Resend account.

## Run

From the project directory:

```bash
mvn spring-boot:run
```

Or build and run the executable JAR:

```bash
mvn clean package
java -jar target/message-gateway-0.0.1-SNAPSHOT.jar
```

## Kafka payloads

### Joke sender topic

The topic configured by `app.kafka.jokes-sender-topic` expects a JSON object with
`emailAddress` and `text` fields. The text is sent as the email body.

```json
{"emailAddress":"joe@mail.com","text":"Hello from Kafka!"}
```

### Subscriber codes topic

The topic configured by `app.kafka.subscriber-codes-jokes-sender-topic` expects
`email` and `code` fields. The code is sent as the email body.

```json
{"email":"joe@mail.com","code":"123456"}
```

Each topic is deserialized into its own type (`JokeMessage` or
`VerificationCodeMessage`) in `com.christophermicallef.messagegateway.to`, then
adapted to the common `Message` type used by the email sender. Invalid JSON and
JSON `null` payloads are logged and skipped.

## Send a test message

With the Kafka container named `kafka` and both topics created, send a joke
message with:

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic joke-sender-topic
```

Paste the joke JSON from above and press Enter. To test the subscriber-code
topic, use `--topic joke-subscriber-codes` and paste the subscriber-code JSON.
Exit the producer with `Ctrl+C`.

## Project structure

```text
src/main/java/com/christophermicallef/messagegateway/
  KafkaConsumerApplication.java
  MessageListener.java
  senders/
    MessageSender.java
    ResendEmailSender.java
  to/
    JokeMessage.java
    Message.java
    MessageType.java
    VerificationCodeMessage.java
src/main/resources/application.yml
pom.xml
```
