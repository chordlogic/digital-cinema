package com.itpu.student.andrey.digital_cinema.exception;

public class SeatNotFoundException extends ResourceNotFoundException {
    public SeatNotFoundException(String message) {
        super(message);
    }
}
