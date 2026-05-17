package com.gamehok.tournament.repository;

import com.gamehok.tournament.entity.Tournament;
import com.gamehok.tournament.enums.TournamentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    List<Tournament> findByStatus(TournamentStatus status);
    List<Tournament> findByOrganizer(String organizer);
}
