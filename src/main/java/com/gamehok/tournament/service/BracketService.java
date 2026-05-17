package com.gamehok.tournament.service;

import com.gamehok.tournament.dto.response.*;
import com.gamehok.tournament.entity.*;
import com.gamehok.tournament.enums.MatchStatus;
import com.gamehok.tournament.enums.TournamentStatus;
import com.gamehok.tournament.exception.BusinessException;
import com.gamehok.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BracketService {

    private final TournamentService tournamentService;
    private final RoundRepository roundRepository;
    private final MatchRepository matchRepository;
    private final ParticipantRepository participantRepository;

    // ─── Generate Bracket ─────────────────────────────────────────────────────

    @Transactional
    public BracketResponse generateBracket(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);

        if (roundRepository.existsByTournamentId(tournamentId)) {
            throw new BusinessException("Bracket already generated for this tournament. Use GET /bracket to view it.");
        }

        List<Participant> participants = participantRepository.findByTournamentIdOrderBySeedAsc(tournamentId);
        if (participants.size() < 2) {
            throw new BusinessException("Need at least 2 registered participants to generate a bracket.");
        }

        // Shuffle for random seeding and assign seed numbers
        Collections.shuffle(participants);
        for (int i = 0; i < participants.size(); i++) {
            participants.get(i).setSeed(i + 1);
        }
        participantRepository.saveAll(participants);

        int totalParticipants = participants.size();
        // Pad to next power of 2 if needed (can happen if not all slots filled before generation)
        int bracketSize = nextPowerOfTwo(totalParticipants);
        int totalRounds = (int) (Math.log(bracketSize) / Math.log(2));

        log.info("Generating bracket for tournament {} with {} participants, {} rounds", tournamentId, totalParticipants, totalRounds);

        // Create all rounds and matches up front (with null participants for future rounds)
        List<Round> rounds = new ArrayList<>();
        List<List<Match>> matchesByRound = new ArrayList<>();

        for (int r = 1; r <= totalRounds; r++) {
            Round round = Round.builder()
                    .tournament(tournament)
                    .roundNumber(r)
                    .name(getRoundName(r, totalRounds))
                    .build();
            round = roundRepository.save(round);
            rounds.add(round);

            int matchesInRound = bracketSize / (int) Math.pow(2, r);
            List<Match> roundMatches = new ArrayList<>();
            for (int m = 1; m <= matchesInRound; m++) {
                Match match = Match.builder()
                        .round(round)
                        .matchNumber(m)
                        .status(MatchStatus.PENDING)
                        .build();
                match = matchRepository.save(match);
                roundMatches.add(match);
            }
            matchesByRound.add(roundMatches);
        }

        // Link each match in round r to the correct match in round r+1
        for (int r = 0; r < totalRounds - 1; r++) {
            List<Match> currentRoundMatches = matchesByRound.get(r);
            List<Match> nextRoundMatches = matchesByRound.get(r + 1);

            for (int m = 0; m < currentRoundMatches.size(); m++) {
                Match current = currentRoundMatches.get(m);
                Match next = nextRoundMatches.get(m / 2);
                current.setNextMatch(next);
                current.setNextMatchSlot((m % 2 == 0) ? 1 : 2); // even index -> slot 1, odd -> slot 2
                matchRepository.save(current);
            }
        }

        // Fill Round 1 with participants (BYE if fewer participants than bracket size)
        List<Match> firstRoundMatches = matchesByRound.get(0);
        for (int m = 0; m < firstRoundMatches.size(); m++) {
            Match match = firstRoundMatches.get(m);
            int p1Index = m * 2;
            int p2Index = m * 2 + 1;

            Participant p1 = p1Index < participants.size() ? participants.get(p1Index) : null;
            Participant p2 = p2Index < participants.size() ? participants.get(p2Index) : null;

            match.setParticipant1(p1);
            match.setParticipant2(p2);

            if (p1 != null && p2 == null) {
                // BYE: p1 advances automatically
                match.setWinner(p1);
                match.setStatus(MatchStatus.BYE);
                advanceWinner(match, p1);
            } else if (p1 != null) {
                match.setStatus(MatchStatus.SCHEDULED);
            }
            matchRepository.save(match);
        }

        // Update tournament status
        tournament.setStatus(TournamentStatus.IN_PROGRESS);
        tournamentService.updateTournamentEntity(tournament);

        return getBracket(tournamentId);
    }

    // ─── Get Bracket ──────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public BracketResponse getBracket(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);

        if (!roundRepository.existsByTournamentId(tournamentId)) {
            throw new BusinessException("Bracket has not been generated yet for this tournament.");
        }

        List<Round> rounds = roundRepository.findByTournamentIdOrderByRoundNumberAsc(tournamentId);
        List<RoundResponse> roundResponses = rounds.stream()
                .map(this::toRoundResponse)
                .toList();

        return BracketResponse.builder()
                .tournamentId(tournamentId)
                .tournamentName(tournament.getName())
                .rounds(roundResponses)
                .build();
    }

    // ─── Get / Update Match ───────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public MatchResponse getMatch(Long matchId) {
        Match match = findMatchById(matchId);
        return toMatchResponse(match);
    }

    @Transactional
    public MatchResponse updateMatchDetails(Long matchId, com.gamehok.tournament.dto.request.UpdateMatchRequest request) {
        Match match = findMatchById(matchId);

        if (match.getStatus() == MatchStatus.COMPLETED || match.getStatus() == MatchStatus.BYE) {
            throw new BusinessException("Cannot update details of a completed or BYE match.");
        }

        if (request.getVenue() != null) match.setVenue(request.getVenue());
        if (request.getScheduledAt() != null) match.setScheduledAt(request.getScheduledAt());
        if (request.getStatus() != null) match.setStatus(request.getStatus());
        if (request.getScoreParticipant1() != null) match.setScoreParticipant1(request.getScoreParticipant1());
        if (request.getScoreParticipant2() != null) match.setScoreParticipant2(request.getScoreParticipant2());
        if (request.getNotes() != null) match.setNotes(request.getNotes());

        match = matchRepository.save(match);
        return toMatchResponse(match);
    }

    @Transactional
    public MatchResponse updateMatchWinner(Long matchId, com.gamehok.tournament.dto.request.UpdateMatchWinnerRequest request) {
        Match match = findMatchById(matchId);

        if (match.getStatus() == MatchStatus.COMPLETED) {
            throw new BusinessException("Match winner is already set.");
        }
        if (match.getStatus() == MatchStatus.BYE) {
            throw new BusinessException("BYE matches are auto-resolved and cannot be manually updated.");
        }
        if (match.getParticipant1() == null || match.getParticipant2() == null) {
            throw new BusinessException("Both participants must be assigned before a winner can be set.");
        }

        Long winnerId = request.getWinnerId();
        Participant winner;
        if (match.getParticipant1().getId().equals(winnerId)) {
            winner = match.getParticipant1();
        } else if (match.getParticipant2().getId().equals(winnerId)) {
            winner = match.getParticipant2();
        } else {
            throw new BusinessException("Winner must be one of the match participants. Provided ID: " + winnerId);
        }

        match.setWinner(winner);
        match.setStatus(MatchStatus.COMPLETED);
        if (request.getScoreParticipant1() != null) match.setScoreParticipant1(request.getScoreParticipant1());
        if (request.getScoreParticipant2() != null) match.setScoreParticipant2(request.getScoreParticipant2());

        matchRepository.save(match);
        log.info("Match {} completed. Winner: {}", matchId, winner.getDisplayName());

        // Advance winner to the next match
        if (match.getNextMatch() != null) {
            advanceWinner(match, winner);
        } else {
            // This was the Final — mark tournament as COMPLETED
            Tournament tournament = match.getRound().getTournament();
            tournament.setStatus(TournamentStatus.COMPLETED);
            tournamentService.updateTournamentEntity(tournament);
            log.info("Tournament {} completed! Champion: {}", tournament.getId(), winner.getDisplayName());
        }

        return toMatchResponse(match);
    }

    // ─── Standings ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public StandingsResponse getStandings(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);
        List<Round> rounds = roundRepository.findByTournamentIdOrderByRoundNumberAsc(tournamentId);

        if (rounds.isEmpty()) {
            throw new BusinessException("Bracket has not been generated yet.");
        }

        int totalRounds = rounds.size();
        List<StandingsResponse.StandingEntry> entries = new ArrayList<>();
        List<Match> allMatches = matchRepository.findAllByTournamentId(tournamentId);

        // Find champion (winner of the final match)
        Round finalRound = rounds.get(totalRounds - 1);
        Match finalMatch = finalRound.getMatches().isEmpty()
                ? matchRepository.findByRoundIdOrderByMatchNumberAsc(finalRound.getId()).get(0)
                : finalRound.getMatches().get(0);

        List<Participant> allParticipants = participantRepository.findByTournamentIdOrderBySeedAsc(tournamentId);

        for (Participant p : allParticipants) {
            // Find the furthest round this participant reached
            int maxRound = 0;
            boolean isEliminated = true;

            for (Match match : allMatches) {
                boolean inMatch = (match.getParticipant1() != null && match.getParticipant1().getId().equals(p.getId()))
                        || (match.getParticipant2() != null && match.getParticipant2().getId().equals(p.getId()));

                if (inMatch) {
                    maxRound = Math.max(maxRound, match.getRound().getRoundNumber());
                    // If match not yet completed, they're not eliminated yet
                    if (match.getStatus() != MatchStatus.COMPLETED && match.getStatus() != MatchStatus.BYE) {
                        isEliminated = false;
                    }
                    // If they won this match, they're not eliminated at this round
                    if (match.getWinner() != null && match.getWinner().getId().equals(p.getId())) {
                        isEliminated = false; // they may be eliminated in a future round
                    }
                }
            }

            // Re-check: if their last match has a winner that is NOT them, they are eliminated
            boolean finallyEliminated = allMatches.stream()
                    .filter(m -> (m.getParticipant1() != null && m.getParticipant1().getId().equals(p.getId()))
                            || (m.getParticipant2() != null && m.getParticipant2().getId().equals(p.getId())))
                    .filter(m -> m.getStatus() == MatchStatus.COMPLETED)
                    .anyMatch(m -> !m.getWinner().getId().equals(p.getId()));

            String label = getStandingLabel(p, finalMatch, maxRound, totalRounds, finallyEliminated);
            int position = getPosition(p, finalMatch, maxRound, totalRounds, finallyEliminated, allParticipants.size());

            entries.add(StandingsResponse.StandingEntry.builder()
                    .participantId(p.getId())
                    .displayName(p.getDisplayName())
                    .roundReached(maxRound)
                    .roundName(label)
                    .eliminated(finallyEliminated)
                    .position(position)
                    .build());
        }

        entries.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));

        return StandingsResponse.builder()
                .tournamentId(tournamentId)
                .tournamentName(tournament.getName())
                .tournamentStatus(tournament.getStatus())
                .standings(entries)
                .build();
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private void advanceWinner(Match match, Participant winner) {
        Match nextMatch = matchRepository.findById(match.getNextMatch().getId())
                .orElseThrow(() -> new BusinessException("Next match not found."));

        if (match.getNextMatchSlot() == 1) {
            nextMatch.setParticipant1(winner);
        } else {
            nextMatch.setParticipant2(winner);
        }

        // If the next match now has both participants, mark it SCHEDULED
        if (nextMatch.getParticipant1() != null && nextMatch.getParticipant2() != null) {
            nextMatch.setStatus(MatchStatus.SCHEDULED);
        }

        matchRepository.save(nextMatch);
        log.info("Advanced {} to match {}", winner.getDisplayName(), nextMatch.getId());
    }

    private Match findMatchById(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new com.gamehok.tournament.exception.ResourceNotFoundException("Match", matchId));
    }

    private String getRoundName(int roundNumber, int totalRounds) {
        int roundFromEnd = totalRounds - roundNumber + 1;
        return switch (roundFromEnd) {
            case 1 -> "Final";
            case 2 -> "Semifinals";
            case 3 -> "Quarterfinals";
            default -> {
                int matchCount = (int) Math.pow(2, roundFromEnd - 1);
                yield "Round of " + (matchCount * 2);
            }
        };
    }

    private int nextPowerOfTwo(int n) {
        int p = 1;
        while (p < n) p <<= 1;
        return p;
    }

    private String getStandingLabel(Participant p, Match finalMatch, int maxRound, int totalRounds, boolean eliminated) {
        if (finalMatch.getWinner() != null && finalMatch.getWinner().getId().equals(p.getId())) return "Champion";
        if (maxRound == totalRounds && eliminated) return "Runner-up";
        if (maxRound == totalRounds - 1 && eliminated) return "Semifinalist";
        if (maxRound == totalRounds - 2 && eliminated) return "Quarterfinalist";
        if (maxRound == 0) return "Registered";
        if (!eliminated) return "Active";
        return "Round " + maxRound + " Exit";
    }

    private int getPosition(Participant p, Match finalMatch, int maxRound, int totalRounds, boolean eliminated, int total) {
        if (finalMatch.getWinner() != null && finalMatch.getWinner().getId().equals(p.getId())) return 1;
        if (maxRound == totalRounds && eliminated) return 2;
        if (maxRound == totalRounds - 1 && eliminated) return 3;
        if (!eliminated) return 0; // still competing
        // Group by round reached (earlier exit = higher number)
        return total - maxRound;
    }

    // ─── Mapping helpers ──────────────────────────────────────────────────────

    private RoundResponse toRoundResponse(Round round) {
        List<Match> matches = matchRepository.findByRoundIdOrderByMatchNumberAsc(round.getId());
        return RoundResponse.builder()
                .id(round.getId())
                .roundNumber(round.getRoundNumber())
                .name(round.getName())
                .matches(matches.stream().map(this::toMatchResponse).toList())
                .build();
    }

    public MatchResponse toMatchResponse(Match match) {
        return MatchResponse.builder()
                .id(match.getId())
                .roundId(match.getRound().getId())
                .roundNumber(match.getRound().getRoundNumber())
                .roundName(match.getRound().getName())
                .matchNumber(match.getMatchNumber())
                .participant1(match.getParticipant1() != null ? toParticipantResponse(match.getParticipant1()) : null)
                .participant2(match.getParticipant2() != null ? toParticipantResponse(match.getParticipant2()) : null)
                .winner(match.getWinner() != null ? toParticipantResponse(match.getWinner()) : null)
                .status(match.getStatus())
                .venue(match.getVenue())
                .scheduledAt(match.getScheduledAt())
                .scoreParticipant1(match.getScoreParticipant1())
                .scoreParticipant2(match.getScoreParticipant2())
                .notes(match.getNotes())
                .nextMatchId(match.getNextMatch() != null ? match.getNextMatch().getId() : null)
                .updatedAt(match.getUpdatedAt())
                .build();
    }

    private ParticipantResponse toParticipantResponse(Participant p) {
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
