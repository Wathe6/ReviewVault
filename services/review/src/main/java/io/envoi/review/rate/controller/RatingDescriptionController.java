package io.envoi.review.rate.controller;

import io.envoi.review.rate.dto.request.RatingDescriptionRequest;
import io.envoi.review.rate.dto.response.RatingDescriptionResponse;
import io.envoi.review.rate.mapper.RatingDescriptionMapper;
import io.envoi.review.rate.service.RatingDescriptionService;
import io.envoi.security.annotation.CurrentProfileId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews/rating/descriptions")
@RequiredArgsConstructor
public class RatingDescriptionController {

    private final RatingDescriptionService ratingDescriptionService;

    private final RatingDescriptionMapper ratingDescriptionMapper;

    @GetMapping("/{id}")
    public ResponseEntity<RatingDescriptionResponse> get(@PathVariable Long id) {

        return ResponseEntity.ok(ratingDescriptionMapper.toResponse(ratingDescriptionService.findById(id)));
    }

    @PostMapping("")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingDescriptionResponse> create(
            @Valid @RequestBody RatingDescriptionRequest request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ratingDescriptionMapper.toResponse(
                        ratingDescriptionService.create(
                                profileId,
                                request)
                ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingDescriptionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody RatingDescriptionRequest request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity.ok(
                ratingDescriptionMapper.toResponse(
                        ratingDescriptionService.update(
                                id,
                                profileId,
                                request
                        )
                )
        );
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<List<RatingDescriptionResponse>> updateBatch(
            @NotEmpty @RequestBody List<@NotNull @Valid RatingDescriptionRequest> request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity.ok(
                ratingDescriptionService.updateBatch(
                        request,
                                profileId
                )
                        .stream()
                        .map(ratingDescriptionMapper::toResponse)
                        .toList()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingDescriptionResponse> delete(
            @PathVariable Long id,
            @CurrentProfileId UUID profileId
            ) {

        ratingDescriptionService.deleteById(id, profileId);

        return ResponseEntity.noContent().build();
    }
}
