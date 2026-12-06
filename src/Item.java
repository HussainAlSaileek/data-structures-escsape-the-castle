/**
 * An item in the castle. At any moment an item is in exactly one of three places:
 * in a room (room != null), carried by the player (carried == true), or consumed
 * on a door (room == null and carried == false).
 */
public class Item {
    private final String id;
    private final String name;
    private Room room;
    private boolean carried;
    private int missionIndex = -1; // index of the COLLECT mission for this item, or -1

    public Item(String id, String name, Room room) {
        this.id = id;
        this.name = name;
        this.room = room;
        this.carried = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** The room the item lies in, or null if carried or consumed. */
    public Room getRoom() {
        return room;
    }

    public boolean isCarried() {
        return carried;
    }

    /** Coins give the +10 score bonus. An item is a coin if its name contains "coin". */
    public boolean isCoin() {
        return name.toLowerCase().contains("coin");
    }

    public void markCarried() {
        room = null;
        carried = true;
    }

    public void markConsumed() {
        room = null;
        carried = false;
    }

    /** Puts the item back in a room (used by undo of a collection). */
    public void placeIn(Room room) {
        this.room = room;
        this.carried = false;
    }

    public int getMissionIndex() {
        return missionIndex;
    }

    void setMissionIndex(int missionIndex) {
        this.missionIndex = missionIndex;
    }
}
