package com.sportradar.scoreboard;

import java.util.Objects;

public final class Match {

    private final String homeTeam;
    private final String awayTeam;
    private final int homeScore;
    private final int awayScore;
    private final int insertionOrder;

    public Match(String homeTeam, String awayTeam) {
        this(homeTeam, awayTeam, 0, 0, 0);
    }

    Match(String homeTeam, String awayTeam, int insertionOrder) {
        this(homeTeam, awayTeam, 0, 0, insertionOrder);
    }

    private Match(String homeTeam, String awayTeam, int homeScore, int awayScore, int insertionOrder) {
        if (homeTeam == null || homeTeam.isBlank()) {
            throw new IllegalArgumentException("Home team must not be null or empty");
        }
        if (awayTeam == null || awayTeam.isBlank()) {
            throw new IllegalArgumentException("Away team must not be null or empty");
        }
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.insertionOrder = insertionOrder;
    }

    public Match withUpdatedScore(int homeScore, int awayScore) {
        return new Match(this.homeTeam, this.awayTeam, homeScore, awayScore, this.insertionOrder);
    }

    public String homeTeam() {
        return homeTeam;
    }

    public String awayTeam() {
        return awayTeam;
    }

    public int homeScore() {
        return homeScore;
    }

    public int awayScore() {
        return awayScore;
    }

    public int totalScore() {
        return homeScore + awayScore;
    }

    int insertionOrder() {
        return insertionOrder;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Match match)) return false;
        return homeTeam.equals(match.homeTeam) && awayTeam.equals(match.awayTeam);
    }

    @Override
    public int hashCode() {
        return Objects.hash(homeTeam, awayTeam);
    }

    @Override
    public String toString() {
        return homeTeam + " " + homeScore + " - " + awayTeam + " " + awayScore;
    }
}
