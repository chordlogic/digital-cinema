package com.itpu.student.andrey.digital_cinema.exception;

public class SessionSeatNotFoundException extends ResourceNotFoundException {
    public SessionSeatNotFoundException(String message) {
        super(message);
    }
}
