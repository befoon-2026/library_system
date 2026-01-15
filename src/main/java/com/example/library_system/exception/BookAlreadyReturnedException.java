package com.example.library_system.exception;

public class BookAlreadyReturnedException extends RuntimeException {
    
    public BookAlreadyReturnedException(String message) {
        super(message);
    }
}
