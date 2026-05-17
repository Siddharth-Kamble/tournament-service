package com.gamehok.tournament.controller;

import com.gamehok.tournament.dto.request.CreateTeamRequest;
import com.gamehok.tournament.dto.response.ApiResponse;
import com.gamehok.tournament.dto.response.ParticipantResponse;
import com.gamehok.tournament.dto.response.TeamResponse;
import com.gamehok.tournament.service.TeamService;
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
@Tag(name = "Teams", description = "Team management and tournament enrollment")
public class TeamController {

    private final TeamService teamService;

    // ── Team CRUD ─────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/teams")
    @Operation(summary = "Create a new team")
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(
            @Valid @RequestBody CreateTeamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Team created successfully", teamService.createTeam(request)));
    }

    @GetMapping("/api/v1/teams/{teamId}")
    @Operation(summary = "Get team by ID (includes members)")
    public ResponseEntity<ApiResponse<TeamResponse>> getTeam(@PathVariable Long teamId) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeam(teamId)));
    }

    @GetMapping("/api/v1/teams")
    @Operation(summary = "List all teams")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getAllTeams() {
        return ResponseEntity.ok(ApiResponse.success(teamService.getAllTeams()));
    }

    @PostMapping("/api/v1/teams/{teamId}/members/{playerId}")
    @Operation(summary = "Add a player to a team")
    public ResponseEntity<ApiResponse<TeamResponse>> addMember(
            @PathVariable Long teamId,
            @PathVariable Long playerId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Player added to team successfully",
                teamService.addMember(teamId, playerId)));
    }

    // ── Tournament Registration ───────────────────────────────────────────────

    @PostMapping("/api/v1/tournaments/{tournamentId}/register/team/{teamId}")
    @Operation(summary = "Register a team for a TEAM tournament")
    public ResponseEntity<ApiResponse<ParticipantResponse>> registerTeam(
            @PathVariable Long tournamentId,
            @PathVariable Long teamId) {
        ParticipantResponse response = teamService.registerForTournament(tournamentId, teamId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Team registered successfully", response));
    }
}
