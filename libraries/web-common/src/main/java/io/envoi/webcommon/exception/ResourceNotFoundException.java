package io.envoi.webcommon.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Number id) {
      super(String.format("%s not found with id %s", message, id));
    }

    public ResourceNotFoundException(String message, UUID id) {
      super(String.format("%s not found with id %s", message, id));
    }

    public ResourceNotFoundException(String message, String id) {
        super(String.format("%s not found with id %s", message, id));
    }
}