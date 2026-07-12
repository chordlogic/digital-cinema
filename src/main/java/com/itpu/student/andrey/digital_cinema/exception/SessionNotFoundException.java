package com.itpu.student.andrey.digital_cinema.exception;

public class SessionNotFoundException extends ResourceNotFoundException {
    public SessionNotFoundException(String message) {
        super(message);
    }
}
