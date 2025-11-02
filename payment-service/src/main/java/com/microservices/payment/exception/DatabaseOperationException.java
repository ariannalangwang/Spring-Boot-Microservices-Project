package com.microservices.payment.exception;

public class DatabaseOperationException extends RuntimeException {

    private final String operation;
    private final String entity;

    public DatabaseOperationException(String message) {
        super(message);
        this.operation = null;
        this.entity = null;
    }

    public DatabaseOperationException(String operation, String entity, String message) {
        super(String.format("Database operation '%s' failed for entity '%s': %s", operation, entity, message));
        this.operation = operation;
        this.entity = entity;
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
        this.operation = null;
        this.entity = null;
    }

    public DatabaseOperationException(String operation, String entity, String message, Throwable cause) {
        super(String.format("Database operation '%s' failed for entity '%s': %s", operation, entity, message), cause);
        this.operation = operation;
        this.entity = entity;
    }

    public String getOperation() {
        return operation;
    }

    public String getEntity() {
        return entity;
    }
}
