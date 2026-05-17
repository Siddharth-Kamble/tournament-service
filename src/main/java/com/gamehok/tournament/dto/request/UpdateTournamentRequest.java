package com.gamehok.tournament.dto.request;

import com.gamehok.tournament.enums.TournamentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateTournamentRequest {
    private String name;
    private String description;
    private TournamentStatus status;
    private LocalDateTime registrationDeadline;
    private LocalDateTime startDate;
}
