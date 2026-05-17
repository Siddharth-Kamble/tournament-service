package com.gamehok.tournament.service;

import com.gamehok.tournament.dto.request.CreateTeamRequest;
import com.gamehok.tournament.dto.response.ParticipantResponse;
import com.gamehok.tournament.dto.response.TeamMemberResponse;
import com.gamehok.tournament.dto.response.TeamResponse;
import com.gamehok.tournament.entity.*;
import com.gamehok.tournament.enums.ParticipantType;
import com.gamehok.tournament.enums.TournamentFormat;
import com.gamehok.tournament.enums.TournamentStatus;
import com.gamehok.tournament.exception.BusinessException;
import com.gamehok.tournament.exception.ResourceNotFoundException;
import com.gamehok.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamService {

    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ParticipantRepository participantRepository;
    private final TournamentService tournamentService;

    // ─── Create Team ──────────────────────────────────────────────────────────

    @Transactional
    public TeamResponse createTeam(CreateTeamRequest request) {
        if (teamRepository.existsByName(request.getName())) {
            throw new BusinessException("A team with name '" + request.getName() + "' already exists.");
        }

        Team team = Team.builder()
                .name(request.getName())
                .tag(request.getTag())
                .captainUsername(request.getCaptainUsername())
                .build();
        team = teamRepository.save(team);

        // Add members if provided at creation time.
        // At this point the team is not registered in any tournament yet,
        // so we only check for duplicate player IDs in the request itself.
        // The one-team-per-tournament rule is enforced at registerForTournament().
        if (request.getMemberPlayerIds() != null) {
            for (Long playerId : request.getMemberPlayerIds()) {
                Player player = playerRepository.findById(playerId)
                        .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

                if (teamMemberRepository.existsByTeamIdAndPlayerId(team.getId(), playerId)) {
                    throw new BusinessException(
                        "Player ID " + playerId + " appears more than once in memberPlayerIds.");
                }

                teamMemberRepository.save(TeamMember.builder()
                        .team(team)
                        .player(player)
                        .role("MEMBER")
                        .build());
            }
        }

        log.info("Created team id={} name={}", team.getId(), team.getName());
        return toResponse(team);
    }

    // ─── Add Member to Team ───────────────────────────────────────────────────

    @Transactional
    public TeamResponse addMember(Long teamId, Long playerId) {
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        // Check: player already in THIS team
        if (teamMemberRepository.existsByTeamIdAndPlayerId(teamId, playerId)) {
            throw new BusinessException("Player '" + player.getUsername() + "' is already a member of this team.");
        }

        // One-team-per-tournament rule for addMember:
        // For every tournament this team is ALREADY registered in,
        // check whether this player is already in another team in that same tournament.
        // We get the full set of player IDs already occupying a team slot in that tournament
        // and check if the incoming player is in that set.
        List<Participant> registrations = participantRepository.findByTeamId(teamId);
        for (Participant reg : registrations) {
            Long tournamentId = reg.getTournament().getId();
            Set<Long> playersAlreadyInTournament =
                    teamMemberRepository.findAllPlayerIdsAlreadyInTournament(tournamentId);

            if (playersAlreadyInTournament.contains(playerId)) {
                throw new BusinessException(
                    "Cannot add player '" + player.getUsername() + "' to team '" + team.getName() + "'. " +
                    "This player is already part of another team that is registered in tournament ID " +
                    tournamentId + ". A player can only be in one team per tournament."
                );
            }
        }

        teamMemberRepository.save(TeamMember.builder()
                .team(team)
                .player(player)
                .role("MEMBER")
                .build());

        log.info("Added player {} to team {}", playerId, teamId);
        return toResponse(team);
    }

    // ─── Register Team for Tournament ─────────────────────────────────────────

    @Transactional
    public ParticipantResponse registerForTournament(Long tournamentId, Long teamId) {
        Tournament tournament = tournamentService.findById(tournamentId);
        Team team = findById(teamId);

        // Format check
        if (tournament.getFormat() != TournamentFormat.TEAM) {
            throw new BusinessException(
                "This tournament is for solo players. Register a player instead.");
        }
        // Status check
        if (tournament.getStatus() != TournamentStatus.REGISTRATION_OPEN) {
            throw new BusinessException(
                "Tournament registration is not open. Current status: " + tournament.getStatus());
        }
        // Duplicate registration check
        if (participantRepository.existsByTournamentIdAndTeamId(tournamentId, teamId)) {
            throw new BusinessException("Team '" + team.getName() + "' is already registered for this tournament.");
        }
        // Capacity check
        long currentCount = participantRepository.countByTournamentId(tournamentId);
        if (currentCount >= tournament.getMaxParticipants()) {
            throw new BusinessException("Tournament is full. Max participants: " + tournament.getMaxParticipants());
        }
        // Team must have members
        List<TeamMember> members = teamMemberRepository.findByTeamId(teamId);
        if (members.isEmpty()) {
            throw new BusinessException("Team must have at least one member before registering.");
        }

        // ── One-team-per-tournament rule ────────────────────────────────────
        //
        // Get all player IDs who are already in any team registered in this tournament.
        // Then check every member of the incoming team against that set.
        // If there is ANY overlap, registration is blocked.
        //
        // Example:
        //   Tournament T has Team Alpha registered. Team Alpha has players [1, 2].
        //   Now Team Beta (players [2, 3]) tries to register.
        //   Player 2 is in both teams → blocked.
        //   Error clearly says which player caused the conflict.
        //
        Set<Long> playersAlreadyInTournament =
                teamMemberRepository.findAllPlayerIdsAlreadyInTournament(tournamentId);

        for (TeamMember member : members) {
            Long playerId = member.getPlayer().getId();
            if (playersAlreadyInTournament.contains(playerId)) {
                throw new BusinessException(
                    "Cannot register team '" + team.getName() + "'. " +
                    "Player '" + member.getPlayer().getUsername() + "' is already part of another team " +
                    "registered in this tournament. " +
                    "A player can only be in one team per tournament."
                );
            }
        }

        Participant participant = Participant.builder()
                .tournament(tournament)
                .team(team)
                .type(ParticipantType.TEAM)
                .build();
        participant = participantRepository.save(participant);

        log.info("Team {} registered for tournament {}", teamId, tournamentId);

        return ParticipantResponse.builder()
                .id(participant.getId())
                .type(participant.getType())
                .displayName(team.getName())
                .seed(participant.getSeed())
                .teamId(teamId)
                .registeredAt(participant.getRegisteredAt())
                .build();
    }

    // ─── Read ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public TeamResponse getTeam(Long teamId) {
        return toResponse(findById(teamId));
    }

    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAll().stream().map(this::toResponse).toList();
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    public Team findById(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
    }

    public TeamResponse toResponse(Team team) {
        List<TeamMember> members = teamMemberRepository.findByTeamId(team.getId());
        List<TeamMemberResponse> memberResponses = members.stream()
                .map(m -> TeamMemberResponse.builder()
                        .playerId(m.getPlayer().getId())
                        .username(m.getPlayer().getUsername())
                        .displayName(m.getPlayer().getDisplayName())
                        .role(m.getRole())
                        .joinedAt(m.getJoinedAt())
                        .build())
                .toList();

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .tag(team.getTag())
                .captainUsername(team.getCaptainUsername())
                .members(memberResponses)
                .createdAt(team.getCreatedAt())
                .build();
    }
}
