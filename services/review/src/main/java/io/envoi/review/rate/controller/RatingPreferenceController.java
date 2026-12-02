package io.envoi.review.rate.controller;

import io.envoi.review.rate.dto.request.RatingPreferenceRequest;
import io.envoi.review.rate.dto.response.RatingPreferenceResponse;
import io.envoi.review.rate.mapper.RatingPreferenceMapper;
import io.envoi.review.rate.service.RatingPreferenceService;
import io.envoi.security.annotation.CurrentProfileId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews/rating/preferences")
@RequiredArgsConstructor
public class RatingPreferenceController {

    private final RatingPreferenceService ratingPreferenceService;

    private final RatingPreferenceMapper ratingPreferenceMapper;

    @GetMapping("/{id}")
    public ResponseEntity<RatingPreferenceResponse> get(@PathVariable Long id) {

        return ResponseEntity.ok(ratingPreferenceMapper.toResponse(ratingPreferenceService.findById(id)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingPreferenceResponse> get(@CurrentProfileId UUID profileId) {

        return ResponseEntity.ok(
                ratingPreferenceMapper.toResponse(
                ratingPreferenceService.findByProfileId(
                        profileId)));
    }

    @PostMapping("/me")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingPreferenceResponse> create(
            @Valid @RequestBody RatingPreferenceRequest request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ratingPreferenceMapper.toResponse(
                                ratingPreferenceService.create(
                                        profileId,
                                        request
                                )));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<RatingPreferenceResponse> update(
            @Valid @RequestBody RatingPreferenceRequest request,
            @CurrentProfileId UUID profileId) {

        return ResponseEntity.ok(
                ratingPreferenceMapper.toResponse(
                        ratingPreferenceService.update(
                                profileId,
                                request))
        );
    }
}
