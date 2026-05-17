package com.gamehok.tournament.controller;

import com.gamehok.tournament.dto.request.RegisterPlayerRequest;
import com.gamehok.tournament.dto.response.ApiResponse;
import com.gamehok.tournament.dto.response.ParticipantResponse;
import com.gamehok.tournament.dto.response.PlayerResponse;
import com.gamehok.tournament.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Players", description = "Player registration and tournament enrollment")
public class PlayerController {

    private final PlayerService playerService;

    // ── Player CRUD ──────────────────────────────────────────────────────────

    @PostMapping("/api/v1/players")
    @Operation(summary = "Create / register a new player profile")
    public ResponseEntity<ApiResponse<PlayerResponse>> createPlayer(
            @Valid @RequestBody RegisterPlayerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Player created successfully", playerService.createPlayer(request)));
    }

    @GetMapping("/api/v1/players/{playerId}")
    @Operation(summary = "Get player by ID")
    public ResponseEntity<ApiResponse<PlayerResponse>> getPlayer(@PathVariable Long playerId) {
        return ResponseEntity.ok(ApiResponse.success(playerService.getPlayer(playerId)));
    }

    @GetMapping("/api/v1/players")
    @Operation(summary = "List all players")
    public ResponseEntity<ApiResponse<List<PlayerResponse>>> getAllPlayers() {
        return ResponseEntity.ok(ApiResponse.success(playerService.getAllPlayers()));
    }

    // ── Tournament Registration ───────────────────────────────────────────────

    @PostMapping("/api/v1/tournaments/{tournamentId}/register/player/{playerId}")
    @Operation(summary = "Register a solo player for a SOLO tournament")
    public ResponseEntity<ApiResponse<ParticipantResponse>> registerPlayer(
            @PathVariable Long tournamentId,
            @PathVariable Long playerId) {
        ParticipantResponse response = playerService.registerForTournament(tournamentId, playerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Player registered successfully", response));
    }
}
