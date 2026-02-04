# Simon Game (Java Swing)

This version uses exactly five classes with a more organized package layout.

## Structure

- `src/simon/ui/SimonUI.java` (UI + entry point)
- `src/simon/core/GameLogic.java` (game rules)
- `src/simon/core/SequenceGenerator.java` (random pattern)
- `src/simon/data/Scoreboard.java` (top 10 scores + persistence)
- `src/simon/data/ScoreEntry.java` (score record)

## Build and Run

```bash
mkdir -p bin
javac -d bin src/simon/ui/*.java src/simon/core/*.java src/simon/data/*.java
java -cp bin simon.ui.SimonUI
```

## Tests (Plain Java)

```bash
javac -d bin src/simon/ui/*.java src/simon/core/*.java src/simon/data/*.java \
  src/simon/tests/unit/*.java src/simon/tests/integration/*.java
java -ea -cp bin simon.tests.unit.UnitSequenceGeneratorTest
java -ea -cp bin simon.tests.unit.UnitGameLogicTest
java -ea -cp bin simon.tests.integration.IntegrationGameFlowTest
java -ea -cp bin simon.tests.integration.IntegrationScoreboardPersistenceTest
```

## Manual Test Checklist

- Click **Start Game** and confirm a single button flashes.
- Repeat the pattern; score should increment to 1 and a longer sequence plays.
- Press an incorrect button; a name prompt should appear and the score should be saved.
- Confirm the top 10 list updates and persists after restarting the app.
