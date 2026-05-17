package com.gamehok.tournament.repository;

import com.gamehok.tournament.entity.Match;
import com.gamehok.tournament.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByRoundIdOrderByMatchNumberAsc(Long roundId);

    @Query("SELECT m FROM Match m WHERE m.round.tournament.id = :tournamentId ORDER BY m.round.roundNumber, m.matchNumber")
    List<Match> findAllByTournamentId(Long tournamentId);

    Optional<Match> findByRoundIdAndMatchNumber(Long roundId, Integer matchNumber);

    List<Match> findByRoundTournamentIdAndStatus(Long tournamentId, MatchStatus status);
}
