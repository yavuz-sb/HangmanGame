package demo.hangman;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.*;

/**
 * GameScreen - The main game screen.
 *
 * Responsibilities:
 *  - Draw the hangman figure on a Canvas (JavaFX graphics)
 *  - Show the word as blanks and reveal letters on correct guesses
 *  - Handle button click events for each letter A-Z
 *  - Track score, wins, and losses
 *  - Save/load data with AuthManager (file I/O)
 */
public class GameScreen {

    // ── UI Components ──────────────────────────────────────────────────────
    private BorderPane root;
    private Canvas hangmanCanvas;
    private GraphicsContext gc;

    private Label wordLabel;       // Shows the word with blanks: "_ A _ A _"
    private Label statusLabel;     // Win/lose message
    private Label scoreLabel;      // Score + wins + losses in the header
    private Label attemptsLabel;   // "Attempts left: 4"
    private GridPane letterGrid;   // A-Z buttons

    // ── Game State ─────────────────────────────────────────────────────────
    private String currentWord;        // The secret word (e.g. "JAVA")
    private char[] guessedWord;        // Player's progress (e.g. ['_','A','_','A'])
    private Set<Character> guessedLetters; // Letters already tried
    private int wrongGuesses;
    private static final int MAX_WRONG = 6; // 6 wrong guesses before game over

    // ── Persistent Score ───────────────────────────────────────────────────
    private int score;
    private int wins;
    private int losses;

    // ── Word Bank ──────────────────────────────────────────────────────────
    // Words related to programming topics covered in the course
    private static final String[] WORDS = {
        "JAVA", "CLASS", "OBJECT", "METHOD", "ARRAY",
        "LOOP", "STRING", "INTERFACE", "NUMBERS",
        "GAME", "APPLICATION", "VARIABLE", "FUNCTION", "COMPILER",
        "JAVAFX", "ANIMATION", "BUTTON", "LABEL",
        "SCENE", "STAGE", "EVENT", "HANDLER", "TIMELINE",
        "FILE", "READER", "WRITER", "STREAM", "EXCEPTION"
    };

    public GameScreen() {
        // Load this user's saved score from file
        String user = HangmanApp.getCurrentUser();
        int[] saved = AuthManager.loadScore(user);
        score   = saved[0];
        wins    = saved[1];
        losses  = saved[2];

        buildUI();
        startNewGame();
    }

    // ── UI Construction ────────────────────────────────────────────────────

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a2e;");

