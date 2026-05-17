package com.gamehok.tournament.controller;

import com.gamehok.tournament.dto.request.UpdateMatchRequest;
import com.gamehok.tournament.dto.request.UpdateMatchWinnerRequest;
import com.gamehok.tournament.dto.response.*;
import com.gamehok.tournament.service.BracketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tournaments/{tournamentId}")
@RequiredArgsConstructor
@Tag(name = "Bracket & Matches", description = "Bracket generation, match management and winner progression")
public class BracketController {

    private final BracketService bracketService;

    // ── Bracket ───────────────────────────────────────────────────────────────

    @PostMapping("/bracket/generate")
    @Operation(summary = "Generate the bracket (organizer action; can only be done once)")
    public ResponseEntity<ApiResponse<BracketResponse>> generateBracket(@PathVariable Long tournamentId) {
        BracketResponse response = bracketService.generateBracket(tournamentId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bracket generated successfully", response));
    }

    @GetMapping("/bracket")
    @Operation(summary = "Get the full bracket for the tournament")
    public ResponseEntity<ApiResponse<BracketResponse>> getBracket(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(ApiResponse.success(bracketService.getBracket(tournamentId)));
    }

    // ── Standings ─────────────────────────────────────────────────────────────

    @GetMapping("/standings")
    @Operation(summary = "Get current tournament standings based on bracket progress")
    public ResponseEntity<ApiResponse<StandingsResponse>> getStandings(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(ApiResponse.success(bracketService.getStandings(tournamentId)));
    }
}
