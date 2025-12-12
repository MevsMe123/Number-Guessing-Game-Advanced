import java.io.*;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class NumberGuessingGame {

    private final int min;
    private final int max;
    private int attempts;
    private final int secretNumber;

    // Analytics
    private final ArrayList<Integer> guessHistory = new ArrayList<>();
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Hint system
    private int hintTokens = 2;

    // Color Codes
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[36m";

    private static final Scanner SCANNER = new Scanner(System.in);

    private static final String SCORE_FILE = "highscore.txt";

    public NumberGuessingGame(int min, int max, int attempts) {
        this.min = min;
        this.max = max;
        this.attempts = attempts;
        this.secretNumber = min + (int) (Math.random() * (max - min + 1));
    }

    // Start Game
    public void run() {
        this.startTime = LocalDateTime.now();
        System.out.println(BLUE + "\n⏳ Game started at: " + startTime.toLocalTime() + RESET);
        System.out.println("--------------------------------------------------------");
        System.out.println("Guess a number between " + min + " and " + max + ".");
        System.out.println("You have " + attempts + " attempts.");
        System.out.println("--------------------------------------------------------");

        int currentAttempt = 1;
        int lowRange = min;
        int highRange = max;

        while (currentAttempt <= attempts) {

            int guess = getValidInput(YELLOW + "Enter guess (" + lowRange + " - " + highRange + "): " + RESET);
            guessHistory.add(guess);

            if (guess == secretNumber) {
                System.out.println(GREEN + "\n🎉 CORRECT! You found the number!" + RESET);
                this.endTime = LocalDateTime.now();
                printSummary(currentAttempt, true);
                updateHighScore(currentAttempt);
                return;
            }

            int diff = Math.abs(secretNumber - guess);

            if (diff == 1)
                System.out.println(GREEN + "🔥 Very Close! (off by 1)" + RESET);
            else if (diff <= 5)
                System.out.println(YELLOW + "🌡 Warm! (off by " + diff + ")" + RESET);
            else if (diff <= 10)
                System.out.println(RED + "❄ Cold! (off by " + diff + ")" + RESET);
            else if (guess > secretNumber)
                System.out.println(RED + "📈 Too High!" + RESET);
            else
                System.out.println(RED + "📉 Too Low!" + RESET);

            // Update range
            if (guess < secretNumber) lowRange = Math.max(lowRange, guess + 1);
            else highRange = Math.min(highRange, guess - 1);

            // Hint option
            if (hintTokens > 0) {
                System.out.print("Do you want a hint? (" + hintTokens + " left) yes/no: ");
                String choice = SCANNER.nextLine();
                if (choice.equalsIgnoreCase("yes")) {
                    showHint();
                    hintTokens--;
                }
            }

            System.out.println("Attempt " + currentAttempt + "/" + attempts);
            System.out.println("--------------------------------------------------------");

            currentAttempt++;
        }

        this.endTime = LocalDateTime.now();
        System.out.println(RED + "\n❌ You are out of attempts!" + RESET);
        printSummary(attempts, false);
    }

    // Valid Input
    private int getValidInput(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                int num = Integer.parseInt(SCANNER.nextLine());
                if (num >= min && num <= max) return num;
                System.out.println(RED + "Out of range!" + RESET);
            } catch (Exception e) {
                System.out.println(RED + "Invalid number!" + RESET);
            }
        }
    }

    // Hint System
    private void showHint() {
        System.out.println(BLUE + "\n🔹 HINT:" + RESET);
        System.out.println(secretNumber % 2 == 0 ? "The number is EVEN." : "The number is ODD.");
        System.out.println("It is near " + (secretNumber - 2) + " to " + (secretNumber + 2));
    }

    // Game Summary
    private void printSummary(int attemptsUsed, boolean success) {
        Duration duration = Duration.between(startTime, endTime);
        double accuracy = 1.0 - ((double) attemptsUsed / attempts);

        System.out.println("\n=================== GAME SUMMARY ===================");
        System.out.println("Started : " + startTime.toLocalTime());
        System.out.println("Ended   : " + endTime.toLocalTime());
        System.out.println("Time Taken: " + duration.getSeconds() + " seconds");
        System.out.println("Status : " + (success ? GREEN + "✔ SUCCESS" + RESET : RED + "❌ FAILED" + RESET));
        if (!success) {
            System.out.println("Correct Number: " + secretNumber);
        }

        System.out.print("Your Guesses: ");
        for (var g : guessHistory) System.out.print(g + "  ");
        System.out.println();

        // Analytics
        int minGuess = guessHistory.stream().min(Integer::compare).orElse(0);
        int maxGuess = guessHistory.stream().max(Integer::compare).orElse(0);
        double avgGuess = guessHistory.stream().mapToInt(i -> i).average().orElse(0);

        System.out.println("Lowest Guess: " + minGuess);
        System.out.println("Highest Guess: " + maxGuess);
        System.out.println("Average Guess: " + String.format("%.2f", avgGuess));

        System.out.println("Performance: " + NumberFormat.getPercentInstance().format(Math.max(accuracy, 0)));
        System.out.println("=====================================================\n");
    }

    // High Score System
    private void updateHighScore(int attemptUsed) {
        try {
            int best = readHighScore();
            if (attemptUsed < best || best == -1) {
                System.out.println(GREEN + "\n🏆 NEW HIGH SCORE!" + RESET);
                writeHighScore(attemptUsed);
            } else {
                System.out.println(YELLOW + "\nCurrent High Score: " + best + " attempts" + RESET);
            }
        } catch (Exception e) {
            System.out.println("Error with high score file.");
        }
    }

    private int readHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SCORE_FILE))) {
            return Integer.parseInt(reader.readLine());
        } catch (Exception e) {
            return -1;
        }
    }

    private void writeHighScore(int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE))) {
            writer.write(String.valueOf(score));
        } catch (IOException e) {
            System.out.println("Unable to save high score.");
        }
    }
}
