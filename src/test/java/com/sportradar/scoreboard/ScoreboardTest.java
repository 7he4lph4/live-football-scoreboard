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

    // -- Summary ordering --

    @Test
    void shouldOrderByTotalScoreDescending() {
        // Higher-scoring match started FIRST to ensure sort is by score, not insertion order
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.updateScore("Spain", "Brazil", 10, 2);
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 0, 5);

        List<Match> summary = scoreboard.getSummary();
        assertThat(summary.get(0).homeTeam()).isEqualTo("Spain");
        assertThat(summary.get(1).homeTeam()).isEqualTo("Mexico");
    }

    @Test
    void shouldOrderByMostRecentlyStartedWhenTotalScoreEqual() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 3, 2);
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.updateScore("Spain", "Brazil", 4, 1);

        List<Match> summary = scoreboard.getSummary();
        // Both total 5, but Spain/Brazil started later
        assertThat(summary.get(0).homeTeam()).isEqualTo("Spain");
        assertThat(summary.get(1).homeTeam()).isEqualTo("Mexico");
    }

    @Test
    void shouldReturnEmptySummaryForEmptyScoreboard() {
        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void shouldReturnUnmodifiableSummary() {
        scoreboard.startMatch("Mexico", "Canada");

        List<Match> summary = scoreboard.getSummary();
        assertThatThrownBy(() -> summary.add(new Match("Spain", "Brazil")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldMatchExampleFromRequirements() {
        // Start matches in specified order
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.startMatch("Germany", "France");
        scoreboard.startMatch("Uruguay", "Italy");
        scoreboard.startMatch("Argentina", "Australia");

        // Update scores as specified
        scoreboard.updateScore("Mexico", "Canada", 0, 5);
        scoreboard.updateScore("Spain", "Brazil", 10, 2);
        scoreboard.updateScore("Germany", "France", 2, 2);
        scoreboard.updateScore("Uruguay", "Italy", 6, 6);
        scoreboard.updateScore("Argentina", "Australia", 3, 1);

        List<Match> summary = scoreboard.getSummary();

        // Expected order:
        // 1. Uruguay 6 - Italy 6       (total 12)
        // 2. Spain 10 - Brazil 2        (total 12, started earlier)
        // 3. Mexico 0 - Canada 5        (total 5)
        // 4. Argentina 3 - Australia 1  (total 4)
        // 5. Germany 2 - France 2       (total 4, started earlier)
        assertThat(summary).hasSize(5);
        assertThat(summary.get(0)).hasToString("Uruguay 6 - Italy 6");
        assertThat(summary.get(1)).hasToString("Spain 10 - Brazil 2");
        assertThat(summary.get(2)).hasToString("Mexico 0 - Canada 5");
        assertThat(summary.get(3)).hasToString("Argentina 3 - Australia 1");
        assertThat(summary.get(4)).hasToString("Germany 2 - France 2");
    }

    // -- Edge cases --

    @Test
    void shouldRejectTeamPlayingAgainstItself() {
        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "Mexico"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectWhitespaceOnlyTeamNames() {
        assertThatThrownBy(() -> scoreboard.startMatch("   ", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldHandleLargeScores() {
        scoreboard.startMatch("Team A", "Team B");
        scoreboard.updateScore("Team A", "Team B", 999, 999);

        Match match = scoreboard.getSummary().get(0);
        assertThat(match.totalScore()).isEqualTo(1998);
    }

    @Test
    void shouldAllowNewMatchAfterFinishingPrevious() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 2, 1);
        scoreboard.finishMatch("Mexico", "Canada");

        scoreboard.startMatch("Mexico", "Canada");
        Match match = scoreboard.getSummary().get(0);
        assertThat(match.homeScore()).isZero();
        assertThat(match.awayScore()).isZero();
    }

    @Test
    void shouldReturnEmptySummaryAfterAllMatchesFinished() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.finishMatch("Mexico", "Canada");
        scoreboard.finishMatch("Spain", "Brazil");

        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void shouldHandleFullLifecycleOfMultipleMatches() {
        // Start several matches
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.startMatch("Germany", "France");

        // Update some scores
        scoreboard.updateScore("Mexico", "Canada", 1, 0);
        scoreboard.updateScore("Spain", "Brazil", 2, 2);

        // Finish one match
        scoreboard.finishMatch("Mexico", "Canada");

        // Start a new one
        scoreboard.startMatch("Uruguay", "Italy");
        scoreboard.updateScore("Uruguay", "Italy", 1, 1);

        List<Match> summary = scoreboard.getSummary();
        assertThat(summary).hasSize(3);
        // Spain/Brazil total 4, Uruguay/Italy total 2, Germany/France total 0
        assertThat(summary.get(0).homeTeam()).isEqualTo("Spain");
        assertThat(summary.get(1).homeTeam()).isEqualTo("Uruguay");
        assertThat(summary.get(2).homeTeam()).isEqualTo("Germany");
    }
}
