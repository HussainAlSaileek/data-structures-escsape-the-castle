/*
public class CastleGame {

    //FIXME: Uncomment after finishing CastleData Room, Door, & Item classes

    private final CastleData castle;
    private final String playerName;
    private Room currentRoom;
    private int movesRemaining;
    private int activeMissionIndex;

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
        boolean completesReachMission = activeMission != null
                && activeMission.getType() == Mission.Type.REACH
                && destination.getName().equals(activeMission.getTarget());

        if (destination == castle.getExitRoom()
                && (activeMissionIndex != castle.getMissionCount() - 1 || !completesReachMission)) {
            throw new InvalidActionException("Complete the earlier missions before entering "
                    + destination.getName());
        }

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

        item.markCarried();
        movesRemaining--;
        if (collectionMissionIndex == activeMissionIndex) {
            activeMissionIndex++;
        }
    }

    private void requireRunning() throws InvalidActionException {
        if (!isRunning()) {
            throw new InvalidActionException("The game has already ended");
        }
    }
    }

     */