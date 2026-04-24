package com.walkingbuddy.matching_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchRequest {

    @NotNull(message = "Trip ID is required")
    private Long tripId;

    private Double maxDistanceKm = 2.0;

    private Integer maxTimeDifferenceMinutes = 60;
}
