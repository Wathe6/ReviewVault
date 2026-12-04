package io.envoi.review.rate.service;

import io.envoi.replica.profile.entity.UserProfileReplicaEntity;
import io.envoi.replica.profile.repository.UserProfileReplicaRepository;
import io.envoi.review.rate.dto.request.RatingDescriptionRequest;
import io.envoi.review.rate.entity.RatingScaleEntity;
import io.envoi.review.rate.entity.RatingDescriptionEntity;
import io.envoi.review.rate.entity.RatingPreferenceEntity;
import io.envoi.review.rate.mapper.RatingDescriptionMapper;
import io.envoi.review.rate.repository.RatingDescriptionRepository;
import io.envoi.review.rate.repository.RatingPreferenceRepository;
import io.envoi.webcommon.exception.ForbiddenOperationException;
import io.envoi.webcommon.exception.RatingDescriptionValidationException;
import io.envoi.webcommon.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RatingDescriptionService {

    private final RatingDescriptionRepository ratingDescriptionRepository;

    private final UserProfileReplicaRepository userProfileReplicaRepository;

    private final RatingPreferenceRepository ratingPreferenceRepository;

    private final RatingDescriptionMapper ratingDescriptionMapper;

    @Transactional(readOnly = true)
    public RatingDescriptionEntity findById(Long id) {

        return ratingDescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingDescriptionEntity", id));
    }

    public RatingDescriptionEntity create(UUID profileId, RatingDescriptionRequest request) {

        RatingDescriptionEntity entity = ratingDescriptionMapper.toEntity(request);

        entity.setUserProfileReplica(userProfileReplicaRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfileReplicaEntity", profileId)));

        updateNormalizedValues(entity, getRatingScaleEntity(entity.getUserProfileReplica()));

        entity = ratingDescriptionRepository.save(entity);

        log.info("RatingDescriptionEntity saved with id {}", entity.getId());

        return entity;
    }

    public RatingDescriptionEntity update(Long id, UUID profileId, RatingDescriptionRequest request) {

        RatingDescriptionEntity entity = ratingDescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingDescriptionEntity", id));

        if(!entity.getUserProfileReplica().getId().equals(profileId)) {
            throw new ForbiddenOperationException(profileId, entity.getUserProfileReplica().getId());
        }

        ratingDescriptionMapper.update(request, entity);

        updateNormalizedValues(entity, getRatingScaleEntity(entity.getUserProfileReplica()));

        log.info("UserRatingDescriptionEntity updated with id {}", entity.getId());

        return ratingDescriptionRepository.save(entity);
    }

    public List<RatingDescriptionEntity> updateBatch(List<RatingDescriptionRequest> requests, UUID profileId) {

        if(requests.isEmpty()) {
            throw new RatingDescriptionValidationException("Request cannot be empty");
        }

        UserProfileReplicaEntity userProfileReplica = userProfileReplicaRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfileReplicaEntity", profileId));

        RatingScaleEntity ratingScale = getRatingScaleEntity(userProfileReplica);

        List<RatingDescriptionEntity> entities = requests
                .stream()
                .sorted(Comparator.comparing(RatingDescriptionRequest::left))
                .map((ratingDescriptionMapper::toEntity))
                .peek(e -> e.setUserProfileReplica(userProfileReplica))
                .peek(e -> updateNormalizedValues(e, ratingScale))
                .toList();

        for(int i = 1; i < entities.size(); i++) {
            if(entities.get(i).getLeft().compareTo(entities.get(i - 1).getRight()) <= 0
                && entities.get(i).getRight().compareTo(entities.get(i - 1).getLeft()) >= 0) {
                throw new RatingDescriptionValidationException(
                        String.format("Borders of ratings overlap at %s, %s",
                                entities.get(i).getLeft(),
                                entities.get(i - 1).getRight()
                        )
                );
            }
        }

        ratingDescriptionRepository.deleteAllByUserProfileReplicaId(profileId);

        return ratingDescriptionRepository.saveAll(entities);
    }

    private void updateNormalizedValues(RatingDescriptionEntity entity, RatingScaleEntity ratingScale) {

        if((entity.getLeft().subtract(ratingScale.getMin())).remainder(ratingScale.getStep()).compareTo(BigDecimal.ZERO) != 0
                || (entity.getRight().subtract(ratingScale.getMin())).remainder(ratingScale.getStep()).compareTo(BigDecimal.ZERO) != 0) {
            throw new RatingDescriptionValidationException(String.format("Borders of rating [%s, %s] does not fit in rating scale steps, must be divided by %s without remainder",
                    entity.getLeft(),
                    entity.getRight(),
                    ratingScale.getStep()));
        }

        if(entity.getLeft().compareTo(ratingScale.getMin()) < 0
                || entity.getRight().compareTo(ratingScale.getMax()) > 0
        ) {
            throw new RatingDescriptionValidationException(String.format(
                    "Borders of rating outside of ratingScale at %s, %s when must be [%s, %s]",
                    entity.getLeft(),
                    entity.getRight(),
                    ratingScale.getMin(),
                    ratingScale.getMax()));
        }

        entity.setNormalizedLeft(ratingScale.normalize(entity.getLeft()));
        entity.setNormalizedRight(ratingScale.normalize(entity.getRight()));
    }

    private RatingScaleEntity getRatingScaleEntity(UserProfileReplicaEntity entity) {

        RatingPreferenceEntity userRatingPreference = ratingPreferenceRepository
                .findByUserProfileReplica(entity)
                .orElseThrow(() -> new ResourceNotFoundException("RatingPreferenceEntity", entity.getId()));

        return userRatingPreference.getRatingScaleEntity();
    }

    public void deleteById(Long id, UUID profileId) {

        RatingDescriptionEntity entity = ratingDescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RatingDescriptionEntity", id));

        if(!entity.getUserProfileReplica().getId().equals(profileId)) {
            throw new ForbiddenOperationException(profileId, entity.getUserProfileReplica().getId());
        }

        ratingDescriptionRepository.delete(entity);

        log.info("RatingDescriptionEntity deleted with id {}", entity.getId());
    }
}
