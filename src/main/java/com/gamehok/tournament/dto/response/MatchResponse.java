package com.gamehok.tournament.dto.response;

import com.gamehok.tournament.enums.MatchStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MatchResponse {
    private Long id;
    private Long roundId;
    private Integer roundNumber;
    private String roundName;
    private Integer matchNumber;
    private ParticipantResponse participant1;
    private ParticipantResponse participant2;
    private ParticipantResponse winner;
    private MatchStatus status;
    private String venue;
    private LocalDateTime scheduledAt;
    private String scoreParticipant1;
    private String scoreParticipant2;
    private String notes;
    private Long nextMatchId;
    private LocalDateTime updatedAt;
}
