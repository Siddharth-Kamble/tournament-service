package com.gamehok.tournament.service;

import com.gamehok.tournament.dto.request.RegisterPlayerRequest;
import com.gamehok.tournament.dto.response.ParticipantResponse;
import com.gamehok.tournament.dto.response.PlayerResponse;
import com.gamehok.tournament.entity.Participant;
import com.gamehok.tournament.entity.Player;
import com.gamehok.tournament.entity.Tournament;
import com.gamehok.tournament.enums.ParticipantType;
import com.gamehok.tournament.enums.TournamentFormat;
import com.gamehok.tournament.enums.TournamentStatus;
import com.gamehok.tournament.exception.BusinessException;
import com.gamehok.tournament.exception.ResourceNotFoundException;
import com.gamehok.tournament.repository.ParticipantRepository;
import com.gamehok.tournament.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final ParticipantRepository participantRepository;
    private final TournamentService tournamentService;

    @Transactional
    public PlayerResponse createPlayer(RegisterPlayerRequest request) {
        if (playerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("A player with email " + request.getEmail() + " already exists.");
        }
        Player player = Player.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .displayName(request.getDisplayName())
                .build();
        player = playerRepository.save(player);
        log.info("Created player id={} username={}", player.getId(), player.getUsername());
        return toResponse(player);
    }

    @Transactional
    public ParticipantResponse registerForTournament(Long tournamentId, Long playerId) {
        Tournament tournament = tournamentService.findById(tournamentId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        // Validations
        if (tournament.getFormat() != TournamentFormat.SOLO) {
            throw new BusinessException("This tournament is team-based. Register a team instead.");
        }
        if (tournament.getStatus() != TournamentStatus.REGISTRATION_OPEN) {
            throw new BusinessException("Tournament registration is not open. Current status: " + tournament.getStatus());
        }
        if (participantRepository.existsByTournamentIdAndPlayerId(tournamentId, playerId)) {
            throw new BusinessException("Player is already registered for this tournament.");
        }
        long currentCount = participantRepository.countByTournamentId(tournamentId);
        if (currentCount >= tournament.getMaxParticipants()) {
            throw new BusinessException("Tournament is full. Max participants: " + tournament.getMaxParticipants());
        }

        Participant participant = Participant.builder()
                .tournament(tournament)
                .player(player)
                .type(ParticipantType.PLAYER)
                .build();
        participant = participantRepository.save(participant);
        log.info("Player {} registered for tournament {}", playerId, tournamentId);
        return toParticipantResponse(participant);
    }

    @Transactional(readOnly = true)
    public PlayerResponse getPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));
    }

    @Transactional(readOnly = true)
    public List<PlayerResponse> getAllPlayers() {
        return playerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public PlayerResponse toResponse(Player p) {
        return PlayerResponse.builder()
                .id(p.getId())
                .username(p.getUsername())
                .email(p.getEmail())
                .displayName(p.getDisplayName())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public ParticipantResponse toParticipantResponse(Participant p) {
        return ParticipantResponse.builder()
                .id(p.getId())
                .type(p.getType())
                .displayName(p.getDisplayName())
                .seed(p.getSeed())
                .playerId(p.getPlayer() != null ? p.getPlayer().getId() : null)
                .teamId(p.getTeam() != null ? p.getTeam().getId() : null)
                .registeredAt(p.getRegisteredAt())
                .build();
    }
}
