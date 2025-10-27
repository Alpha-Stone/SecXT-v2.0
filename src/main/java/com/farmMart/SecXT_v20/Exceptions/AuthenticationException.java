package com.farmMart.SecXT_v20.Exceptions;

public class AuthenticationException extends RuntimeException{
    public AuthenticationException(String s){
        super(s);
    }
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }

}
