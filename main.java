import java.io.File;
import java.util.Scanner;
import java.util.NoSuchElementException;

public class main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Leaderboard leaderboard = new Leaderboard();
        
        try {
            while (true) {
            System.out.println("\n===== ESCAPE THE CASTLE =====");
            System.out.println("1. Start a new game");
            System.out.println("2. View leaderboard");
            System.out.println("3. Exit program");
            System.out.print("Choice> ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    startGame(scanner, leaderboard);
                    break;
                case "2":
                    leaderboard.displayLeaderboard();
                    break;

                case"3":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        } 
    }
    catch (NoSuchElementException e) {
        System.out.println("Input ended. Goodbye!");
    } 
    finally {
        scanner.close();
    }
    }

    private static void startGame(Scanner scanner, Leaderboard leaderboard) {
        System.out.print("Enter castle file> ");
        String filePath = scanner.nextLine().trim();
        System.out.print("Enter player name> ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            System.out.println("Player name cannot be empty.");
            return;
        }
        try {
            CastleGame game = new CastleGame(
                new File(filePath), playerName);
            playGame(scanner, game);
            if (game.isWon()) {
                leaderboard.addScore(
                    game.getPlayerName(), game.getScore());
            }
        } catch (InvalidCastleException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void playGame(Scanner scanner, CastleGame game) {
        while (!game.isWon() && !game.isLost()) {
            game.showStatus();
            showActionMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.print("Move to> ");
                        game.move(scanner.nextLine().trim());
                        break;
                    case "2":
                        System.out.print("Collect item ID> ");
                        game.collect(scanner.nextLine().trim());
                        break;
                    case "3":
                        System.out.print("Use item ID> ");
                        String itemID = scanner.nextLine().trim();
                        System.out.print("Door to> ");
                        String roomName = scanner.nextLine().trim();
                        game.useItem(itemID, roomName);
                        break;
                    case "4":
                        game.undo();
                        break;
                    case "5":
                        game.showInventory();
                        break;
                    case "6":
                        game.showMissions();
                        break;
                    case "7":
                        System.out.println("Game abandoned.");
                        return;
                    default:
                        System.out.println("Invalid choice. Enter a number from 1 to 7.");
                }
            } catch (InvalidActionException e) {
                System.out.println(e.getMessage());
            }
        }

        game.showResult();
    }

    private static void showActionMenu() {
        System.out.println("\nChoose an action:");
        System.out.println("1. Move to a connected room");
        System.out.println("2. Collect an item in this room");
        System.out.println("3. Use an item to unlock a connected door");
        System.out.println("4. Undo the last successful action");
        System.out.println("5. View inventory");
        System.out.println("6. View mission progress");
        System.out.println("7. Quit this game");
        System.out.print("Choice> ");
    }
    
}
