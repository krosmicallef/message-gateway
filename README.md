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

## Run with Docker

Build the image from the project directory:

```bash
docker build -t message-gateway .
```

Start the container and set the Kafka broker address and topic. The following
example assumes Kafka is running on the Docker host at port `9092` (for example,
the local Kafka container from the setup instructions):

```bash
docker run --rm --name message-gateway
  --network kafka-net
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092
  -e APP_KAFKA_TOPIC=joke-sender-topic
  message-gateway
```

`host.docker.internal` resolves to the host from Docker Desktop on macOS and
Windows. On Linux, add `--add-host=host.docker.internal:host-gateway` to
`docker run`, or connect the application container to the same Docker network
as Kafka and use the Kafka container or service name instead (for example,
`kafka:9092`). If Kafka advertises a different address to clients, configure
its advertised listener so the address supplied above is reachable from the
application container.

To view the consumer logs while running in the background, add `-d` to
`docker run` and use:

```bash
docker logs -f message-gateway
```

Stop the background container with `docker stop message-gateway`.

## Send a test message

With the Kafka container named `kafka` and the topic `test-topic` already created,
run this in another terminal:

```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic joke-sender-topic
```

Type the following JSON and press Enter:

```json
{"emailAddress" : "joe@mail.com", "text":"Hello from Kafka!"}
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
