package io.envoi.review.rate.repository;

import io.envoi.replica.profile.entity.UserProfileReplicaEntity;
import io.envoi.review.rate.entity.RatingPreferenceEntity;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RatingPreferenceRepository extends JpaRepository<RatingPreferenceEntity, Long> {

    Optional<RatingPreferenceEntity> findByUserProfileReplicaId(@NotNull UUID userProfileReplicaId);

    Optional<RatingPreferenceEntity> findByUserProfileReplica(@NotNull UserProfileReplicaEntity userProfileReplica);
}
