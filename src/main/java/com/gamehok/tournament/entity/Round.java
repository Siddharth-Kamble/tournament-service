package com.gamehok.tournament.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one round in the bracket (e.g. Round of 16, Quarterfinals, Semifinals, Final).
 */
@Entity
@Table(name = "rounds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Round {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    // 1 = first round, 2 = second, ... last = Final
    @Column(nullable = false)
    private Integer roundNumber;

    // Human-readable label, e.g. "Round of 16", "Quarterfinals", "Final"
    private String name;

    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Match> matches = new ArrayList<>();
}
