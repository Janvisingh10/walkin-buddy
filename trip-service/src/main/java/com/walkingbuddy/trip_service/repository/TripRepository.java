package com.walkingbuddy.trip_service.repository;


import com.walkingbuddy.trip_service.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByUserIdOrderByStartTimeDesc(Long userId);

    List<Trip> findByStatus(Trip.TripStatus status);

    @Query("SELECT t FROM Trip t WHERE t.userId = :userId " +
            "AND t.status NOT IN :excludedStatuses " +
            "ORDER BY t.startTime ASC")
    List<Trip> findActiveTripsForUser(
            @Param("userId") Long userId,
            @Param("excludedStatuses") List<Trip.TripStatus> excludedStatuses
    );

    @Query("SELECT t FROM Trip t WHERE " +
            "t.status = 'PENDING' AND " +
            "t.userId != :requestingUserId AND " +
            "t.destinationLatitude BETWEEN :minLat AND :maxLat AND " +
            "t.destinationLongitude BETWEEN :minLng AND :maxLng AND " +
            "t.startTime BETWEEN :startWindow AND :endWindow")
    List<Trip> findPotentialMatches(
            @Param("requestingUserId") Long requestingUserId,
            @Param("minLat")         Double minLat,
            @Param("maxLat")         Double maxLat,
            @Param("minLng")         Double minLng,
            @Param("maxLng")         Double maxLng,
            @Param("startWindow")    LocalDateTime startWindow,
            @Param("endWindow")      LocalDateTime endWindow
    );

    List<Trip> findByUserIdAndStatus(Long userId, Trip.TripStatus status);
}
