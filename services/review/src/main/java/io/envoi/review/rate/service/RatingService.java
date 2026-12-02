package io.envoi.review.rate.service;

import io.envoi.replica.mediagroup.repository.MediaGroupReplicaRepository;
import io.envoi.replica.mediaitem.repository.MediaItemReplicaRepository;
import io.envoi.replica.profile.repository.UserProfileReplicaRepository;
import io.envoi.review.rate.dto.request.RatingRequest;
import io.envoi.review.rate.entity.RatingEntity;
import io.envoi.review.rate.entity.RatingScaleEntity;
import io.envoi.review.rate.entity.RatingPreferenceEntity;
import io.envoi.review.rate.mapper.RatingMapper;
import io.envoi.review.rate.repository.RatingRepository;
import io.envoi.review.rate.repository.RatingPreferenceRepository;
import io.envoi.review.rate.repository.RatingScaleRepository;
import io.envoi.webcommon.exception.ForbiddenOperationException;
import io.envoi.webcommon.exception.RatingValueException;
import io.envoi.webcommon.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RatingService {

    private final RatingRepository ratingRepository;

    private final RatingPreferenceRepository ratingPreferenceRepository;

    private final UserProfileReplicaRepository userProfileReplicaRepository;

    private final MediaGroupReplicaRepository mediaGroupReplicaRepository;

    private final MediaItemReplicaRepository mediaItemReplicaRepository;

    private final RatingMapper mapper;

    @Transactional(readOnly = true)
    public RatingEntity findById(Long id) {

        return ratingRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("RatingEntity", id));
    }

    public RatingEntity create(UUID profileId, RatingRequest request) {

        RatingEntity entity = mapper.toEntity(request);

        entity.setUserProfileReplica(userProfileReplicaRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfileReplica", profileId)));

        updateFk(entity, request);

        checkValue(entity.getValue(), entity);

        updateNormalizedValue(entity);

        entity = ratingRepository.save(entity);

        log.info("RatingEntity saved with id {}", entity.getId());

        return entity;
    }

    public RatingEntity update(Long id, UUID profileId, Double newValue) {

        RatingEntity entity = ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingEntity", id));

        checkUser(profileId, entity);

        BigDecimal newBdValue = BigDecimal.valueOf(newValue);

        checkValue(newBdValue, entity);

        entity.setValue(newBdValue);

        updateNormalizedValue(entity);

        entity = ratingRepository.save(entity);

        log.info("RatingEntity updated with id {}", entity.getId());

        return entity;
    }

    private void checkValue(BigDecimal value, RatingEntity entity) {

        RatingScaleEntity ratingScaleEntity = ratingPreferenceRepository
                .findByUserProfileReplica(entity.getUserProfileReplica())
                .orElseThrow(() -> new ResourceNotFoundException("RatingPreferenceEntity", entity.getUserProfileReplica().getId()))
                .getRatingScaleEntity();

        if(value.compareTo(ratingScaleEntity.getMin()) < 0
                || value.compareTo(ratingScaleEntity.getMax()) > 0
                || (value.subtract(ratingScaleEntity.getMin())).remainder(ratingScaleEntity.getStep()).compareTo(BigDecimal.ZERO) != 0
        ) {
            throw new RatingValueException("New rating value not in ratingScale thresholds");
        }
    }

    public void deleteById(Long id, UUID profileId) {

        RatingEntity entity = ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingEntity", id));

        checkUser(profileId, entity);

        ratingRepository.delete(entity);

        log.info("RatingEntity deleted with id {}", id);
    }

    private void updateNormalizedValue(RatingEntity entity) {

        RatingPreferenceEntity userRatingPreference =
                ratingPreferenceRepository.findByUserProfileReplica(entity.getUserProfileReplica())
                        .orElseThrow(() -> new ResourceNotFoundException("RatingPreference", entity.getUserProfileReplica().getId()));

        RatingScaleEntity ratingScale = userRatingPreference.getRatingScaleEntity();

        entity.setNormalizedValue(ratingScale.normalize(entity.getValue()));
    }

    private void updateFk(RatingEntity entity, RatingRequest request) {

        if(request.mediaGroupId() != null) {
            entity.setMediaGroupReplica(mediaGroupReplicaRepository.findById(request.mediaGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("MediaGroupReplica", request.mediaGroupId())));
        }

        if(request.mediaItemId() != null) {
            entity.setMediaItemReplica(mediaItemReplicaRepository.findById(request.mediaItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("MediaItemReplica", request.mediaItemId())));
        }
    }

    private static void checkUser(UUID profileId, RatingEntity entity) {
        if(!entity.getUserProfileReplica().getId().equals(profileId)) {
            throw new ForbiddenOperationException(profileId, entity.getUserProfileReplica().getId());
        }
    }
}
