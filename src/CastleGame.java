import Lab04.Stack;
import Lab04.StackAsList;
public class CastleGame {

    private enum ActionType {
        MOVE, COLLECT, UNLOCK
    }

    private static class GameAction {
        private final ActionType type;
        private final Room previousRoom;
        private final Item item;
        private final Door door;
        private final int previousMissionIndex;

        private GameAction(ActionType type, Room previousRoom, Item item,
                           Door door, int previousMissionIndex) {
            this.type = type;
            this.previousRoom = previousRoom;
            this.item = item;
            this.door = door;
            this.previousMissionIndex = previousMissionIndex;
        }
    }

    private final CastleData castle;
    private final String playerName;
    private Room currentRoom;
    private int movesRemaining;
    private int activeMissionIndex;
    private final Stack<GameAction> history = new StackAsList<>();
    private boolean quit = false;

    public CastleGame(CastleData castle, String playerName) {
        this.castle = castle;
        this.playerName = playerName;
        currentRoom = castle.getStartRoom();
        movesRemaining = castle.getMoveBudget();
        activeMissionIndex = 0;
    }

    public void move(String roomName) throws InvalidActionException {
        requireRunning();
        roomName = requireText(roomName, "a room name");

        if (currentRoom.getName().equalsIgnoreCase(roomName)) {
            throw new InvalidActionException("You are already in " + currentRoom.getName() + ".");
        }

        Door door = currentRoom.findDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException(roomName + " is not connected to "
                    + currentRoom.getName() + ".");
        }
        if (door.isLocked()) {
            throw new InvalidActionException("The door to " + door.getOtherRoom(currentRoom).getName()
                    + " is locked. It needs item " + door.getRequiredItemId() + ".");
        }

