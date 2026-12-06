/**
 * One mission from the castle file: COLLECT an item, or REACH a room.
 * The target is the item ID or room name exactly as declared in the file.
 */
public class Mission {

    public enum Type {
        COLLECT, REACH
    }

    private final Type type;
    private final String target;

    public Mission(Type type, String target) {
        this.type = type;
        this.target = target;
    }

    public Type getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }
}
