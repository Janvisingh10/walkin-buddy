package com.walkingbuddy.matching_service.repository;

import com.walkingbuddy.matching_service.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    @Query("SELECT m FROM Match m WHERE m.userId = :userId " +
            "OR m.matchedUserId = :userId ORDER BY m.createdAt DESC")
    List<Match> findAllMatchesForUser(@Param("userId") Long userId);

    @Query("SELECT m FROM Match m WHERE " +
            "(m.tripId = :tripId AND m.matchedTripId = :matchedTripId) OR " +
            "(m.tripId = :matchedTripId AND m.matchedTripId = :tripId)")
    Optional<Match> findExistingMatch(
            @Param("tripId")        Long tripId,
            @Param("matchedTripId") Long matchedTripId
    );

    List<Match> findByTripIdAndStatus(Long tripId, Match.MatchStatus status);

    List<Match> findByUserIdAndStatus(Long userId, Match.MatchStatus status);
}
