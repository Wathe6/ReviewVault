package io.envoi.replica.profile.service;

import io.envoi.replica.profile.entity.UserProfileReplicaEntity;
import io.envoi.replica.profile.repository.UserProfileReplicaRepository;
import io.envoi.webcommon.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CurrentProfileResolver {

    private final UserProfileReplicaRepository userProfileReplicaRepository;

    public UUID resolveId(String subject) {
        UUID keycloakUserId = UUID.fromString(subject);

        return userProfileReplicaRepository.findByKeycloakIdAndDeletedIsFalse(keycloakUserId)
                .map(UserProfileReplicaEntity::getId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfileReplicaEntity", subject));
    }
}
