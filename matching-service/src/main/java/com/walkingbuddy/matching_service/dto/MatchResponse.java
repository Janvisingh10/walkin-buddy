package com.walkingbuddy.matching_service.dto;


import com.walkingbuddy.matching_service.entity.Match;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MatchResponse {

    private Long id;
    private Long userId;
    private Long matchedUserId;
    private Long tripId;
    private Long matchedTripId;

    private Double compatibilityScore;
    private Double distanceInKm;
    private Long timeDifferenceMinutes;

    private Match.MatchStatus status;
    private LocalDateTime createdAt;

    private String summary;

    public static MatchResponse from(Match match) {
        return MatchResponse.builder()
                .id(match.getId())
                .userId(match.getUserId())
                .matchedUserId(match.getMatchedUserId())
                .tripId(match.getTripId())
                .matchedTripId(match.getMatchedTripId())
                .compatibilityScore(match.getCompatibilityScore())
                .distanceInKm(match.getDistanceInKm())
                .timeDifferenceMinutes(match.getTimeDifferenceMinutes())
                .status(match.getStatus())
                .createdAt(match.getCreatedAt())
                .build();
    }
}
