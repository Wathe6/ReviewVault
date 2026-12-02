package io.envoi.review.rate.dto.response;

import java.math.BigDecimal;

public record RatingDescriptionResponse(
        Long id,
        BigDecimal left,
        BigDecimal right,
        String description) {
}
