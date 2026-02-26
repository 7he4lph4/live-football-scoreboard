package com.sportradar.scoreboard;

import java.util.List;

public interface Scoreboard {

    void startMatch(String homeTeam, String awayTeam);

    List<Match> getSummary();
}
