package demo.hangman;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * LoginScreen - Displays the login and registration UI.
 * Users must log in before they can play.
 */
public class LoginScreen {

    private VBox root;

    public LoginScreen() {
        buildUI();
    }

    private void buildUI() {
        root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50, 60, 50, 60));
        root.setStyle("-fx-background-color: #1a1a2e;");

        // ── Title ──────────────────────────────────────────────────────────
        Label title = new Label("HANGMAN");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        title.setTextFill(Color.web("#e94560"));

        Label subtitle = new Label("Login to start playing");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#a8a8b3"));

        // ── Input fields ───────────────────────────────────────────────────
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);
        styleTextField(usernameField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);
        styleTextField(passwordField);

        // ── Message label (feedback to user) ──────────────────────────────
        Label messageLabel = new Label("");
        messageLabel.setFont(Font.font("Arial", 13));
        messageLabel.setWrapText(true);

        // ── Buttons ────────────────────────────────────────────────────────
        Button loginBtn = new Button("LOGIN");
        Button registerBtn = new Button("REGISTER");
        styleButton(loginBtn, "#e94560");
        styleButton(registerBtn, "#0f3460");

        HBox buttons = new HBox(12, loginBtn, registerBtn);
        buttons.setAlignment(Pos.CENTER);

        // Login action
        loginBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText().trim();

            if (AuthManager.login(user, pass)) {
                HangmanApp.setCurrentUser(user);
                HangmanApp.showGameScreen();
            } else {
                messageLabel.setText("Incorrect username or password.");
                messageLabel.setTextFill(Color.web("#ff6666"));
            }
        });

        // Register action
        registerBtn.setOnAction(e -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                messageLabel.setText("Username and password cannot be empty.");
                messageLabel.setTextFill(Color.web("#ff6666"));
            } else if (AuthManager.register(user, pass)) {
                messageLabel.setText("Registration successful! You can now login.");
                messageLabel.setTextFill(Color.web("#66ff66"));
            } else {
                messageLabel.setText("Username already taken. Choose another.");
                messageLabel.setTextFill(Color.web("#ff6666"));
            }
        });

        root.getChildren().addAll(title, subtitle, usernameField, passwordField, buttons, messageLabel);
    }

    private void styleTextField(TextField tf) {
        tf.setStyle(
            "-fx-background-color: #16213e;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #555577;" +
            "-fx-border-color: #0f3460;" +
            "-fx-border-radius: 5;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
    }

    private void styleButton(Button btn, String color) {
        btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 25;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        btn.setPrefWidth(135);
    }

    public VBox getView() {
        return root;
    }
}
