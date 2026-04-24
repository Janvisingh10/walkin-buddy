package com.walkingbuddy.trip_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "trips",
        indexes = {
                @Index(name = "idx_trip_user_id", columnList = "userId"),
                @Index(name = "idx_trip_status",  columnList = "status"),
                @Index(name = "idx_trip_start_time", columnList = "startTime")
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String sourceName;

    @Column(nullable = false)
    private Double sourceLatitude;

    @Column(nullable = false)
    private Double sourceLongitude;

    @Column(nullable = false)
    private String destinationName;

    @Column(nullable = false)
    private Double destinationLatitude;

    @Column(nullable = false)
    private Double destinationLongitude;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TripStatus status = TripStatus.PENDING;

    @Column
    private Long matchedUserId;

    @Column
    private Long matchId;

    @Column(length = 500)
    private String notes;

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

    public enum TripStatus {
        PENDING,
        MATCHED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }
}