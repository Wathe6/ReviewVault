package io.envoi.webcommon.exception;

import java.util.UUID;

public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }

    public ForbiddenOperationException(UUID id1, UUID id2) {
        super(String.format("User %s trying to access %s profile data", id1, id2));
    }
}