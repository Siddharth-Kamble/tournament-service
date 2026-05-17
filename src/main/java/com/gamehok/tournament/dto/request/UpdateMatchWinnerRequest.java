package com.gamehok.tournament.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMatchWinnerRequest {

    @NotNull(message = "Winner participant ID is required")
    private Long winnerId;

    // Optional final scores
    private String scoreParticipant1;
    private String scoreParticipant2;
}
