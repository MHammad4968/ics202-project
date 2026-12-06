import java.io.File;
import java.util.NoSuchElementException;
import java.util.Scanner;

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
                String choice = scanner.nextLine().strip();
                switch (choice) {
                    case "1": // starts the game
                        startGame(scanner, leaderboard);
                        break; 
                    case "2": // leaderboard
                        leaderboard.displayLeaderboard();
                        break;

                    case"3": // exits
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
        } 
    }
    catch (NoSuchElementException e) {
        System.out.println("Input ended. Goodbye!"); // ctrl c
    } 
    finally {
        scanner.close(); // good practice
    }
    }

    private static void startGame(Scanner scanner, Leaderboard leaderboard) {
        System.out.print("Enter castle file> ");
        String filePath = scanner.nextLine().strip();
        System.out.print("Enter player name> ");
        String playerName = scanner.nextLine().strip();
        if (playerName.isEmpty()) {
            System.out.println("Player name cannot be empty.");
            return;
        }
        try {
            CastleGame game = new CastleGame(new File(filePath), playerName);
            playGame(scanner, game);
            if (game.isWon()) {
                leaderboard.addScore(
                    game.getPlayerName(), game.getScore());
            }
        } catch (InvalidCastleException e) { // checks for issues with the file 
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void playGame(Scanner scanner, CastleGame game) {
        while (!game.isWon() && !game.isLost()) {
            game.showStatus(); // shows all info
            showActionMenu(); // shows the 7 actions
            String choice = scanner.nextLine().strip();
            try { // case statements for the different actions, they each call a different game function
                switch (choice) {
                    case "1": // move
                        System.out.print("Move to> ");
                        game.move(scanner.nextLine().strip());
                        break;
                    case "2": // collect
                        System.out.print("Collect item ID> ");
                        game.collect(scanner.nextLine().strip());
                        break;
                    case "3": // use item
                        System.out.print("Use item ID> ");
                        String itemID = scanner.nextLine().strip();
                        System.out.print("Door to> ");
                        String roomName = scanner.nextLine().strip();
                        game.useItem(itemID, roomName);
                        break;
                    case "4": // undo
                        game.undo();
                        break;
                    case "5": // inventory
                        game.showInventory();
                        break;
                    case "6": // missions 
                        game.showMissions();
                        break;
                    case "7": // exit
                        System.out.println("Game abandoned.");
                        return;
                        // breaks exit the case but stay within the loop. return gets out completely since the game has been abandoned.
                    default: // reprompt user
                        System.out.println("Invalid choice. Enter a number from 1 to 7.");
                }
            } catch (InvalidActionException e) {
                System.out.println(e.getMessage());
            }
        }
        game.showResult(); // game won/lost check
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
