package com.gamehok.tournament.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterTeamRequest {

    @NotNull(message = "Team ID is required")
    private Long teamId;
}
