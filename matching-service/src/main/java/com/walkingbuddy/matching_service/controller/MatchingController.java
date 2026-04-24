package com.walkingbuddy.matching_service.controller;

import com.walkingbuddy.matching_service.dto.MatchRequest;
import com.walkingbuddy.matching_service.dto.MatchResponse;
import com.walkingbuddy.matching_service.service.MatchingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchingController {

    private final MatchingService matchingService;

    @PostMapping("/find")
    public ResponseEntity<List<MatchResponse>> findMatches(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody MatchRequest request) {

        List<MatchResponse> matches = matchingService.findMatches(userId, request);
        return ResponseEntity.ok(matches);
    }

    @GetMapping("/my-matches")
    public ResponseEntity<List<MatchResponse>> getMyMatches(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(matchingService.getMatchesForUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatch(@PathVariable Long id) {
        return ResponseEntity.ok(matchingService.getMatchById(id));
    }

    @PostMapping("/{id}/respond")
    public ResponseEntity<MatchResponse> respondToMatch(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Boolean> response) {

        boolean accepted = response.getOrDefault("accepted", false);
        return ResponseEntity.ok(
                matchingService.respondToMatch(id, userId, accepted)
        );
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "matching-service"
        ));
    }
}
