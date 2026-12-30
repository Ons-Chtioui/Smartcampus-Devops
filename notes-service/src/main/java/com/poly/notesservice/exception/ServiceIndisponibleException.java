// exception/ServiceIndisponibleException.java
package com.poly.notesservice.exception;

public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}