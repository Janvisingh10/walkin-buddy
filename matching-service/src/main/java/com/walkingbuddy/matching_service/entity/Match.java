package com.walkingbuddy.matching_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "matches",
        indexes = {
                @Index(name = "idx_match_user_id",       columnList = "userId"),
                @Index(name = "idx_match_matched_user",  columnList = "matchedUserId"),
                @Index(name = "idx_match_trip_id",       columnList = "tripId"),
                @Index(name = "idx_match_status",        columnList = "status")
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private Long matchedUserId;

    @Column(nullable = false)
    private Long tripId;

    @Column(nullable = false)
    private Long matchedTripId;

    @Column(nullable = false)
    private Double compatibilityScore;

    @Column(nullable = false)
    private Double distanceInKm;

    @Column(nullable = false)
    private Long timeDifferenceMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MatchStatus status = MatchStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum MatchStatus {
        PENDING,
        ACCEPTED,
        REJECTED,
        EXPIRED
    }
}
