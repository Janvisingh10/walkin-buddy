package com.walkingbuddy.trip_service.service;

import com.walkingbuddy.trip_service.client.UserServiceClient;
import com.walkingbuddy.trip_service.dto.TripRequest;
import com.walkingbuddy.trip_service.dto.TripResponse;
import com.walkingbuddy.trip_service.entity.Trip;
import com.walkingbuddy.trip_service.exception.TripNotFoundException;
import com.walkingbuddy.trip_service.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final UserServiceClient userServiceClient;

    @Transactional
    public TripResponse createTrip(Long userId, TripRequest request) {

        log.info("Creating trip for userId: {} to destination: {}",
                userId, request.getDestinationName());

        Object user = userServiceClient.getUserById(userId);
        if (user == null) {
            log.warn("Could not verify user {} — user-service may be unavailable. " +
                    "Proceeding with trip creation.", userId);
        }

        Trip trip = Trip.builder()
                .userId(userId)
                .sourceName(request.getSourceName())
                .sourceLatitude(request.getSourceLatitude())
                .sourceLongitude(request.getSourceLongitude())
                .destinationName(request.getDestinationName())
                .destinationLatitude(request.getDestinationLatitude())
                .destinationLongitude(request.getDestinationLongitude())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .notes(request.getNotes())
                .status(Trip.TripStatus.PENDING)
                .build();

        Trip savedTrip = tripRepository.save(trip);
        log.info("Trip created successfully with id: {}", savedTrip.getId());

        return TripResponse.from(savedTrip);
    }

    public TripResponse getTripById(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException(tripId));
        return TripResponse.from(trip);
    }

    public List<TripResponse> getMyTrips(Long userId) {
        return tripRepository.findByUserIdOrderByStartTimeDesc(userId)
                .stream()
                .map(TripResponse::from)
                // Method reference: equivalent to trip -> TripResponse.from(trip)
                .collect(Collectors.toList());
    }

    public List<TripResponse> getActiveTrips(Long userId) {
        List<Trip.TripStatus> excludedStatuses = List.of(
                Trip.TripStatus.COMPLETED,
                Trip.TripStatus.CANCELLED
        );
        return tripRepository.findActiveTripsForUser(userId, excludedStatuses)
                .stream()
                .map(TripResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public TripResponse cancelTrip(Long tripId, Long userId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException(tripId));

        if (!trip.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only cancel your own trips");
        }

        if (trip.getStatus() == Trip.TripStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed trip");
        }
        if (trip.getStatus() == Trip.TripStatus.CANCELLED) {
            throw new IllegalStateException("Trip is already cancelled");
        }

        trip.setStatus(Trip.TripStatus.CANCELLED);
        Trip cancelled = tripRepository.save(trip);

        log.info("Trip {} cancelled by userId: {}", tripId, userId);
        return TripResponse.from(cancelled);
    }

    @Transactional
    public TripResponse updateTripStatus(Long tripId,
                                         Trip.TripStatus newStatus,
                                         Long matchedUserId,
                                         Long matchId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException(tripId));

        trip.setStatus(newStatus);
        if (matchedUserId != null) trip.setMatchedUserId(matchedUserId);
        if (matchId != null)       trip.setMatchId(matchId);

        Trip updated = tripRepository.save(trip);
        log.info("Trip {} status updated to: {}", tripId, newStatus);
        return TripResponse.from(updated);
    }

    public List<TripResponse> getPendingTrips() {
        return tripRepository.findByStatus(Trip.TripStatus.PENDING)
                .stream()
                .map(TripResponse::from)
                .collect(Collectors.toList());
    }

    public List<TripResponse> findPotentialMatches(
            Double destinationLat,
            Double destinationLng,
            LocalDateTime startTime,
            Double radiusInDegrees,
            Long requestingUserId) {

        double minLat = destinationLat - radiusInDegrees;
        double maxLat = destinationLat + radiusInDegrees;
        double minLng = destinationLng - radiusInDegrees;
        double maxLng = destinationLng + radiusInDegrees;

        LocalDateTime startWindow = startTime.minusMinutes(60);
        LocalDateTime endWindow   = startTime.plusMinutes(60);

        return tripRepository.findPotentialMatches(
                        requestingUserId,
                        minLat, maxLat,
                        minLng, maxLng,
                        startWindow, endWindow)
                .stream()
                .map(TripResponse::from)
                .collect(Collectors.toList());
    }
}
