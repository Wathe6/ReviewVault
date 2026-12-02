package io.envoi.review.rate.dto.request;

import jakarta.validation.constraints.NotNull;

public record RatingPreferenceRequest(
        @NotNull
        Short ratingScaleId
) {
}
