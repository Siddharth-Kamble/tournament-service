package com.gamehok.tournament.repository;

import com.gamehok.tournament.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    List<Participant> findByTournamentIdOrderBySeedAsc(Long tournamentId);
    Optional<Participant> findByTournamentIdAndPlayerId(Long tournamentId, Long playerId);
    Optional<Participant> findByTournamentIdAndTeamId(Long tournamentId, Long teamId);
    boolean existsByTournamentIdAndPlayerId(Long tournamentId, Long playerId);
    boolean existsByTournamentIdAndTeamId(Long tournamentId, Long teamId);
    long countByTournamentId(Long tournamentId);

    // Used to find all tournaments a team is registered in
    List<Participant> findByTeamId(Long teamId);
}
