package simon.core;

import java.util.List;
import java.util.Random;

public class SequenceGenerator {
    private final Random random;
    private final int buttonCount;

    public SequenceGenerator(int buttonCount) {
        this(buttonCount, new Random());
    }

    public SequenceGenerator(int buttonCount, Random random) {
        this.buttonCount = buttonCount;
        this.random = random;
    }

    public void appendNext(List<Integer> sequence) {
        int next = random.nextInt(buttonCount);
        sequence.add(next);
    }
}
