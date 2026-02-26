package com.sportradar.scoreboard;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchTest {

    @Test
    void shouldCreateMatchWithInitialScoreOfZero() {
        Match match = new Match("Mexico", "Canada");

        assertThat(match.homeTeam()).isEqualTo("Mexico");
        assertThat(match.awayTeam()).isEqualTo("Canada");
        assertThat(match.homeScore()).isZero();
        assertThat(match.awayScore()).isZero();
    }

    @Test
    void shouldCalculateTotalScore() {
        Match match = new Match("Spain", "Brazil").withUpdatedScore(3, 2);

        assertThat(match.totalScore()).isEqualTo(5);
    }

    @Test
    void shouldReturnNewInstanceOnScoreUpdate() {
        Match original = new Match("Germany", "France");
        Match updated = original.withUpdatedScore(2, 1);

        assertThat(updated).isNotSameAs(original);
        assertThat(updated.homeScore()).isEqualTo(2);
        assertThat(updated.awayScore()).isEqualTo(1);
        assertThat(original.homeScore()).isZero();
        assertThat(original.awayScore()).isZero();
    }

    @Test
    void shouldFormatToString() {
        Match match = new Match("Uruguay", "Italy").withUpdatedScore(6, 6);

        assertThat(match).hasToString("Uruguay 6 - Italy 6");
    }

    @Test
    void shouldBeEqualByTeamPair() {
        Match a = new Match("Argentina", "Australia");
        Match b = new Match("Argentina", "Australia").withUpdatedScore(3, 1);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentTeams() {
        Match a = new Match("Mexico", "Canada");
        Match b = new Match("Spain", "Brazil");

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void shouldRejectNullHomeTeam() {
        assertThatThrownBy(() -> new Match(null, "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullAwayTeam() {
        assertThatThrownBy(() -> new Match("Mexico", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectEmptyHomeTeam() {
        assertThatThrownBy(() -> new Match("", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectEmptyAwayTeam() {
        assertThatThrownBy(() -> new Match("Mexico", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
