package com.itpu.student.andrey.digital_cinema.exception;

public class MovieAlreadyExistsException extends ResourceAlreadyExistsException {
    public MovieAlreadyExistsException(String message) {
        super(message);
    }
}
