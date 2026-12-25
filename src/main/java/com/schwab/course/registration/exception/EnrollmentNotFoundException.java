package com.schwab.course.registration.exception;

public class EnrollmentNotFoundException extends RuntimeException{

    public EnrollmentNotFoundException(String message) {
        super(message);
    }
}
