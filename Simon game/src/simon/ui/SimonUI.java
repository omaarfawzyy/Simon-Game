package simon.ui;

import simon.core.GameLogic;
import simon.core.SequenceGenerator;
import simon.data.ScoreEntry;
import simon.data.Scoreboard;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SimonUI extends JFrame {
    private static final int BUTTON_COUNT = 4;
    private static final int FLASH_DELAY_MS = 450;
    private static final int GAP_DELAY_MS = 200;

    private final GameLogic gameLogic;
    private final Scoreboard scoreboard;
    private final JButton[] buttons;
    private final Color[] baseColors;
    private final Color[] highlightColors;
    private final JLabel scoreLabel;
    private final JButton startButton;
    private final DefaultListModel<String> scoreListModel;

    private boolean acceptingInput;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Scoreboard scoreboard = new Scoreboard(Paths.get("scores.txt"));
            scoreboard.load();

            SimonUI ui = new SimonUI(scoreboard);
            ui.setVisible(true);
        });
    }

    public SimonUI(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
        this.gameLogic = new GameLogic(new SequenceGenerator(BUTTON_COUNT));
        this.buttons = new JButton[BUTTON_COUNT];
        this.baseColors = new Color[] {
                new Color(0x2ecc71),
                new Color(0xe74c3c),
                new Color(0xf1c40f),
                new Color(0x3498db)
        };
        this.highlightColors = new Color[] {
                baseColors[0].brighter(),
                baseColors[1].brighter(),
                baseColors[2].brighter(),
                baseColors[3].brighter()
        };
        this.scoreLabel = new JLabel("Score: 0", SwingConstants.LEFT);
        this.startButton = new JButton("Start Game");
        this.scoreListModel = new DefaultListModel<>();
        this.acceptingInput = false;

        setupFrame();
        setupControls();
        refreshScoreboard();
    }

    private void setupFrame() {
        setTitle("Simon Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        setMinimumSize(new Dimension(720, 520));

        JPanel topPanel = new JPanel(new BorderLayout(12, 12));
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        topPanel.add(scoreLabel, BorderLayout.WEST);
        topPanel.add(startButton, BorderLayout.EAST);
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        add(topPanel, BorderLayout.NORTH);

        JPanel gamePanel = new JPanel(new GridLayout(2, 2, 10, 10));
        gamePanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (int i = 0; i < BUTTON_COUNT; i++) {
            JButton button = new JButton();
            button.setBackground(baseColors[i]);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            button.setFocusPainted(false);
            final int index = i;
            button.addActionListener(event -> handleButtonPress(index));
            buttons[i] = button;
            gamePanel.add(button);
        }
        add(gamePanel, BorderLayout.CENTER);

        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 12));
        JLabel scoreTitle = new JLabel("Top 10 Scores");
        scoreTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        scorePanel.add(scoreTitle, BorderLayout.NORTH);

        JList<String> scoreList = new JList<>(scoreListModel);
        scorePanel.add(new JScrollPane(scoreList), BorderLayout.CENTER);
        scorePanel.setPreferredSize(new Dimension(220, 200));
        add(scorePanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    private void setupControls() {
        setButtonsEnabled(false);
        startButton.addActionListener(this::handleStart);
    }

    private void handleStart(ActionEvent event) {
        startNewGame();
    }

    private void startNewGame() {
        acceptingInput = false;
        setButtonsEnabled(false);
        scoreLabel.setText("Score: 0");
        List<Integer> sequence = gameLogic.startNewGame();
        playSequence(sequence);
    }

    private void playSequence(List<Integer> sequence) {
        acceptingInput = false;
        setButtonsEnabled(false);

        final int[] index = {0};
        final boolean[] lit = {false};

        Timer timer = new Timer(FLASH_DELAY_MS, null);
        timer.setInitialDelay(GAP_DELAY_MS);
        timer.addActionListener(e -> {
            if (index[0] >= sequence.size() && !lit[0]) {
                timer.stop();
                acceptingInput = true;
                setButtonsEnabled(true);
                return;
            }

            int buttonIndex = sequence.get(index[0]);
            if (!lit[0]) {
                lightButton(buttonIndex, true);
                lit[0] = true;
            } else {
                lightButton(buttonIndex, false);
                lit[0] = false;
                index[0]++;
            }
        });
        timer.start();
    }

    private void handleButtonPress(int index) {
        if (!acceptingInput) {
            return;
        }

        flashUserPress(index);

        GameLogic.InputStatus status = gameLogic.acceptInput(index);
        if (status == GameLogic.InputStatus.WRONG) {
            handleGameOver();
            return;
        }

        if (status == GameLogic.InputStatus.CORRECT_ROUND_COMPLETE) {
            scoreLabel.setText("Score: " + gameLogic.getScore());
            acceptingInput = false;
            setButtonsEnabled(false);

            Timer delay = new Timer(700, e -> {
                ((Timer) e.getSource()).stop();
                List<Integer> sequence = gameLogic.nextRound();
                playSequence(sequence);
            });
            delay.setRepeats(false);
            delay.start();
        }
    }

    private void flashUserPress(int index) {
        lightButton(index, true);
        Timer timer = new Timer(180, e -> {
            lightButton(index, false);
            ((Timer) e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void handleGameOver() {
        acceptingInput = false;
        setButtonsEnabled(false);

        int finalScore = gameLogic.getScore();
        String name = JOptionPane.showInputDialog(this, "Game Over! Enter your name:");
        scoreboard.addScore(name, finalScore);
        scoreboard.save();
        refreshScoreboard();

        JOptionPane.showMessageDialog(this,
                "Final Score: " + finalScore + "\nTop 10 scores updated.");
    }

    private void lightButton(int index, boolean on) {
        buttons[index].setBackground(on ? highlightColors[index] : baseColors[index]);
        if (on) {
            playToneForButton(index);
        }
    }

    private void playToneForButton(int index) {
        // Simple built-in beep to satisfy sound requirement without extra assets.
        Toolkit.getDefaultToolkit().beep();
    }

    private void setButtonsEnabled(boolean enabled) {
        for (JButton button : buttons) {
            button.setEnabled(enabled);
        }
    }

    private void refreshScoreboard() {
        scoreListModel.clear();
        int rank = 1;
        for (ScoreEntry entry : scoreboard.getTopScores()) {
            scoreListModel.addElement(rank + ". " + entry.toString());
            rank++;
        }

        if (scoreListModel.isEmpty()) {
            scoreListModel.addElement("No scores yet.");
        }
    }
}
