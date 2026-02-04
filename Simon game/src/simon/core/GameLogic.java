package simon.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameLogic {
    public enum InputStatus {
        WRONG,
        CORRECT_INCOMPLETE,
        CORRECT_ROUND_COMPLETE
    }

    private final SequenceGenerator generator;
    private final List<Integer> sequence;
    private int progressIndex;
    private int score;

    public GameLogic(SequenceGenerator generator) {
        this.generator = generator;
        this.sequence = new ArrayList<>();
        this.progressIndex = 0;
        this.score = 0;
    }

    public List<Integer> startNewGame() {
        sequence.clear();
        progressIndex = 0;
        score = 0;
        generator.appendNext(sequence);
        return getSequenceCopy();
    }

    public List<Integer> nextRound() {
        progressIndex = 0;
        generator.appendNext(sequence);
        return getSequenceCopy();
    }

    public InputStatus acceptInput(int input) {
        if (sequence.isEmpty()) {
            return InputStatus.WRONG;
        }

        int expected = sequence.get(progressIndex);
        if (input != expected) {
            return InputStatus.WRONG;
        }

        progressIndex++;
        if (progressIndex >= sequence.size()) {
            score++;
            return InputStatus.CORRECT_ROUND_COMPLETE;
        }

        return InputStatus.CORRECT_INCOMPLETE;
    }

    public int getScore() {
        return score;
    }

    public List<Integer> getSequenceCopy() {
        return Collections.unmodifiableList(new ArrayList<>(sequence));
    }
}
