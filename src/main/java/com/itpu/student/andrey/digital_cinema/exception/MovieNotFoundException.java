package com.itpu.student.andrey.digital_cinema.exception;

public class MovieNotFoundException extends ResourceNotFoundException {
    public MovieNotFoundException(String message) {
        super(message);
    }
}
