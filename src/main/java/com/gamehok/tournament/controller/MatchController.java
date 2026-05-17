package com.gamehok.tournament.controller;

import com.gamehok.tournament.dto.request.UpdateMatchRequest;
import com.gamehok.tournament.dto.request.UpdateMatchWinnerRequest;
import com.gamehok.tournament.dto.response.ApiResponse;
import com.gamehok.tournament.dto.response.MatchResponse;
import com.gamehok.tournament.service.BracketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
@Tag(name = "Bracket & Matches", description = "Bracket generation, match management and winner progression")
public class MatchController {

    private final BracketService bracketService;

    @GetMapping("/{matchId}")
    @Operation(summary = "Get match details by ID")
    public ResponseEntity<ApiResponse<MatchResponse>> getMatch(@PathVariable Long matchId) {
        return ResponseEntity.ok(ApiResponse.success(bracketService.getMatch(matchId)));
    }

    @PatchMapping("/{matchId}")
    @Operation(summary = "Update match details (venue, schedule, scores, notes)")
    public ResponseEntity<ApiResponse<MatchResponse>> updateMatchDetails(
            @PathVariable Long matchId,
            @RequestBody UpdateMatchRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Match updated successfully",
                bracketService.updateMatchDetails(matchId, request)));
    }

    @PatchMapping("/{matchId}/winner")
    @Operation(summary = "Set match winner — advances winner to the next round automatically")
    public ResponseEntity<ApiResponse<MatchResponse>> updateMatchWinner(
            @PathVariable Long matchId,
            @Valid @RequestBody UpdateMatchWinnerRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Winner set and bracket advanced",
                bracketService.updateMatchWinner(matchId, request)));
    }
}
