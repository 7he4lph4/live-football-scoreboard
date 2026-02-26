# Live Football World Cup Scoreboard

A simple in-memory library for tracking live football World Cup matches and their scores.

## Build & Test

```bash
mvn clean test
```

Requires Java 17+ and Maven 3.8+.

## API

```java
Scoreboard scoreboard = new InMemoryScoreboard();

scoreboard.startMatch("Mexico", "Canada");
scoreboard.updateScore("Mexico", "Canada", 0, 5);
List<Match> summary = scoreboard.getSummary();
scoreboard.finishMatch("Mexico", "Canada");
```

`getSummary()` returns matches ordered by total score (descending), with ties broken by most recently started first.

## Design Decisions

- **Interface + implementation** (`Scoreboard` / `InMemoryScoreboard`): separates contract from storage strategy, follows Dependency Inversion Principle
- **Immutable `Match`**: score updates return new instances via `withUpdatedScore()`, preventing accidental mutation
- **Package-private insertion tracking**: `insertionOrder` field and its accessor are package-private; not part of the public API
- **Defensive copies**: `getSummary()` returns an unmodifiable list so callers cannot corrupt internal state
- **Fail-fast validation**: null/blank team names, negative scores, duplicate matches, and self-play all throw `IllegalArgumentException` immediately

## Assumptions

- A match is uniquely identified by the home/away team pair
- A team cannot appear in more than one ongoing match simultaneously (not enforced, could be added)
- Team names are case-sensitive
- No concurrent access required (single-threaded usage)

## Tech Stack

- Java 17
- JUnit 5
- AssertJ
- Maven
