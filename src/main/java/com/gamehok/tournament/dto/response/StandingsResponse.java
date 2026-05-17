package com.gamehok.tournament.dto.response;

import com.gamehok.tournament.enums.TournamentStatus;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StandingsResponse {
    private Long tournamentId;
    private String tournamentName;
    private TournamentStatus tournamentStatus;
    private List<StandingEntry> standings;

    @Data
    @Builder
    public static class StandingEntry {
        private Integer position;      // 1 = champion
        private String displayName;
        private Long participantId;
        private Integer roundReached;  // Highest round number they played in
        private String roundName;      // "Champion", "Runner-up", "Semifinalist", etc.
        private Boolean eliminated;
    }
}
