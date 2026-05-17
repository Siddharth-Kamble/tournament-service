package com.gamehok.tournament.repository;

import com.gamehok.tournament.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeamId(Long teamId);

    boolean existsByTeamIdAndPlayerId(Long teamId, Long playerId);


    @Query("SELECT tm.player.id FROM TeamMember tm " +
           "WHERE tm.team.id IN (" +
           "  SELECT p.team.id FROM Participant p " +
           "  WHERE p.tournament.id = :tournamentId " +
           "  AND p.team IS NOT NULL" +
           ")")
    Set<Long> findAllPlayerIdsAlreadyInTournament(@Param("tournamentId") Long tournamentId);
}
