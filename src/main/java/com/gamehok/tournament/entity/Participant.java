package com.gamehok.tournament.entity;

import com.gamehok.tournament.enums.ParticipantType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a registered participant in a tournament.
 * A participant is either a solo Player or a Team, determined by the tournament format.
 * Seed is assigned when the bracket is generated.
 */
@Entity
@Table(name = "participants",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"tournament_id", "player_id"}),
                @UniqueConstraint(columnNames = {"tournament_id", "team_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantType type;

    // For SOLO tournaments
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    // For TEAM tournaments
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    // Seed assigned at bracket generation (1-based)
    private Integer seed;

    @CreationTimestamp
    private LocalDateTime registeredAt;

    /**
     * Convenience display name for the participant.
     */
    @Transient
    public String getDisplayName() {
        if (type == ParticipantType.PLAYER && player != null) {
            return player.getDisplayName() != null ? player.getDisplayName() : player.getUsername();
        } else if (type == ParticipantType.TEAM && team != null) {
            return team.getName();
        }
        return "Unknown";
    }
}
