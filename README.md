# Message Gateway

A minimal Java 21 / Spring Boot application that listens to a configurable Kafka topic,
deserializes each JSON payload into a `Message` class, and prints the `text` property
to the application log.

## Requirements

- Java 21+
- Maven 3.6+ (or use your IDE's Maven integration)
- A Kafka broker reachable at `localhost:9092`

The project is configured for the local Docker Kafka broker from the setup instructions.
It does not require ZooKeeper (Kafka runs in KRaft mode).

## Configuration

Edit `src/main/resources/application.yml`:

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
    topic: test-topic
```

Change `app.kafka.topic` to the topic you want to consume. You can also override
properties with environment variables or command-line arguments.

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

## Send a test message

With the Kafka container named `kafka` and the topic `test-topic` already created,
run this in another terminal:

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic test-topic
```

Type the following JSON and press Enter:

```json
{"text":"Hello from Kafka!"}
```

The Spring Boot application should print a log line similar to:

```text
Received message: Hello from Kafka!
```

To exit the producer, press `Ctrl+C`.

## Payload format

The consumer expects each Kafka record value to be a JSON object with a `text` field:

```json
{"text":"Your message text"}
```

The listener receives the record value as a string, converts it to `Message` using
Jackson, and logs `message.getText()`. Invalid JSON is logged as an error and does
not crash the listener.

## Project structure

```text
src/
  main/
    java/com/christophermicallef/messagegateway/
      KafkaConsumerApplication.java
      Message.java
      MessageListener.java
    resources/
      application.yml
pom.xml
```
