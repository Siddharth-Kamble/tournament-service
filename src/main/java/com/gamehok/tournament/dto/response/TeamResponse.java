package com.gamehok.tournament.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TeamResponse {
    private Long id;
    private String name;
    private String tag;
    private String captainUsername;
    private List<TeamMemberResponse> members;
    private LocalDateTime createdAt;
}
