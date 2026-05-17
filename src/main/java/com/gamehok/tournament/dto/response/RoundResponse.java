package com.gamehok.tournament.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RoundResponse {
    private Long id;
    private Integer roundNumber;
    private String name;
    private List<MatchResponse> matches;
}
