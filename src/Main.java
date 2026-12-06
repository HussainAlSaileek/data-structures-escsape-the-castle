import java.io.File;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Leaderboard leaderboard = new Leaderboard();

        try (Scanner scnr = new Scanner(System.in)) {
            while (true) {
                System.out.println();
                System.out.println("===== ESCAPE THE CASTLE =====");
                System.out.println("1. Start a new game");
                System.out.println("2. View leaderboard");
                System.out.println("3. Exit program");
                System.out.print("Choice> ");
                if (!scnr.hasNextLine()) {
                    return;
                }
                String choice = scnr.nextLine().trim();

                if (choice.equals("1")) {
                    System.out.print("Enter castle file> ");
                    if (!scnr.hasNextLine()) {
                        return;
                    }
                    File file = new File(scnr.nextLine().trim());

                    CastleData castle;
                    try {
                        castle = CastleLoader.load(file);
                    } catch (InvalidCastleFileException e) {
                        System.out.println("Could not load castle: " + e.getMessage());
                        continue;
                    }
                    System.out.println("Castle loaded successfully: " + castle.getRoomCount()
                            + " rooms, " + castle.getItemCount() + " items, "
                            + castle.getMissionCount() + " missions.");

                    String playerName = "";
                    while (playerName.isEmpty()) {
                        System.out.print("Enter player name> ");
                        if (!scnr.hasNextLine()) {
                            return;
                        }
                        playerName = scnr.nextLine().trim();
                        if (playerName.isEmpty()) {
                            System.out.println("Player name cannot be empty.");
                        }
                    }

                    CastleGame game = new CastleGame(castle, playerName);
                    GameMenu menu = new GameMenu(game, scnr);
                    menu.run();

                    if (game.isWon()) {
                        leaderboard.addScore(game.getPlayerName(), game.getScore());
                    } else if (game.isRunning()) {
                        return; // The menu reached the end of the input.
                    }
                } else if (choice.equals("2")) {
                    leaderboard.displayLeaderboard();
                } else if (choice.equals("3")) {
                    return;
                } else {
                    System.out.println("Invalid choice. Please enter a number from 1 to 3.");
                }
            }
        }
    }
}
