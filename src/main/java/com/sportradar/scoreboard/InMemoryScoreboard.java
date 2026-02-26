package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InMemoryScoreboard implements Scoreboard {

    private static final Comparator<Match> SUMMARY_ORDER = Comparator
            .comparingInt(Match::totalScore)
            .thenComparingInt(Match::insertionOrder)
            .reversed();

    private final List<Match> matches = new ArrayList<>();
    private int insertionCounter = 0;

    @Override
    public void startMatch(String homeTeam, String awayTeam) {
        if (homeTeam != null && homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
        Match match = new Match(homeTeam, awayTeam, ++insertionCounter);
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
        int index = findMatchIndex(homeTeam, awayTeam);
        matches.set(index, matches.get(index).withUpdatedScore(homeScore, awayScore));
    }

    @Override
    public void finishMatch(String homeTeam, String awayTeam) {
        int index = findMatchIndex(homeTeam, awayTeam);
        matches.remove(index);
    }

    @Override
    public List<Match> getSummary() {
        List<Match> sorted = new ArrayList<>(matches);
        sorted.sort(SUMMARY_ORDER);
        return Collections.unmodifiableList(sorted);
    }

    private int findMatchIndex(String homeTeam, String awayTeam) {
        int index = matches.indexOf(new Match(homeTeam, awayTeam));
        if (index == -1) {
            throw new IllegalArgumentException(
                    "No match in progress: " + homeTeam + " vs " + awayTeam);
        }
        return index;
    }
}
