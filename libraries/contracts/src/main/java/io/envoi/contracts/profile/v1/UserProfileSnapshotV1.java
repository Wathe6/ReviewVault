package io.envoi.contracts.profile.v1;

import java.util.UUID;

public record UserProfileSnapshotV1(
        UUID id,
        UUID keycloakId
) {
}
