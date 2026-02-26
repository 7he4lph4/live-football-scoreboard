package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoreboardTest {

    private Scoreboard scoreboard;

    @BeforeEach
    void setUp() {
        scoreboard = new InMemoryScoreboard();
    }

    @Test
    void shouldStartMatchWithZeroScore() {
        scoreboard.startMatch("Mexico", "Canada");

        List<Match> summary = scoreboard.getSummary();
        assertThat(summary).hasSize(1);
        assertThat(summary.get(0).homeTeam()).isEqualTo("Mexico");
        assertThat(summary.get(0).awayTeam()).isEqualTo("Canada");
        assertThat(summary.get(0).homeScore()).isZero();
        assertThat(summary.get(0).awayScore()).isZero();
    }

    @Test
    void shouldNotAllowDuplicateMatch() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNotAllowNullHomeTeam() {
        assertThatThrownBy(() -> scoreboard.startMatch(null, "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNotAllowNullAwayTeam() {
        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNotAllowEmptyHomeTeam() {
        assertThatThrownBy(() -> scoreboard.startMatch("", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNotAllowEmptyAwayTeam() {
        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -- Update score --

    @Test
    void shouldUpdateScore() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 0, 5);

        Match match = scoreboard.getSummary().get(0);
        assertThat(match.homeScore()).isZero();
        assertThat(match.awayScore()).isEqualTo(5);
    }

    @Test
    void shouldRejectUpdateForNonExistentMatch() {
        assertThatThrownBy(() -> scoreboard.updateScore("Mexico", "Canada", 1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNegativeHomeScore() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.updateScore("Mexico", "Canada", -1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNegativeAwayScore() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.updateScore("Mexico", "Canada", 0, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -- Finish match --

    @Test
    void shouldFinishMatch() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.finishMatch("Mexico", "Canada");

        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void shouldOnlyRemoveFinishedMatch() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.finishMatch("Mexico", "Canada");

        List<Match> summary = scoreboard.getSummary();
        assertThat(summary).hasSize(1);
        assertThat(summary.get(0).homeTeam()).isEqualTo("Spain");
    }

    @Test
    void shouldRejectFinishForNonExistentMatch() {
        assertThatThrownBy(() -> scoreboard.finishMatch("Mexico", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
