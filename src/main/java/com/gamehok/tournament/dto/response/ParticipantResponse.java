package com.gamehok.tournament.dto.response;

import com.gamehok.tournament.enums.ParticipantType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ParticipantResponse {
    private Long id;
    private ParticipantType type;
    private String displayName;
    private Integer seed;
    // Only set for SOLO
    private Long playerId;
    // Only set for TEAM
    private Long teamId;
    private LocalDateTime registeredAt;
}
