import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {

        String again;

        do {
            showMenu();
            System.out.print("\nPlay Again? (yes/no): ");
            again = SCANNER.nextLine();

        } while (again.equalsIgnoreCase("yes"));

        System.out.println("\n🎉 Thank you for playing! Goodbye!");
    }

    public static void showMenu() {
        System.out.println("\n==================================================");
        System.out.println("        ADVANCED NUMBER GUESSING GAME             ");
        System.out.println("==================================================");
        System.out.println("Today: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy HH:mm")));
        System.out.println("--------------------------------------------------");
        System.out.println("1. Simple Level   (75 - 100) — 7 attempts");
        System.out.println("2. Medium Level   (50 - 100) — 5 attempts");
        System.out.println("3. Hard Level     (1 - 100)  — 4 attempts");
        System.out.println("4. Extreme Level  (1 - 500)  — 7 attempts");
        System.out.println("==================================================");
        System.out.print("Choose an option (1–4): ");

        String option = SCANNER.nextLine();

        switch (option) {
            case "1" -> new NumberGuessingGame(75, 100, 7).run();
            case "2" -> new NumberGuessingGame(50, 100, 5).run();
            case "3" -> new NumberGuessingGame(1, 100, 4).run();
            case "4" -> new NumberGuessingGame(1, 500, 7).run();
            default -> System.out.println("Invalid option!");
        }
    }
}
