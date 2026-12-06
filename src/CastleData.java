/**
 * The castle as loaded from a file: the room graph, the items, the ordered missions,
 * the start room, the exit room and the move budget.
 * A fresh CastleData is loaded for every game, so no state leaks between players.
 */
public class CastleData {
    private final HashTable<Room> roomsByName;
    private final HashTable<Item> itemsById;
    private final Item[] items;        // file order, used for display and scoring
    private final Mission[] missions;  // ordered; index of the active mission is kept by CastleGame
    private final Room startRoom;
    private final Room exitRoom;
    private final int moveBudget;
    private final int roomCount;

    CastleData(HashTable<Room> roomsByName, int roomCount, HashTable<Item> itemsById, Item[] items,
               Mission[] missions, Room startRoom, Room exitRoom, int moveBudget) {
        this.roomsByName = roomsByName;
        this.roomCount = roomCount;
        this.itemsById = itemsById;
        this.items = items;
        this.missions = missions;
        this.startRoom = startRoom;
        this.exitRoom = exitRoom;
        this.moveBudget = moveBudget;
    }

    /** O(1) expected. */
    public Room findRoom(String name) {
        return roomsByName.get(name);
    }

    /** O(1) expected. Item IDs are case-insensitive. */
    public Item findItem(String itemId) {
        return itemsById.get(itemId);
    }

    /** Index of the COLLECT mission whose target is this item, or -1. O(1) expected. */
    public int getCollectionMissionIndex(String itemId) {
        Item item = findItem(itemId);
        return item == null ? -1 : item.getMissionIndex();
    }

    /** Returns a copy of the item array (file order). */
    public Item[] getItems() {
        Item[] copy = new Item[items.length];
        for (int i = 0; i < items.length; i++) {
            copy[i] = items[i];
        }
        return copy;
    }

    /** O(1). */
    public Mission getMission(int index) {
        return missions[index];
    }

    public int getMissionCount() {
        return missions.length;
    }

    public int getItemCount() {
        return items.length;
    }

    public int getRoomCount() {
        return roomCount;
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Room getExitRoom() {
        return exitRoom;
    }

    public int getMoveBudget() {
        return moveBudget;
    }
}
