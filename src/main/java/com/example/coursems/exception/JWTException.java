package com.example.coursems.exception;



public class JWTException extends RuntimeException{
    public JWTException(String message){
        super(message);
    }
}
