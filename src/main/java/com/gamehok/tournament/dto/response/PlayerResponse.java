package com.gamehok.tournament.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PlayerResponse {
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private LocalDateTime createdAt;
}
