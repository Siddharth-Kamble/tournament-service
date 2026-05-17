package com.gamehok.tournament.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateTeamRequest {

    @NotBlank(message = "Team name is required")
    private String name;

    private String tag;

    @NotBlank(message = "Captain username is required")
    private String captainUsername;

     private List<Long> memberPlayerIds;
}
