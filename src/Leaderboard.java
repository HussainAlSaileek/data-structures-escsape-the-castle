/**
 * Scores of all players who escaped, kept in a binary max-heap stored in an array.
 * Order: higher score first; equal scores in alphabetical order of name.
 * The same name may appear more than once.
 *
 *   addScore            O(log P)
 *   displayLeaderboard  O(P log P), works on a copy so the records are kept
 */
public class Leaderboard {

    private static class ScoreRecord {
        private final String name;
        private final int score;

        private ScoreRecord(String name, int score) {
            this.name = name;
            this.score = score;
        }

        /** True if this record should be ranked before other. */
        private boolean ranksBefore(ScoreRecord other) {
            if (score != other.score) {
                return score > other.score;
            }
            int byName = name.compareToIgnoreCase(other.name);
            if (byName != 0) {
                return byName < 0;
            }
            return name.compareTo(other.name) < 0;
        }
    }

    private ScoreRecord[] heap = new ScoreRecord[16];
    private int size = 0;

    public void addScore(String playerName, int score) {
        if (size == heap.length) {
            heap = copyOf(heap, size, heap.length * 2);
        }
        heap[size] = new ScoreRecord(playerName, score);
        siftUp(heap, size);
        size++;
    }

    public int size() {
        return size;
    }

    public void displayLeaderboard() {
        if (size == 0) {
            System.out.println("The leaderboard is empty. No player has escaped yet.");
            return;
        }
        ScoreRecord[] copy = copyOf(heap, size, size);
        int remaining = size;

        System.out.printf("%-6s%-20s%s%n", "Rank", "Name", "Score");
        int position = 0;
        int rank = 0;
        int previousScore = 0;
        while (remaining > 0) {
            ScoreRecord top = copy[0];
            remaining--;
            copy[0] = copy[remaining];
            copy[remaining] = null;
            siftDown(copy, 0, remaining);

            position++;
            if (position == 1 || top.score != previousScore) {
                rank = position; // ties share a rank: 1, 2, 2, 4
            }
            previousScore = top.score;
            System.out.printf("%-6d%-20s%d%n", rank, top.name, top.score);
        }
    }

    private static void siftUp(ScoreRecord[] a, int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (!a[index].ranksBefore(a[parent])) {
                break;
            }
            swap(a, index, parent);
            index = parent;
        }
    }

    private static void siftDown(ScoreRecord[] a, int index, int size) {
        while (true) {
            int left = 2 * index + 1;
            int right = left + 1;
            int best = index;
            if (left < size && a[left].ranksBefore(a[best])) {
                best = left;
            }
            if (right < size && a[right].ranksBefore(a[best])) {
                best = right;
            }
            if (best == index) {
                return;
            }
            swap(a, index, best);
            index = best;
        }
    }

    private static void swap(ScoreRecord[] a, int i, int j) {
        ScoreRecord t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    private static ScoreRecord[] copyOf(ScoreRecord[] a, int count, int capacity) {
        ScoreRecord[] copy = new ScoreRecord[Math.max(capacity, 1)];
        for (int i = 0; i < count; i++) {
            copy[i] = a[i];
        }
        return copy;
    }
}
