package com.example.library_system.exception;

public class BookAlreadyBorrowedException extends RuntimeException {
    
    public BookAlreadyBorrowedException(String message) {
        super(message);
    }
}
