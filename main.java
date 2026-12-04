import java.io.File;
import java.util.Scanner;
public class main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Castle Game!");
        System.out.println("Do you want to: ");
        System.out.println("1. Start a new game");
        System.out.println("2. View the leaderboard");
        System.out.println("3. Exit");
        System.out.print("Please enter your choice (1, 2, or 3): ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume the newline character
        if (choice == 2) {
            Leaderboard leaderboard = new Leaderboard();
            leaderboard.displayLeaderboard();
            scanner.close();
        } else if (choice == 3) {
            System.out.println("Exiting the game. Goodbye!");
            scanner.close();
        } else if (choice != 1) {
            System.out.println("Invalid choice. Exiting the game.");
            scanner.close();
        }
        else {
            System.out.print("Enter your preferred player name: ");
            String playerName = scanner.nextLine();
            System.out.print("Enter the path to the castle file: ");
            String castleFilePath = scanner.nextLine();
            scanner.close();
            File castleFile = new File(castleFilePath);
            try {
                CastleGame game = new CastleGame(castleFile, playerName);
            } catch (InvalidCastleException e) {
                System.out.println("Error: " + e.getMessage());
            }

            for (int i = 0; i < 25; i++) {
                // im not sure how castlegame will function
            }
        }
        // Additional code to start the game can be added here

    }
}
