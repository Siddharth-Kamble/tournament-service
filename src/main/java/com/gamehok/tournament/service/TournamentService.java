package com.gamehok.tournament.service;

import com.gamehok.tournament.dto.request.CreateTournamentRequest;
import com.gamehok.tournament.dto.request.UpdateTournamentRequest;
import com.gamehok.tournament.dto.response.TournamentResponse;
import com.gamehok.tournament.entity.Tournament;
import com.gamehok.tournament.enums.TournamentStatus;
import com.gamehok.tournament.exception.BusinessException;
import com.gamehok.tournament.exception.ResourceNotFoundException;
import com.gamehok.tournament.repository.ParticipantRepository;
import com.gamehok.tournament.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final ParticipantRepository participantRepository;

    @Transactional
    public TournamentResponse createTournament(CreateTournamentRequest request) {
        // Validate maxParticipants is power of 2 (required for clean single-elimination bracket)
        if (!isPowerOfTwo(request.getMaxParticipants())) {
            throw new BusinessException(
                "maxParticipants must be a power of 2 (e.g. 2, 4, 8, 16, 32, 64) for single-elimination brackets."
            );
        }

        Tournament tournament = Tournament.builder()
                .name(request.getName())
                .description(request.getDescription())
                .format(request.getFormat())
                .maxParticipants(request.getMaxParticipants())
                .game(request.getGame())
                .organizer(request.getOrganizer())
                .registrationDeadline(request.getRegistrationDeadline())
                .startDate(request.getStartDate())
                .status(TournamentStatus.REGISTRATION_OPEN)
                .build();

        tournament = tournamentRepository.save(tournament);
        log.info("Created tournament id={} name={}", tournament.getId(), tournament.getName());
        return toResponse(tournament, 0);
    }

    @Transactional(readOnly = true)
    public TournamentResponse getTournament(Long id) {
        Tournament t = findById(id);
        long count = participantRepository.countByTournamentId(id);
        return toResponse(t, (int) count);
    }

    @Transactional(readOnly = true)
    public List<TournamentResponse> getAllTournaments() {
        return tournamentRepository.findAll().stream()
                .map(t -> toResponse(t, (int) participantRepository.countByTournamentId(t.getId())))
                .toList();
    }

    @Transactional
    public TournamentResponse updateTournament(Long id, UpdateTournamentRequest request) {
        Tournament t = findById(id);

        if (request.getName() != null) t.setName(request.getName());
        if (request.getDescription() != null) t.setDescription(request.getDescription());
        if (request.getStatus() != null) t.setStatus(request.getStatus());
        if (request.getRegistrationDeadline() != null) t.setRegistrationDeadline(request.getRegistrationDeadline());
        if (request.getStartDate() != null) t.setStartDate(request.getStartDate());

        t = tournamentRepository.save(t);
        long count = participantRepository.countByTournamentId(id);
        return toResponse(t, (int) count);
    }

    /** Called internally by BracketService to persist tournament status changes. */
    @Transactional
    public void updateTournamentEntity(Tournament tournament) {
        tournamentRepository.save(tournament);
    }

    public Tournament findById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament", id));
    }

    private boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    public TournamentResponse toResponse(Tournament t, int participantCount) {
        return TournamentResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .description(t.getDescription())
                .format(t.getFormat())
                .status(t.getStatus())
                .maxParticipants(t.getMaxParticipants())
                .currentParticipants(participantCount)
                .game(t.getGame())
                .organizer(t.getOrganizer())
                .registrationDeadline(t.getRegistrationDeadline())
                .startDate(t.getStartDate())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
