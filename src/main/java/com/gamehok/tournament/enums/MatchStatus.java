package com.gamehok.tournament.enums;

public enum MatchStatus {
    PENDING,        // Waiting for participants to be assigned
    SCHEDULED,      // Participants assigned, awaiting play
    IN_PROGRESS,    // Match is being played
    COMPLETED,      // Winner decided
    BYE             // Only one participant; auto-advance
}
