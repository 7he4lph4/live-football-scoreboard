package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryScoreboard implements Scoreboard {

    private final List<Match> matches = new ArrayList<>();

    @Override
    public void startMatch(String homeTeam, String awayTeam) {
        Match match = new Match(homeTeam, awayTeam);
        if (matches.contains(match)) {
            throw new IllegalArgumentException(
                    "Match already in progress: " + homeTeam + " vs " + awayTeam);
        }
        matches.add(match);
    }

    @Override
    public void updateScore(String homeTeam, String awayTeam, int homeScore, int awayScore) {
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Scores must not be negative");
        }
        int index = matches.indexOf(new Match(homeTeam, awayTeam));
        if (index == -1) {
            throw new IllegalArgumentException(
                    "No match in progress: " + homeTeam + " vs " + awayTeam);
        }
        matches.set(index, matches.get(index).withUpdatedScore(homeScore, awayScore));
    }

    @Override
    public void finishMatch(String homeTeam, String awayTeam) {
        Match match = new Match(homeTeam, awayTeam);
        if (!matches.remove(match)) {
            throw new IllegalArgumentException(
                    "No match in progress: " + homeTeam + " vs " + awayTeam);
        }
    }

    @Override
    public List<Match> getSummary() {
        return Collections.unmodifiableList(new ArrayList<>(matches));
    }
}
