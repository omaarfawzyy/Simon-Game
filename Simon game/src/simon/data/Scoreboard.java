package simon.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scoreboard {
    private final Path filePath;
    private final List<ScoreEntry> entries;

    public Scoreboard(Path filePath) {
        this.filePath = filePath;
        this.entries = new ArrayList<>();
    }

    public void load() {
        entries.clear();
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(filePath);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split("\t");
                if (parts.length != 2) {
                    parts = trimmed.split(",");
                }

                if (parts.length != 2) {
                    continue;
                }

                String name = parts[0].trim();
                int score;
                try {
                    score = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException ex) {
                    continue;
                }

                entries.add(new ScoreEntry(name, score));
            }
            sortAndTrim();
        } catch (IOException ex) {
            // If loading fails, we keep scores in memory empty.
        }
    }

    public void save() {
        List<String> lines = new ArrayList<>();
        for (ScoreEntry entry : entries) {
            lines.add(entry.getName() + "\t" + entry.getScore());
        }

        try {
            Files.write(filePath, lines);
        } catch (IOException ex) {
            // If saving fails, ignore to avoid crashing UI.
        }
    }

    public void addScore(String name, int score) {
        if (name == null || name.trim().isEmpty()) {
            name = "Player";
        }
        entries.add(new ScoreEntry(name.trim(), score));
        sortAndTrim();
    }

    public List<ScoreEntry> getTopScores() {
        return Collections.unmodifiableList(entries);
    }

    private void sortAndTrim() {
        Collections.sort(entries);
        if (entries.size() > 10) {
            entries.subList(10, entries.size()).clear();
        }
    }
}
