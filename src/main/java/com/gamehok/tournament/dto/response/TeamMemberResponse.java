package com.gamehok.tournament.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TeamMemberResponse {
    private Long playerId;
    private String username;
    private String displayName;
    private String role;
    private LocalDateTime joinedAt;
}
