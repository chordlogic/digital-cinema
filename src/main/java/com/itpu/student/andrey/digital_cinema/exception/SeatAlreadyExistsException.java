package com.itpu.student.andrey.digital_cinema.exception;

public class SeatAlreadyExistsException extends ResourceAlreadyExistsException {
    public SeatAlreadyExistsException(String message) {
        super(message);
    }
}
