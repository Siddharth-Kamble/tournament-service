package com.gamehok.tournament.dto.request;

import com.gamehok.tournament.enums.TournamentFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateTournamentRequest {

    @NotBlank(message = "Tournament name is required")
    private String name;

    private String description;

    @NotNull(message = "Format is required (SOLO or TEAM)")
    private TournamentFormat format;

    @NotNull(message = "Max participants is required")
    @Min(value = 2, message = "Must have at least 2 participants")
    private Integer maxParticipants;

    private String game;

    @NotBlank(message = "Organizer name is required")
    private String organizer;

    private LocalDateTime registrationDeadline;
    private LocalDateTime startDate;
}
