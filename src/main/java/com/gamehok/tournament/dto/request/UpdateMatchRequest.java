package com.gamehok.tournament.dto.request;

import com.gamehok.tournament.enums.MatchStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateMatchRequest {
    private String venue;
    private LocalDateTime scheduledAt;
    private MatchStatus status;
    private String scoreParticipant1;
    private String scoreParticipant2;
    private String notes;
}
