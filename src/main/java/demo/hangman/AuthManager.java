package demo.hangman;

import java.io.*;
import java.util.*;

/**
 * AuthManager - Handles user registration, login, and score persistence.
 * All data is saved to plain text files on the local drive (File I/O requirement).
 */
public class AuthManager {

    // Files where user credentials and scores are saved
    private static final String USERS_FILE = "hangman_users.txt";
    private static final String SCORES_FILE = "hangman_scores.txt";

    /**
     * Registers a new user.
     * @return true if successful, false if username is already taken or fields are empty.
     */
    public static boolean register(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) return false;
        if (userExists(username)) return false;

        // Append new user to the users file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            writer.write(username + ":" + password);
            writer.newLine();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if username + password match a stored account.
     * @return true if credentials are correct.
     */
    public static boolean login(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2
                        && parts[0].equals(username)
                        && parts[1].equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            // File doesn't exist yet — no users registered
        }
        return false;
    }

    /** Checks if a username is already taken. */
    private static boolean userExists(String username) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length >= 1 && parts[0].equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            // File not found — no users yet
        }
        return false;
    }

    /**
     * Saves the player's score, wins, and losses to the scores file.
     * Overwrites that player's previous record.
     */
    public static void saveScore(String username, int score, int wins, int losses) {
        Map<String, String> scores = loadAllScores();
        scores.put(username, score + ":" + wins + ":" + losses);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORES_FILE))) {
            for (Map.Entry<String, String> entry : scores.entrySet()) {
                writer.write(entry.getKey() + "=" + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads the score data for a specific user.
     * @return int array: [score, wins, losses]
     */
    public static int[] loadScore(String username) {
        Map<String, String> scores = loadAllScores();
        if (scores.containsKey(username)) {
            String[] parts = scores.get(username).split(":");
            if (parts.length == 3) {
                return new int[]{
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])
                };
            }
        }
        return new int[]{0, 0, 0}; // Default: new player
    }

    /** Reads all score records from the scores file into a Map. */
    private static Map<String, String> loadAllScores() {
        Map<String, String> scores = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    scores.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            // File doesn't exist yet — return empty map
        }
        return scores;
    }
}
