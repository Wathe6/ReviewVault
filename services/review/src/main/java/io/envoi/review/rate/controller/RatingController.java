package io.envoi.review.rate.controller;

import io.envoi.review.rate.dto.request.RatingRequest;
import io.envoi.review.rate.dto.response.RatingResponse;
import io.envoi.review.rate.mapper.RatingMapper;
import io.envoi.review.rate.service.RatingService;
import io.envoi.security.annotation.CurrentProfileId;
import io.envoi.security.annotation.CurrentSubject;
import jakarta.validation.Valid;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews/rating")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    private final RatingMapper ratingMapper;

    @GetMapping("/{id}")
    public ResponseEntity<RatingResponse> get(@PathVariable Long id) {

        return ResponseEntity.ok(ratingMapper.toResponse(ratingService.findById(id)));
    }

    @PostMapping("")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingResponse> create(
            @Valid @RequestBody RatingRequest request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ratingMapper.toResponse(
                                ratingService.create(
                                        profileId,
                                        request)
                        )
                );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingResponse> update(
            @PathVariable Long id,
            @RequestBody Double value,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity.ok(
                ratingMapper.toResponse(
                        ratingService.update(id, profileId, value)
                )
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @CurrentProfileId UUID profileId) {

        ratingService.deleteById(id, profileId);

        return ResponseEntity.noContent().build();
    }
}
