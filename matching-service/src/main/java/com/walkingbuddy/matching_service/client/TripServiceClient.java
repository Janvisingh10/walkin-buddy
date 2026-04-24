package com.walkingbuddy.matching_service.client;

import com.walkingbuddy.matching_service.dto.TripResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@FeignClient(
        name = "trip-service",
        fallback = TripServiceClient.TripServiceFallback.class
)
public interface TripServiceClient {

    @GetMapping("/api/trips/{id}")
    TripResponse getTripById(@PathVariable("id") Long tripId);

    @GetMapping("/api/trips/pending")
    List<TripResponse> getPendingTrips();

    @GetMapping("/api/trips/search/matches")
    List<TripResponse> findPotentialMatches(
            @RequestParam("destinationLat") Double destinationLat,
            @RequestParam("destinationLng") Double destinationLng,
            @RequestParam("startTime")      String startTime,
            @RequestParam("radius")         Double radius,
            @RequestParam("requestingUserId") Long requestingUserId
    );

    @PutMapping("/api/trips/{id}/status")
    TripResponse updateTripStatus(
            @PathVariable("id") Long tripId,
            @RequestBody Map<String, Object> statusUpdate
    );

    @org.springframework.stereotype.Component
    class TripServiceFallback implements TripServiceClient {

        @Override
        public TripResponse getTripById(Long tripId) {
            return null;
        }

        @Override
        public List<TripResponse> getPendingTrips() {
            return Collections.emptyList();
        }

        @Override
        public List<TripResponse> findPotentialMatches(
                Double destinationLat, Double destinationLng,
                String startTime, Double radius, Long requestingUserId) {
            return Collections.emptyList();
        }

        @Override
        public TripResponse updateTripStatus(Long tripId, Map<String, Object> statusUpdate) {
            return null;
        }
    }
}
