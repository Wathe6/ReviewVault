package io.envoi.review.rate.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RatingDescriptionRequest(
        @Digits(integer = 3, fraction = 2)
        @NotNull
        BigDecimal left,

        @Digits(integer = 3, fraction = 2)
        @NotNull
        BigDecimal right,

        @Size(max = 100)
        @NotNull
        String description
) {

        @AssertTrue(message = "Left must be less than right")
        public boolean isValid() {
                return left == null || right == null || left.compareTo(right) <= 0;
        }
}
