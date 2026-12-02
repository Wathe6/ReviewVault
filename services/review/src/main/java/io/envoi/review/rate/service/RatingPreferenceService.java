package io.envoi.review.rate.service;

import io.envoi.replica.profile.repository.UserProfileReplicaRepository;
import io.envoi.review.rate.dto.request.RatingPreferenceRequest;
import io.envoi.review.rate.entity.RatingPreferenceEntity;
import io.envoi.review.rate.repository.RatingRepository;
import io.envoi.review.rate.repository.RatingScaleRepository;
import io.envoi.review.rate.repository.RatingDescriptionRepository;
import io.envoi.review.rate.repository.RatingPreferenceRepository;
import io.envoi.webcommon.exception.ForbiddenOperationException;
import io.envoi.webcommon.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RatingPreferenceService {

    private final RatingPreferenceRepository ratingPreferenceRepository;

    private final RatingScaleRepository ratingScaleRepository;

    private final RatingRepository ratingRepository;

    private final RatingDescriptionRepository ratingDescriptionRepository;

    private final UserProfileReplicaRepository userProfileReplicaRepository;

    @Transactional(readOnly = true)
    public RatingPreferenceEntity findById(Long id) {

        return ratingPreferenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingPreferenceEntity", id));
    }

    @Transactional(readOnly = true)
    public RatingPreferenceEntity findByProfileId(UUID profileId) {

        return ratingPreferenceRepository.findByUserProfileReplicaId(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("RatingPreferenceEntity", profileId));
    }

    public RatingPreferenceEntity create(UUID profileId, RatingPreferenceRequest request) {

        RatingPreferenceEntity entity = new RatingPreferenceEntity();

        entity.setRatingScaleEntity(ratingScaleRepository.findById(request.ratingScaleId())
                .orElseThrow(() -> new ResourceNotFoundException("RatingScaleEntity", request.ratingScaleId())));

        entity.setUserProfileReplica(userProfileReplicaRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfileReplicaEntity", profileId)));

        entity = ratingPreferenceRepository.save(entity);

        log.info("RatingPreferenceEntity saved with id {}", entity.getId());

        return entity;
    }

    public RatingPreferenceEntity update(UUID profileId, RatingPreferenceRequest request) {

        Optional<RatingPreferenceEntity> opEntity = ratingPreferenceRepository.findByUserProfileReplicaId(profileId);
        RatingPreferenceEntity entity;

        if(opEntity.isEmpty()) {
            return create(profileId, request);
        } else {
            entity = opEntity.get();
        }

        entity.setRatingScaleEntity(ratingScaleRepository.findById(request.ratingScaleId())
                .orElseThrow(() -> new ResourceNotFoundException("RatingScaleEntity", request.ratingScaleId())));

        entity = ratingPreferenceRepository.save(entity);

        ratingRepository.updateValueAfterPreferenceChange(
                entity.getUserProfileReplica().getId(),
                entity.getRatingScaleEntity().getId()
                );

        ratingDescriptionRepository.updateLeftAndRightAfterPreferenceChange(
                entity.getUserProfileReplica().getId(),
                entity.getRatingScaleEntity().getId()
        );

        log.info("RatingPreferenceEntity updated with id {}", entity.getId());

        return entity;
    }
}
