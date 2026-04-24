package com.walkingbuddy.matching_service.service;

import com.walkingbuddy.matching_service.client.TripServiceClient;
import com.walkingbuddy.matching_service.dto.MatchRequest;
import com.walkingbuddy.matching_service.dto.MatchResponse;
import com.walkingbuddy.matching_service.dto.TripResponse;
import com.walkingbuddy.matching_service.entity.Match;
import com.walkingbuddy.matching_service.exception.MatchNotFoundException;
import com.walkingbuddy.matching_service.kafka.NotificationProducer;
import com.walkingbuddy.matching_service.repository.MatchRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingService {

    private final MatchRepository matchRepository;
    private final TripServiceClient tripServiceClient;
    private final LocationService locationService;
    private final NotificationProducer notificationProducer;

    private static final String CB_TRIP_SERVICE = "tripServiceBreaker";

    @CircuitBreaker(name = CB_TRIP_SERVICE, fallbackMethod = "findMatchesFallback")
    @Transactional
    public List<MatchResponse> findMatches(Long userId, MatchRequest request) {

        log.info("=== FIND MATCHES START ===");
        log.info("Finding matches for userId: {}, tripId: {}", userId, request.getTripId());

        TripResponse myTrip = tripServiceClient.getTripById(request.getTripId());
        log.info("myTrip fetched: {}", myTrip);

        if (myTrip == null) {
            log.error("Trip {} not found or trip-service unavailable", request.getTripId());
            return new ArrayList<>();
        }

        log.info("myTrip status: {}", myTrip.getStatus()); // ADD
        log.info("myTrip userId: {}", myTrip.getUserId()); // ADD

        if (!myTrip.getUserId().equals(userId)) {
            throw new IllegalStateException("This trip does not belong to you");
        }

        if (!"PENDING".equals(myTrip.getStatus())) {
            throw new IllegalStateException(
                    "Only PENDING trips can be matched. Current status: " + myTrip.getStatus()
            );
        }


        double radiusDegrees = locationService.kmToDegreesApprox(request.getMaxDistanceKm());

        log.info("radiusDegrees: {}", radiusDegrees); // ADD

        List<TripResponse> candidates = tripServiceClient.findPotentialMatches(
                myTrip.getDestinationLatitude(),
                myTrip.getDestinationLongitude(),
                myTrip.getStartTime().toString(),
                radiusDegrees,
                userId
        );

        log.info("Found {} candidate trips from trip-service", candidates.size());

        candidates.forEach(c -> // ADD
                log.info(
                        "Candidate tripId={}, userId={}, status={}, startTime={}",
                        c.getId(),
                        c.getUserId(),
                        c.getStatus(),
                        c.getStartTime()
                )
        );

        List<MatchResponse> matches = new ArrayList<>();

        for (TripResponse candidate : candidates) {

            double distance = locationService.calculateDistance(
                    myTrip.getDestinationLatitude(),
                    myTrip.getDestinationLongitude(),
                    candidate.getDestinationLatitude(),
                    candidate.getDestinationLongitude()
            );

            if (distance > request.getMaxDistanceKm()) {
                log.debug("Skipping trip {} — distance {}km exceeds max {}km",
                        candidate.getId(), distance, request.getMaxDistanceKm());
                continue;
            }

            long timeDiffMinutes = Math.abs(
                    Duration.between(myTrip.getStartTime(), candidate.getStartTime())
                            .toMinutes()
            );

            if (timeDiffMinutes > request.getMaxTimeDifferenceMinutes()) {
                log.debug("Skipping trip {} — time diff {}min exceeds max {}min",
                        candidate.getId(), timeDiffMinutes, request.getMaxTimeDifferenceMinutes());
                continue;
            }

            double score = locationService.calculateCompatibilityScore(
                    distance,
                    timeDiffMinutes,
                    request.getMaxDistanceKm(),
                    request.getMaxTimeDifferenceMinutes()
            );

            Optional<Match> existingMatch = matchRepository.findExistingMatch(
                    request.getTripId(), candidate.getId()
            );
            if (existingMatch.isPresent()) {
                log.debug("Match already exists for trips {} and {}",
                        request.getTripId(), candidate.getId());
                MatchResponse existing = buildMatchResponse(
                        existingMatch.get(), distance, timeDiffMinutes
                );
                matches.add(existing);
                continue;
            }

            Match newMatch = Match.builder()
                    .userId(userId)
                    .matchedUserId(candidate.getUserId())
                    .tripId(request.getTripId())
                    .matchedTripId(candidate.getId())
                    .compatibilityScore(score)
                    .distanceInKm(distance)
                    .timeDifferenceMinutes(timeDiffMinutes)
                    .status(Match.MatchStatus.PENDING)
                    .build();

            Match savedMatch = matchRepository.save(newMatch);
            notificationProducer.publishMatchFoundEvent(
                    userId,
                    candidate.getUserId(),
                    savedMatch.getId(),
                    request.getTripId(),
                    candidate.getId()
            );
            log.info("Created match {} between trips {} and {} (score: {})",
                    savedMatch.getId(), request.getTripId(), candidate.getId(), score);

            updateTripToMatched(request.getTripId(), candidate.getId(),
                    userId, candidate.getUserId(), savedMatch.getId());

            matches.add(buildMatchResponse(savedMatch, distance, timeDiffMinutes));
        }

        log.info("Returning {} matches for tripId: {}", matches.size(), request.getTripId());
        return matches;
    }

    public List<MatchResponse> findMatchesFallback(Long userId,
                                                   MatchRequest request,
                                                   Throwable throwable) {
        log.error("Circuit breaker triggered for findMatches. " +
                "tripId: {}, reason: {}", request.getTripId(), throwable.getMessage());
        return new ArrayList<>();
    }

    @Scheduled(fixedDelay = 30000)
    @CircuitBreaker(name = CB_TRIP_SERVICE, fallbackMethod = "scheduledMatchingFallback")
    public void runScheduledMatching() {
        log.info("Running scheduled matching job at: {}", LocalDateTime.now());

        List<TripResponse> pendingTrips = tripServiceClient.getPendingTrips();

        if (pendingTrips == null || pendingTrips.isEmpty()) {
            log.info("No pending trips found. Scheduled matching complete.");
            return;
        }

        log.info("Processing {} pending trips for automatic matching", pendingTrips.size());

        for (TripResponse trip : pendingTrips) {
            try {
                MatchRequest autoRequest = new MatchRequest();
                autoRequest.setTripId(trip.getId());
                autoRequest.setMaxDistanceKm(2.0);
                autoRequest.setMaxTimeDifferenceMinutes(60);

                List<MatchResponse> results = findMatches(trip.getUserId(), autoRequest);

                if (!results.isEmpty()) {
                    log.info("Auto-matched trip {} — found {} matches",
                            trip.getId(), results.size());
                }
            } catch (Exception e) {
                log.error("Error auto-matching trip {}: {}", trip.getId(), e.getMessage());
            }
        }

        log.info("Scheduled matching job completed.");
    }

    public void scheduledMatchingFallback(Throwable throwable) {
        log.error("Scheduled matching failed — circuit open. " +
                "Will retry in 30s. Reason: {}", throwable.getMessage());
    }

    public List<MatchResponse> getMatchesForUser(Long userId) {
        return matchRepository.findAllMatchesForUser(userId)
                .stream()
                .map(match -> buildMatchResponse(match,
                        match.getDistanceInKm(),
                        match.getTimeDifferenceMinutes()))
                .collect(Collectors.toList());
    }

    public MatchResponse getMatchById(Long matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new MatchNotFoundException(matchId));
        return buildMatchResponse(match,
                match.getDistanceInKm(),
                match.getTimeDifferenceMinutes());
    }

    @Transactional
    public MatchResponse respondToMatch(Long matchId, Long userId, boolean accepted) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new MatchNotFoundException(matchId));

        boolean isParticipant = match.getUserId().equals(userId)
                || match.getMatchedUserId().equals(userId);

        if (!isParticipant) {
            throw new IllegalStateException("You are not part of this match");
        }

        if (accepted) {
            match.setStatus(Match.MatchStatus.ACCEPTED);
            log.info("Match {} accepted by userId: {}", matchId, userId);
        } else {
            match.setStatus(Match.MatchStatus.REJECTED);
            log.info("Match {} rejected by userId: {}", matchId, userId);

            revertTripsToPending(match);
        }

        Match updated = matchRepository.save(match);

        notificationProducer.publishMatchResponseEvent(
                userId,
                match.getMatchedUserId().equals(userId) ? match.getUserId() : match.getMatchedUserId(),
                matchId,
                accepted
        );
        return buildMatchResponse(updated,
                updated.getDistanceInKm(),
                updated.getTimeDifferenceMinutes());
    }


    private void updateTripToMatched(Long tripId, Long matchedTripId,
                                     Long userId, Long matchedUserId,
                                     Long matchId) {
        try {
            tripServiceClient.updateTripStatus(tripId, Map.of(
                    "status", "MATCHED",
                    "matchedUserId", matchedUserId,
                    "matchId", matchId
            ));

            tripServiceClient.updateTripStatus(matchedTripId, Map.of(
                    "status", "MATCHED",
                    "matchedUserId", userId,
                    "matchId", matchId
            ));
        } catch (Exception e) {
            log.error("Failed to update trip statuses: {}", e.getMessage());
        }
    }

    private void revertTripsToPending(Match match) {
        try {
            tripServiceClient.updateTripStatus(match.getTripId(), Map.of(
                    "status", "PENDING"
            ));
            tripServiceClient.updateTripStatus(match.getMatchedTripId(), Map.of(
                    "status", "PENDING"
            ));
        } catch (Exception e) {
            log.error("Failed to revert trip statuses: {}", e.getMessage());
        }
    }

    private MatchResponse buildMatchResponse(Match match,
                                             double distanceKm,
                                             long timeDiffMinutes) {
        String summary = String.format(
                "Match found! Destinations are %.1f km apart, " +
                        "departure times differ by %d minutes. " +
                        "Compatibility score: %.1f/100",
                distanceKm, timeDiffMinutes, match.getCompatibilityScore()
        );

        MatchResponse response = MatchResponse.from(match);
        response.setSummary(summary);
        return response;
    }
}
