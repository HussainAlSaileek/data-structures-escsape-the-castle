import Lab04.Stack;
import Lab04.StackAsList;
//FIXME: Uncomment after finishing CastleData Room, Door, & Item classes
/*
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

        if (currentRoom.getName().equals(roomName)) {
            throw new InvalidActionException("You're already in " + roomName);
        }

        Door door = currentRoom.findDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException("No direct connection to " + roomName);
        }
        if (door.isLocked()) {
            throw new InvalidActionException("Door to " + roomName + " is locked");
        }

        Room destination = door.getOtherRoom(currentRoom);
        Mission activeMission = getActiveMission();
        boolean completesReachMission = activeMission != null && activeMission.getType() == Mission.Type.REACH && destination.getName().equals(activeMission.getTarget());
        if (destination == castle.getExitRoom()
                && (activeMissionIndex != castle.getMissionCount() - 1 || !completesReachMission)) {
            throw new InvalidActionException("Complete the earlier missions before entering "
                    + destination.getName());
        }
        GameAction gameAction = new GameAction(ActionType.MOVE, currentRoom, null,null, activeMissionIndex);
        history.push(gameAction);
        currentRoom = destination;
        movesRemaining--;
        if (completesReachMission) {
            activeMissionIndex++;
        }
    }

    public void collect(String itemId) throws InvalidActionException {
        requireRunning();

        Item item = castle.findItem(itemId);
        if (item == null || item.getRoom() != currentRoom) {
            throw new InvalidActionException("Item " + itemId + " is not in "
                    + currentRoom.getName());
        }

        int collectionMissionIndex = castle.getCollectionMissionIndex(itemId);
        if (collectionMissionIndex != -1 && collectionMissionIndex != activeMissionIndex) {
            throw new InvalidActionException("Item " + itemId
                    + " can only be collected during its active mission");
        }
        GameAction gameAction = new GameAction(ActionType.COLLECT, currentRoom, item,null, activeMissionIndex);
        history.push(gameAction);
        item.markCarried();
        movesRemaining--;
        if (collectionMissionIndex == activeMissionIndex) {
            activeMissionIndex++;
        }
    }

    public void useItem(String itemId, String roomName) throws InvalidActionException {
        requireRunning();

        boolean carried;
        Item item = castle.findItem(itemId);
        if (item != null) {
            carried = item.isCarried();
        }
        else {
            throw new InvalidActionException(itemId + " is not an item");
        }

        Door door = currentRoom.findDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException("No direct connection to " + roomName);
        }

        if (!door.isLocked())
            throw new InvalidActionException("Door to " + roomName + " is already unlocked");

        if (!door.getRequiredItemId().equals(itemId))
            throw new InvalidActionException("Item " + itemId + " is not used for this door");

        if (!carried) {
            throw new InvalidActionException("Item " + itemId + " is not carried");
        }

        GameAction gameAction = new GameAction(ActionType.UNLOCK, currentRoom, item,door, activeMissionIndex);
        history.push(gameAction);

        door.unlock();
        item.markConsumed();
        movesRemaining--;
    }

    public void undo() throws InvalidActionException {
        requireRunning();
        if (history.isEmpty()) {
            throw new InvalidActionException("Nothing to undo");
        }
        GameAction gameAction = history.pop();
        if (gameAction.type == ActionType.COLLECT) {
            gameAction.item.placeIn(gameAction.previousRoom);
        }
        if (gameAction.type == ActionType.MOVE) {
            currentRoom = gameAction.previousRoom;
        }
        if (gameAction.type == ActionType.UNLOCK) {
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

    private void requireRunning() throws InvalidActionException {
        if (!isRunning()) {
            throw new InvalidActionException("The game has already ended");
        }
    }

    }
*/