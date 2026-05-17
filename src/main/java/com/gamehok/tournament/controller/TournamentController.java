package com.gamehok.tournament.controller;

import com.gamehok.tournament.dto.request.CreateTournamentRequest;
import com.gamehok.tournament.dto.request.UpdateTournamentRequest;
import com.gamehok.tournament.dto.response.ApiResponse;
import com.gamehok.tournament.dto.response.TournamentResponse;
import com.gamehok.tournament.service.TournamentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tournaments")
@RequiredArgsConstructor
@Tag(name = "Tournament", description = "Create and manage tournaments")
public class TournamentController {

    private final TournamentService tournamentService;

    @PostMapping
    @Operation(summary = "Create a new tournament")
    public ResponseEntity<ApiResponse<TournamentResponse>> create(
            @Valid @RequestBody CreateTournamentRequest request) {
        TournamentResponse response = tournamentService.createTournament(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tournament created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tournament by ID")
    public ResponseEntity<ApiResponse<TournamentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(tournamentService.getTournament(id)));
    }

    @GetMapping
    @Operation(summary = "List all tournaments")
    public ResponseEntity<ApiResponse<List<TournamentResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(tournamentService.getAllTournaments()));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update tournament details or status")
    public ResponseEntity<ApiResponse<TournamentResponse>> update(
            @PathVariable Long id,
            @RequestBody UpdateTournamentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Tournament updated successfully",
                tournamentService.updateTournament(id, request)));
    }
}
