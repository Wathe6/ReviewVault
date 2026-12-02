package io.envoi.review.rate.mapper;

import io.envoi.review.rate.dto.request.RatingDescriptionRequest;
import io.envoi.review.rate.dto.response.RatingDescriptionResponse;
import io.envoi.review.rate.entity.RatingDescriptionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RatingDescriptionMapper {

    RatingDescriptionResponse toResponse(RatingDescriptionEntity entity);

    RatingDescriptionEntity toEntity(RatingDescriptionRequest request);

    void update(
            RatingDescriptionRequest request,
            @MappingTarget RatingDescriptionEntity entity
    );
}