        root.setTop(buildHeader());
        root.setLeft(buildCanvasPanel());
        root.setCenter(buildCenterPanel());
    }

    /** Top bar: title, score, username, logout button. */
    private HBox buildHeader() {
        Label titleLabel = new Label("HANGMAN");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#e94560"));

        scoreLabel = new Label(scoreText());
        scoreLabel.setFont(Font.font("Arial", 13));
        scoreLabel.setTextFill(Color.web("#a8a8b3"));

        String username = HangmanApp.getCurrentUser();
        Label userLabel = new Label("Player: " + username);
        userLabel.setFont(Font.font("Arial", 13));
        userLabel.setTextFill(Color.web("#a8a8b3"));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: #0f3460;" +
            "-fx-text-fill: white;" +
            "-fx-cursor: hand;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 6 14;"
        );
        logoutBtn.setOnAction(e -> {
            // Save score before leaving
            AuthManager.saveScore(username, score, wins, losses);
            HangmanApp.setCurrentUser(null);
            HangmanApp.showLoginScreen();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(15, titleLabel, scoreLabel, spacer, userLabel, logoutBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #16213e;");
        return header;
    }

    /** Left panel: Canvas where the hangman is drawn. */
    private VBox buildCanvasPanel() {
        hangmanCanvas = new Canvas(260, 310);
        gc = hangmanCanvas.getGraphicsContext2D();

        VBox box = new VBox(hangmanCanvas);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20, 10, 20, 20));
        return box;
    }

    /** Center panel: attempts remaining, word display, letter grid, new game button. */
    private VBox buildCenterPanel() {
        attemptsLabel = new Label("Attempts left: " + (MAX_WRONG - wrongGuesses));
        attemptsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        attemptsLabel.setTextFill(Color.web("#e94560"));

        wordLabel = new Label();
        wordLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 30));
        wordLabel.setTextFill(Color.WHITE);

        statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(380);

        letterGrid = new GridPane();
        letterGrid.setHgap(6);
        letterGrid.setVgap(6);
        letterGrid.setAlignment(Pos.CENTER);

        Button newGameBtn = new Button("New Game");
        newGameBtn.setStyle(
            "-fx-background-color: #e94560;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 22;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        newGameBtn.setOnAction(e -> startNewGame());

        VBox center = new VBox(14, attemptsLabel, wordLabel, statusLabel, letterGrid, newGameBtn);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(20, 20, 20, 10));
        return center;
    }

    // ── Game Logic ─────────────────────────────────────────────────────────

    /** Resets everything and picks a new random word. */
    private void startNewGame() {
        Random random = new Random();
        currentWord    = WORDS[random.nextInt(WORDS.length)];
        guessedWord    = new char[currentWord.length()];
        Arrays.fill(guessedWord, '_');
        guessedLetters = new HashSet<>();
        wrongGuesses   = 0;

        statusLabel.setText("");
        updateWordDisplay();
        updateAttemptsLabel();
        drawHangman();
        buildLetterButtons();
    }

    /** Builds the 26 letter buttons (A-Z) in a grid. */
    private void buildLetterButtons() {
        letterGrid.getChildren().clear();

        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        int col = 0, row = 0;

        for (char c : alphabet.toCharArray()) {
            Button btn = new Button(String.valueOf(c));
            btn.setPrefSize(38, 38);
            btn.setStyle(
                "-fx-background-color: #0f3460;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            );

            final char letter = c;
            btn.setOnAction(e -> handleGuess(letter, btn));

            letterGrid.add(btn, col, row);
            col++;
            if (col == 9) { col = 0; row++; }
        }
    }

    /**
     * Called when the player clicks a letter button.
     * Checks if the letter is in the word; updates state and UI accordingly.
     */
    private void handleGuess(char letter, Button btn) {
        if (guessedLetters.contains(letter)) return;
        guessedLetters.add(letter);
        btn.setDisable(true);

        boolean correct = false;
        for (int i = 0; i < currentWord.length(); i++) {
            if (currentWord.charAt(i) == letter) {
                guessedWord[i] = letter;
                correct = true;
            }
        }

        if (correct) {
            // Green = correct guess
            btn.setStyle(
                "-fx-background-color: #006b00;" +
                "-fx-text-fill: #66ff66;" +
                "-fx-font-size: 13;" +
                "-fx-background-radius: 5;"
            );
        } else {
            // Red = wrong guess
            wrongGuesses++;
            btn.setStyle(
                "-fx-background-color: #6b0000;" +
                "-fx-text-fill: #ff6666;" +
                "-fx-font-size: 13;" +
                "-fx-background-radius: 5;"
            );
        }

        drawHangman();
        updateWordDisplay();
        updateAttemptsLabel();
        checkGameEnd();
    }

    /** Checks if the player has won or lost and updates the UI. */
    private void checkGameEnd() {
        String current = new String(guessedWord);

        if (current.equals(currentWord)) {
            // ── Win ──
            int earned = (MAX_WRONG - wrongGuesses) * 10;
            score += earned;
            wins++;
            statusLabel.setText("You won!  +" + earned + " points");
            statusLabel.setTextFill(Color.web("#66ff66"));
            updateScoreLabel();
            AuthManager.saveScore(HangmanApp.getCurrentUser(), score, wins, losses);
            disableAllLetters();

        } else if (wrongGuesses >= MAX_WRONG) {
            // ── Lose ──
            losses++;
            statusLabel.setText("Game Over!  The word was: " + currentWord);
            statusLabel.setTextFill(Color.web("#ff6666"));
            wordLabel.setText(currentWord); // Reveal the word
            updateScoreLabel();
            AuthManager.saveScore(HangmanApp.getCurrentUser(), score, wins, losses);
            disableAllLetters();
        }
    }

    /** Disables all letter buttons (used at end of game). */
    private void disableAllLetters() {
        for (Node node : letterGrid.getChildren()) {
            if (node instanceof Button) {
                node.setDisable(true);
            }
        }
    }

    // ── Display Updates ────────────────────────────────────────────────────

    private void updateWordDisplay() {
        StringBuilder sb = new StringBuilder();
        for (char c : guessedWord) {
            sb.append(c).append(' ');
        }
        wordLabel.setText(sb.toString().trim());
    }

    private void updateAttemptsLabel() {
        int left = MAX_WRONG - wrongGuesses;
        attemptsLabel.setText("Attempts left: " + left);

        if (left <= 1) {
            attemptsLabel.setTextFill(Color.RED);
        } else if (left <= 3) {
            attemptsLabel.setTextFill(Color.ORANGE);
        } else {
            attemptsLabel.setTextFill(Color.web("#e94560"));
        }
    }

    private void updateScoreLabel() {
        scoreLabel.setText(scoreText());
    }

    private String scoreText() {
        return "Score: " + score + "   Wins: " + wins + "   Losses: " + losses;
    }

    // ── Hangman Drawing ────────────────────────────────────────────────────

    /**
     * Draws the hangman figure on the canvas using GraphicsContext.
     * One body part is added for each wrong guess (max 6).
     */
    private void drawHangman() {
        gc.clearRect(0, 0, hangmanCanvas.getWidth(), hangmanCanvas.getHeight());

        // Gallows (always visible)
        gc.setStroke(Color.web("#a8a8b3"));
        gc.setLineWidth(3);
        gc.strokeLine(20, 290, 220, 290);  // base
        gc.strokeLine(60, 290, 60, 20);    // vertical pole
        gc.strokeLine(60, 20, 160, 20);    // horizontal beam
        gc.strokeLine(160, 20, 160, 65);   // rope

        // Body parts – revealed one by one with each wrong guess
        gc.setStroke(Color.web("#e94560"));
        gc.setLineWidth(2.5);

        if (wrongGuesses >= 1) {
            gc.strokeOval(135, 65, 50, 50);    // Head (circle)
        }
        if (wrongGuesses >= 2) {
            gc.strokeLine(160, 115, 160, 195); // Body
        }
        if (wrongGuesses >= 3) {
            gc.strokeLine(160, 135, 118, 168); // Left arm
        }
        if (wrongGuesses >= 4) {
            gc.strokeLine(160, 135, 202, 168); // Right arm
        }
        if (wrongGuesses >= 5) {
            gc.strokeLine(160, 195, 120, 240); // Left leg
        }
        if (wrongGuesses >= 6) {
            gc.strokeLine(160, 195, 200, 240); // Right leg
        }
    }

    public BorderPane getView() {return root;
    }
}
