package com.farmMart.SecXT_v20.Exceptions;

public class UserRegistrationException extends RuntimeException {
    public UserRegistrationException(String s) {
        super(s);
    }

    public UserRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
