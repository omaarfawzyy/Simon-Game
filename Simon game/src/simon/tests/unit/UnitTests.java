package simon.tests.unit;

import simon.core.GameLogic;
import simon.core.SequenceGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class UnitSequenceGeneratorTest {
    public static void main(String[] args) {
        SequenceGenerator generator = new SequenceGenerator(4, new Random(123));
        List<Integer> sequence = new ArrayList<>();

        generator.appendNext(sequence);
        generator.appendNext(sequence);

        assert sequence.size() == 2 : "Expected sequence length 2";
        for (int value : sequence) {
            assert value >= 0 && value < 4 : "Value out of range: " + value;
        }

        System.out.println("UnitSequenceGeneratorTest passed.");
    }
}

class UnitGameLogicTest {
    public static void main(String[] args) {
        GameLogic logic = new GameLogic(new SequenceGenerator(4, new Random(7)));

        List<Integer> seq = logic.startNewGame();
        assert seq.size() == 1 : "Expected first round length 1";

        int first = seq.get(0);
        GameLogic.InputStatus status = logic.acceptInput(first);
        assert status == GameLogic.InputStatus.CORRECT_ROUND_COMPLETE : "Round should complete";
        assert logic.getScore() == 1 : "Score should be 1 after first round";

        System.out.println("UnitGameLogicTest passed.");
    }
}
