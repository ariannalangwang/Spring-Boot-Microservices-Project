package com.microservices.payment.exception;

public class KafkaProcessingException extends RuntimeException {

    private final String topic;
    private final String eventType;
    private final String eventData;

    public KafkaProcessingException(String message) {
        super(message);
        this.topic = null;
        this.eventType = null;
        this.eventData = null;
    }

    public KafkaProcessingException(String topic, String eventType, String message) {
        super(String.format("Kafka event processing failed for topic '%s', eventType '%s': %s", topic, eventType, message));
        this.topic = topic;
        this.eventType = eventType;
        this.eventData = null;
    }

    public KafkaProcessingException(String topic, String eventType, String eventData, String message) {
        super(String.format("Kafka event processing failed for topic '%s', eventType '%s': %s", topic, eventType, message));
        this.topic = topic;
        this.eventType = eventType;
        this.eventData = eventData;
    }

    public KafkaProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.topic = null;
        this.eventType = null;
        this.eventData = null;
    }

    public KafkaProcessingException(String topic, String eventType, String message, Throwable cause) {
        super(String.format("Kafka event processing failed for topic '%s', eventType '%s': %s", topic, eventType, message), cause);
        this.topic = topic;
        this.eventType = eventType;
        this.eventData = null;
    }

    public String getTopic() {
        return topic;
    }

    public String getEventType() {
        return eventType;
    }

    public String getEventData() {
        return eventData;
    }
}
