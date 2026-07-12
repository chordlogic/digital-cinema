package com.itpu.student.andrey.digital_cinema.exception;

public class HallNotFoundException extends ResourceNotFoundException {
    public HallNotFoundException(String message) {
        super(message);
    }
}
