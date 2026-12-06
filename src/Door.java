/**
 * An undirected edge of the castle graph. One Door object is shared by both rooms,
 * so unlocking it from either side unlocks it for both directions.
 */
public class Door {
    private final Room roomA;
    private final Room roomB;
    private final String requiredItemId; // null for an open passage
    private boolean locked;

    public Door(Room roomA, Room roomB, String requiredItemId) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.requiredItemId = requiredItemId;
        this.locked = requiredItemId != null;
    }

    public Room getOtherRoom(Room from) {
        return from == roomA ? roomB : roomA;
    }

    public boolean connects(Room room) {
        return room == roomA || room == roomB;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getRequiredItemId() {
        return requiredItemId;
    }

    public void unlock() {
        locked = false;
    }

    /** Used by undo to lock the door again. */
    public void relock() {
        if (requiredItemId != null) {
            locked = true;
        }
    }
}