        Room destination = door.getOtherRoom(currentRoom);
        Mission activeMission = getActiveMission();
        boolean completesReachMission = activeMission != null
                && activeMission.getType() == Mission.Type.REACH
                && destination.getName().equals(activeMission.getTarget());
        if (destination == castle.getExitRoom()
                && (activeMissionIndex != castle.getMissionCount() - 1 || !completesReachMission)) {
            throw new InvalidActionException("You cannot enter " + destination.getName()
                    + " yet. Complete the earlier missions first. Current mission: "
                    + describeMission(activeMission) + ".");
        }
        GameAction gameAction = new GameAction(ActionType.MOVE, currentRoom, null, null, activeMissionIndex);
        history.push(gameAction);
        currentRoom = destination;
        movesRemaining--;
        if (completesReachMission) {
            activeMissionIndex++;
        }
    }

    public void collect(String itemId) throws InvalidActionException {
        requireRunning();
        itemId = requireText(itemId, "an item ID");

        Item item = castle.findItem(itemId);
        if (item == null || item.getRoom() != currentRoom) {
            throw new InvalidActionException("There is no item " + itemId + " in "
                    + currentRoom.getName() + ".");
        }

        int collectionMissionIndex = castle.getCollectionMissionIndex(item.getId());
        if (collectionMissionIndex != -1 && collectionMissionIndex != activeMissionIndex) {
            throw new InvalidActionException("You cannot collect " + item.getName() + " ("
                    + item.getId() + ") yet. Current mission: "
                    + describeMission(getActiveMission()) + ".");
        }
        GameAction gameAction = new GameAction(ActionType.COLLECT, currentRoom, item, null, activeMissionIndex);
        history.push(gameAction);
        item.markCarried();
        movesRemaining--;
        if (collectionMissionIndex == activeMissionIndex) {
            activeMissionIndex++;
        }
    }

    public void useItem(String itemId, String roomName) throws InvalidActionException {
        requireRunning();
        itemId = requireText(itemId, "an item ID");
        roomName = requireText(roomName, "a room name");

        Item item = castle.findItem(itemId);
        if (item == null || !item.isCarried()) {
            throw new InvalidActionException("You do not have item " + itemId + ".");
        }

        Door door = currentRoom.findDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException(roomName + " is not connected to "
                    + currentRoom.getName() + ".");
        }

        String otherRoom = door.getOtherRoom(currentRoom).getName();
        if (!door.isLocked()) {
            throw new InvalidActionException("The door to " + otherRoom + " is already unlocked.");
        }

        if (!item.getId().equals(door.getRequiredItemId())) {
            throw new InvalidActionException(item.getName() + " (" + item.getId()
                    + ") does not open the door to " + otherRoom + ".");
        }

        GameAction gameAction = new GameAction(ActionType.UNLOCK, currentRoom, item, door, activeMissionIndex);
        history.push(gameAction);

        door.unlock();
        item.markConsumed();
        movesRemaining--;
    }

    public void undo() throws InvalidActionException {
        requireRunning();
        if (history.isEmpty()) {
            throw new InvalidActionException("Nothing to undo.");
        }
        GameAction gameAction = history.pop();
        if (gameAction.type == ActionType.COLLECT) {
            gameAction.item.placeIn(gameAction.previousRoom);
        } else if (gameAction.type == ActionType.MOVE) {
            currentRoom = gameAction.previousRoom;
        } else if (gameAction.type == ActionType.UNLOCK) {
            gameAction.door.relock();
            gameAction.item.markCarried();
        }
        activeMissionIndex = gameAction.previousMissionIndex;
        movesRemaining--;
    }

    public void quit() throws InvalidActionException {
        requireRunning();

        quit = true;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public int getMovesRemaining() {
        return movesRemaining;
    }

    public int getActiveMissionIndex() {
        return activeMissionIndex;
    }

    public Mission getActiveMission() {
        if (activeMissionIndex == castle.getMissionCount()) {
            return null;
        }
        return castle.getMission(activeMissionIndex);
    }

    public int getActionsUsed() {
        return castle.getMoveBudget() - movesRemaining;
    }

    public int getScore() {
        if (!isWon()) {
            return 0;
        }

        int score = movesRemaining;

        Item[] items = castle.getItems();

        for (int i = 0; i < items.length; i++) {
            Item item = items[i];

            if (item.isCoin() && item.isCarried()) {
                score += 10;
            }
        }

        return score;
    }

    public boolean isWon() {
        return currentRoom == castle.getExitRoom()
                && activeMissionIndex == castle.getMissionCount();
    }

    public boolean isLost() {
        return movesRemaining == 0 && !isWon();
    }

    public boolean isRunning() {
        return !isWon() && !isLost() && !quit;
    }

    public void showInventory() {
        Item[] items = castle.getItems();
        StringBuilder inventory = new StringBuilder();

        for (int i = 0; i < items.length; i++) {
            Item item = items[i];
            if (item.isCarried()) {
                if (inventory.length() > 0) {
                    inventory.append(", ");
                }
                inventory.append(item.getId()).append(" - ").append(item.getName());
            }
        }

        if (inventory.length() == 0) {
            System.out.println("Inventory: empty");
        } else {
            System.out.println("Inventory: " + inventory);
        }
    }

    public void showMissions() {
        System.out.println("Mission progress:");

        for (int i = 0; i < castle.getMissionCount(); i++) {
            String status;
            if (i < activeMissionIndex) {
                status = "completed";
            } else if (i == activeMissionIndex) {
                status = "active";
            } else {
                status = "pending";
            }

            System.out.println("  " + (i + 1) + ". "
                    + describeMission(castle.getMission(i)) + " [" + status + "]");
        }
    }

    public void showStatus() {
        System.out.println();
        System.out.println("Location: " + currentRoom.getName());
        System.out.println("Moves remaining: " + movesRemaining);
        showInventory();
        System.out.println("Current mission: " + describeMission(getActiveMission()));

        System.out.println("Connected rooms:");
        Door[] doors = currentRoom.getDoors();
        for (int i = 0; i < doors.length; i++) {
            Door door = doors[i];
            String roomName = door.getOtherRoom(currentRoom).getName();
            if (door.isLocked()) {
                roomName += " [LOCKED]";
            }
            System.out.println("  - " + roomName);
        }

        System.out.println("Items in this room:");
        Item[] items = castle.getItems();
        boolean found = false;
        for (int i = 0; i < items.length; i++) {
            Item item = items[i];
            if (item.getRoom() == currentRoom) {
                System.out.println("  - " + item.getId() + " - " + item.getName());
                found = true;
            }
        }
        if (!found) {
            System.out.println("  none");
        }
    }

    public void showResult() {
        if (isWon()) {
            System.out.println("Congratulations! You escaped the castle.");
            System.out.println("Missions completed: " + activeMissionIndex
                    + "/" + castle.getMissionCount());
            System.out.println("Actions used: " + getActionsUsed());
            System.out.println("Moves remaining: " + movesRemaining);
            System.out.println("Score: " + getScore());
        } else if (isLost()) {
            System.out.println("You ran out of moves in " + currentRoom.getName() + ". Game over.");
            System.out.println("Missions completed: " + activeMissionIndex
                    + "/" + castle.getMissionCount());
        } else if (quit) {
            System.out.println("You quit the game.");
        }
    }

    private String describeMission(Mission mission) {
        if (mission == null) {
            return "none";
        }
        if (mission.getType() == Mission.Type.COLLECT) {
            Item item = castle.findItem(mission.getTarget());
            return "Collect " + item.getName() + " (" + item.getId() + ")";
        }
        return "Reach " + mission.getTarget();
    }

    private static String requireText(String value, String what) throws InvalidActionException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidActionException("Please enter " + what + ".");
        }
        return value.trim();
    }

    private void requireRunning() throws InvalidActionException {
        if (!isRunning()) {
            throw new InvalidActionException("The game has already ended.");
        }
    }

}
