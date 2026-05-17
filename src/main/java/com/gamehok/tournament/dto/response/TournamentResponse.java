package com.gamehok.tournament.dto.response;

import com.gamehok.tournament.enums.TournamentFormat;
import com.gamehok.tournament.enums.TournamentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TournamentResponse {
    private Long id;
    private String name;
    private String description;
    private TournamentFormat format;
    private TournamentStatus status;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String game;
    private String organizer;
    private LocalDateTime registrationDeadline;
    private LocalDateTime startDate;
    private LocalDateTime createdAt;
}
