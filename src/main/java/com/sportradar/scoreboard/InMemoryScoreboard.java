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
    public List<Match> getSummary() {
        return Collections.unmodifiableList(new ArrayList<>(matches));
    }
}
