// exception/ResourceNotFoundException.java
package com.poly.notesservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}