import java.util.Scanner;

public class GameMenu {

    private final Scanner scnr;
    private final CastleGame game;

    public GameMenu(CastleGame game, Scanner scnr) {
        this.game = game;
        this.scnr = scnr;
    }

    public void run() {
        while (game.isRunning()) {
            game.showStatus();
            System.out.println("Choose an action:");
            System.out.println("1. Move to a connected room");
            System.out.println("2. Collect an item in this room");
            System.out.println("3. Use an item to unlock a connected door");
            System.out.println("4. Undo the last successful action");
            System.out.println("5. View inventory");
            System.out.println("6. View mission progress");
            System.out.println("7. Quit this game");
            System.out.print("Choose an action> ");
            if (!scnr.hasNextLine()) {
                return;
            }
            String choice = scnr.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    System.out.print("Move to> ");
                    if (!scnr.hasNextLine()) {
                        return;
                    }
                    String destination = scnr.nextLine().trim();
                    game.move(destination);
                } else if (choice.equals("2")) {
                    System.out.print("Collect item ID> ");
                    if (!scnr.hasNextLine()) {
                        return;
                    }
                    String itemId = scnr.nextLine().trim();
                    game.collect(itemId);
                } else if (choice.equals("3")) {
                    System.out.print("Use item ID> ");
                    if (!scnr.hasNextLine()) {
                        return;
                    }
                    String itemId = scnr.nextLine().trim();

                    System.out.print("Door to> ");
                    if (!scnr.hasNextLine()) {
                        return;
                    }
                    String roomName = scnr.nextLine().trim();
                    game.useItem(itemId, roomName);
                } else if (choice.equals("4")) {
                    game.undo();
                } else if (choice.equals("5")) {
                    game.showInventory();
                } else if (choice.equals("6")) {
                    game.showMissions();
                } else if (choice.equals("7")) {
                    game.quit();
                } else {
                    System.out.println("Invalid choice. Please enter a number from 1 to 7.");
                }
            } catch (InvalidActionException e) {
                System.out.println(e.getMessage());
            }
        }

        game.showResult();
    }
}
