/**
 * A vertex of the castle graph. Each room keeps its own adjacency list:
 * a singly linked list of the Doors that touch it.
 */
public class Room {

    private static class DoorNode {
        private final Door door;
        private DoorNode next;

        private DoorNode(Door door) {
            this.door = door;
        }
    }

    private final String name;
    private DoorNode head;
    private DoorNode tail;
    private int doorCount;

    public Room(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Appends a door to the adjacency list (keeps file order). O(1). */
    void addDoor(Door door) {
        DoorNode node = new DoorNode(door);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        doorCount++;
    }

    /** Finds the door leading to the named room (case-insensitive), or null. O(D). */
    public Door findDoorTo(String roomName) {
        if (roomName == null) {
            return null;
        }
        String target = roomName.trim();
        for (DoorNode n = head; n != null; n = n.next) {
            if (n.door.getOtherRoom(this).getName().equalsIgnoreCase(target)) {
                return n.door;
            }
        }
        return null;
    }

    /** Returns the doors of this room in file order. O(D). */
    public Door[] getDoors() {
        Door[] doors = new Door[doorCount];
        int i = 0;
        for (DoorNode n = head; n != null; n = n.next) {
            doors[i++] = n.door;
        }
        return doors;
    }

    public int getDoorCount() {
        return doorCount;
    }

    @Override
    public String toString() {
        return name;
    }
}
