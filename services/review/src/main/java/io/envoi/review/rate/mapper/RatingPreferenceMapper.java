package io.envoi.review.rate.mapper;

import io.envoi.review.rate.dto.request.RatingPreferenceRequest;
import io.envoi.review.rate.dto.response.RatingPreferenceResponse;
import io.envoi.review.rate.entity.RatingPreferenceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingPreferenceMapper {

    @Mapping(target = "ratingScaleId", source = "ratingScaleEntity.id")
    RatingPreferenceResponse toResponse(RatingPreferenceEntity entity);

    @Mapping(target = "ratingScaleEntity.id", source = "ratingScaleId")
    RatingPreferenceEntity toEntity(RatingPreferenceRequest request);
}
