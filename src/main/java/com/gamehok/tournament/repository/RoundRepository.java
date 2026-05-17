package com.gamehok.tournament.repository;

import com.gamehok.tournament.entity.Round;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoundRepository extends JpaRepository<Round, Long> {
    List<Round> findByTournamentIdOrderByRoundNumberAsc(Long tournamentId);
    Optional<Round> findByTournamentIdAndRoundNumber(Long tournamentId, Integer roundNumber);
    boolean existsByTournamentId(Long tournamentId);
}
