/**
 * Hash table with separate chaining, keyed by String.
 * Used to look up rooms by name and items by ID in O(1) expected time.
 * Keys are case-insensitive: "Hall", "hall" and "HALL" are the same key.
 */
public class HashTable<V> {

    private static class Entry<V> {
        private final String key;
        private V value;
        private Entry<V> next;

        private Entry(String key, V value, Entry<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 17;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private Entry<V>[] buckets;
    private int size;

    public HashTable() {
        buckets = newArray(INITIAL_CAPACITY);
        size = 0;
    }

    @SuppressWarnings("unchecked")
    private Entry<V>[] newArray(int capacity) {
        return (Entry<V>[]) new Entry[capacity];
    }

    private static String normalize(String key) {
        return key.trim().toLowerCase();
    }

    private int indexFor(String normalizedKey, int capacity) {
        return Math.floorMod(normalizedKey.hashCode(), capacity);
    }

    /** Inserts or replaces the value for key. O(1) expected. */
    public void put(String key, V value) {
        String k = normalize(key);
        int index = indexFor(k, buckets.length);
        for (Entry<V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(k)) {
                e.value = value;
                return;
            }
        }
        buckets[index] = new Entry<>(k, value, buckets[index]);
        size++;
        if ((double) size / buckets.length > MAX_LOAD_FACTOR) {
            rehash();
        }
    }

    /** Returns the value for key, or null if absent. O(1) expected. */
    public V get(String key) {
        if (key == null) {
            return null;
        }
        String k = normalize(key);
        for (Entry<V> e = buckets[indexFor(k, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(k)) {
                return e.value;
            }
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    private void rehash() {
        Entry<V>[] old = buckets;
        buckets = newArray(old.length * 2 + 1);
        for (int i = 0; i < old.length; i++) {
            Entry<V> e = old[i];
            while (e != null) {
                Entry<V> next = e.next;
                int index = indexFor(e.key, buckets.length);
                e.next = buckets[index];
                buckets[index] = e;
                e = next;
            }
        }
    }
}
