package com.gamehok.tournament.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BracketResponse {
    private Long tournamentId;
    private String tournamentName;
    private List<RoundResponse> rounds;
}
