package io.envoi.webcommon.dto.response;

public record ApiErrorResponse(
        int status,
        String code,
        String message
) {
}
