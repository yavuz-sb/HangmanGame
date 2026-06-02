package demo.hangman;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * HangmanApp - Main entry point of the application.
 * Extends Application (JavaFX) and manages screen switching.
 */
public class HangmanApp extends Application {

    // The main window - kept static so other screens can switch scenes
    private static Stage primaryStage;

    // The currently logged-in user (null if no one is logged in)
    private static String currentUser = null;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Hangman Game");
        primaryStage.setResizable(false);
        showLoginScreen();
        primaryStage.show();
    }

    /** Shows the login/register screen. */
    public static void showLoginScreen() {
        LoginScreen loginScreen = new LoginScreen();
        Scene scene = new Scene(loginScreen.getView(), 480, 420);
        primaryStage.setScene(scene);
    }

    /** Shows the main game screen (called after successful login). */
    public static void showGameScreen() {
        GameScreen gameScreen = new GameScreen();
        Scene scene = new Scene(gameScreen.getView(), 720, 580);
        primaryStage.setScene(scene);
    }

    public static void setCurrentUser(String username) {
        currentUser = username;
    }

    public static String getCurrentUser() {
        return currentUser;
    }
}
