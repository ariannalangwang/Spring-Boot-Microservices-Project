package com.microservices.account.exception;

public class UserAlreadyExistsException extends RuntimeException {
    
    public UserAlreadyExistsException(String message) {
        super(message);
    }
    
    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static UserAlreadyExistsException forEmail(String email) {
        return new UserAlreadyExistsException("User with email " + email + " already exists");
    }
}
