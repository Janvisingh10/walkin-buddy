package com.walkingbuddy.trip_service.controller;

import com.walkingbuddy.trip_service.dto.TripRequest;
import com.walkingbuddy.trip_service.dto.TripResponse;
import com.walkingbuddy.trip_service.entity.Trip;
import com.walkingbuddy.trip_service.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TripRequest request) {

        TripResponse response = tripService.createTrip(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getTripById(id));
    }

    @GetMapping("/my-trips")
    public ResponseEntity<List<TripResponse>> getMyTrips(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(tripService.getMyTrips(userId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<TripResponse>> getActiveTrips(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(tripService.getActiveTrips(userId));
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(tripService.cancelTrip(id, userId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TripResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> statusUpdate) {

        Trip.TripStatus newStatus = Trip.TripStatus.valueOf(
                (String) statusUpdate.get("status")
        );
        Long matchedUserId = statusUpdate.get("matchedUserId") != null
                ? Long.parseLong(statusUpdate.get("matchedUserId").toString())
                : null;
        Long matchId = statusUpdate.get("matchId") != null
                ? Long.parseLong(statusUpdate.get("matchId").toString())
                : null;

        return ResponseEntity.ok(
                tripService.updateTripStatus(id, newStatus, matchedUserId, matchId)
        );
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TripResponse>> getPendingTrips() {
        return ResponseEntity.ok(tripService.getPendingTrips());
    }

    @GetMapping("/search/matches")
    public ResponseEntity<List<TripResponse>> findPotentialMatches(
            @RequestParam Double destinationLat,
            @RequestParam Double destinationLng,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,
            @RequestParam(defaultValue = "0.05") Double radius,
            @RequestParam Long requestingUserId) {

        return ResponseEntity.ok(
                tripService.findPotentialMatches(
                        destinationLat, destinationLng,
                        startTime, radius, requestingUserId)
        );
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "trip-service"
        ));
    }
}
