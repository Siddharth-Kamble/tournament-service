package com.gamehok.tournament.entity;

import com.gamehok.tournament.enums.MatchStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a single match in the bracket between two participants.
 * participant1 and participant2 are nullable — they get filled as rounds progress.
 * winner is set by the organizer after the match is played.
 * nextMatch links to the match in the next round where the winner will go.
 */
@Entity
@Table(name = "matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "round_id", nullable = false)
    private Round round;

    // Position within the round (1-based). Used to determine which slot in the next round.
    @Column(nullable = false)
    private Integer matchNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant1_id")
    private Participant participant1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant2_id")
    private Participant participant2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private Participant winner;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MatchStatus status = MatchStatus.PENDING;

    // Optional match details set by organiser
    private String venue;
    private LocalDateTime scheduledAt;
    private String scoreParticipant1;
    private String scoreParticipant2;
    private String notes;

    // Points to the match in the next round that the winner will occupy.
    // null for the Final match.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_match_id")
    private Match nextMatch;

    // Slot in the next match: 1 = participant1, 2 = participant2
    private Integer nextMatchSlot;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
