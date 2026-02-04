package simon.tests.integration;

import simon.core.GameLogic;
import simon.core.SequenceGenerator;
import simon.data.Scoreboard;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

class IntegrationGameFlowTest {
    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempFile("simon-flow", ".txt");
        temp.toFile().deleteOnExit();

        Scoreboard scoreboard = new Scoreboard(temp);
        GameLogic logic = new GameLogic(new SequenceGenerator(4, new Random(5)));

        List<Integer> seq = logic.startNewGame();
        logic.acceptInput(seq.get(0));
        assert logic.getScore() == 1 : "Score should be 1 after first round";

        scoreboard.addScore("TestPlayer", logic.getScore());
        scoreboard.save();

        Scoreboard loaded = new Scoreboard(temp);
        loaded.load();
        assert loaded.getTopScores().size() == 1 : "Expected 1 score saved";
        assert loaded.getTopScores().get(0).getScore() == 1 : "Saved score should be 1";

        System.out.println("IntegrationGameFlowTest passed.");
    }
}

class IntegrationScoreboardPersistenceTest {
    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempFile("simon-scores", ".txt");
        temp.toFile().deleteOnExit();

        Scoreboard board = new Scoreboard(temp);
        board.addScore("Ava", 4);
        board.addScore("Ben", 9);
        board.addScore("Cara", 6);
        board.save();

        Scoreboard loaded = new Scoreboard(temp);
        loaded.load();

        assert loaded.getTopScores().size() == 3 : "Expected 3 scores";
        assert loaded.getTopScores().get(0).getScore() == 9 : "Expected highest score first";
        assert loaded.getTopScores().get(1).getScore() == 6 : "Expected second score 6";

        System.out.println("IntegrationScoreboardPersistenceTest passed.");
    }
}
