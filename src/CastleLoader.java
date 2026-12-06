import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Reads a castle description file and builds a CastleData object.
 *
 * Format (fields separated by commas, lines starting with # are comments):
 *   ROOM, name
 *   CONNECT, roomA, roomB            (open passage)
 *   CONNECT, roomA, roomB, itemID    (locked door opened by itemID)
 *   ITEM, itemID, item name, room
 *   MISSION, COLLECT, itemID   |   MISSION, REACH, room   (in order)
 *   START, room
 *   MOVES, budget
 *   EXIT, room
 *
 * Lines are first read and checked for shape, then processed by kind
 * (rooms, items, connections, missions, settings), so the order of the
 * lines in the file does not matter except for the order of the missions.
 * Every problem is reported as an InvalidCastleFileException with its line number.
 */
public final class CastleLoader {

    private CastleLoader() {
    }

    /** One non-comment line of the file, already split into trimmed fields. */
    private static class Line {
        private final int number;
        private final String[] fields;

        private Line(int number, String[] fields) {
            this.number = number;
            this.fields = fields;
        }

        private String kind() {
            return fields[0].toUpperCase();
        }
    }

    /** Minimal growable array of lines (no java.util collections allowed). */
    private static class LineArray {
        private Line[] data = new Line[32];
        private int size = 0;

        private void add(Line line) {
            if (size == data.length) {
                Line[] bigger = new Line[data.length * 2];
                for (int i = 0; i < size; i++) {
                    bigger[i] = data[i];
                }
                data = bigger;
            }
            data[size++] = line;
        }
    }

    public static CastleData load(File file) throws InvalidCastleFileException {
        LineArray lines = readLines(file);

        int roomCount = 0;
        int itemCount = 0;
        int missionCount = 0;
        Line startLine = null;
        Line exitLine = null;
        Line movesLine = null;

        // Pass 1: check every line's directive and number of fields.
        for (int i = 0; i < lines.size; i++) {
            Line line = lines.data[i];
            String kind = line.kind();
            switch (kind) {
                case "ROOM":
                    requireFields(line, 2, 2);
                    roomCount++;
                    break;
                case "CONNECT":
                    requireFields(line, 3, 4);
                    break;
                case "ITEM":
                    requireFields(line, 4, 4);
                    itemCount++;
                    break;
                case "MISSION":
                    requireFields(line, 3, 3);
                    missionCount++;
                    break;
                case "START":
                    requireFields(line, 2, 2);
                    startLine = requireOnce(startLine, line);
                    break;
                case "EXIT":
                    requireFields(line, 2, 2);
                    exitLine = requireOnce(exitLine, line);
                    break;
                case "MOVES":
                    requireFields(line, 2, 2);
                    movesLine = requireOnce(movesLine, line);
                    break;
                default:
                    throw new InvalidCastleFileException(line.number,
                            "unknown directive \"" + line.fields[0] + "\"");
            }
        }

        if (roomCount == 0) {
            throw new InvalidCastleFileException("the file defines no rooms");
        }
        if (missionCount == 0) {
            throw new InvalidCastleFileException("the file defines no missions");
        }
        if (startLine == null) {
            throw new InvalidCastleFileException("missing START line");
        }
        if (exitLine == null) {
            throw new InvalidCastleFileException("missing EXIT line");
        }
        if (movesLine == null) {
            throw new InvalidCastleFileException("missing MOVES line");
        }

        // Pass 2: rooms.
        HashTable<Room> rooms = new HashTable<>();
        for (int i = 0; i < lines.size; i++) {
            Line line = lines.data[i];
            if (line.kind().equals("ROOM")) {
                String name = line.fields[1];
                if (rooms.containsKey(name)) {
                    throw new InvalidCastleFileException(line.number, "duplicate room \"" + name + "\"");
                }
                rooms.put(name, new Room(name));
            }
        }

        // Pass 3: items.
        HashTable<Item> itemTable = new HashTable<>();
        Item[] items = new Item[itemCount];
        int itemIndex = 0;
        for (int i = 0; i < lines.size; i++) {
            Line line = lines.data[i];
            if (line.kind().equals("ITEM")) {
                String id = line.fields[1];
                if (itemTable.containsKey(id)) {
                    throw new InvalidCastleFileException(line.number, "duplicate item ID \"" + id + "\"");
                }
                Room room = requireRoom(rooms, line, line.fields[3]);
                Item item = new Item(id, line.fields[2], room);
                itemTable.put(id, item);
                items[itemIndex++] = item;
            }
        }

        // Pass 4: connections (each creates one shared Door in both adjacency lists).
        for (int i = 0; i < lines.size; i++) {
            Line line = lines.data[i];
            if (line.kind().equals("CONNECT")) {
                Room a = requireRoom(rooms, line, line.fields[1]);
                Room b = requireRoom(rooms, line, line.fields[2]);
                if (a == b) {
                    throw new InvalidCastleFileException(line.number,
                            "a room cannot be connected to itself");
                }
                if (a.findDoorTo(b.getName()) != null) {
                    throw new InvalidCastleFileException(line.number, "duplicate connection between "
                            + a.getName() + " and " + b.getName());
                }
                String keyId = null;
                if (line.fields.length == 4) {
                    Item key = itemTable.get(line.fields[3]);
                    if (key == null) {
                        throw new InvalidCastleFileException(line.number,
                                "door uses undefined item \"" + line.fields[3] + "\"");
                    }
                    keyId = key.getId();
                }
                Door door = new Door(a, b, keyId);
                a.addDoor(door);
                b.addDoor(door);
            }
        }

        // Settings.
        Room start = requireRoom(rooms, startLine, startLine.fields[1]);
        Room exit = requireRoom(rooms, exitLine, exitLine.fields[1]);
        if (start == exit) {
            throw new InvalidCastleFileException(exitLine.number, "the exit room cannot be the start room");
        }
        int moves;
        try {
            moves = Integer.parseInt(movesLine.fields[1]);
        } catch (NumberFormatException e) {
            throw new InvalidCastleFileException(movesLine.number,
                    "move budget \"" + movesLine.fields[1] + "\" is not a whole number");
        }
        if (moves <= 0) {
            throw new InvalidCastleFileException(movesLine.number, "move budget must be positive");
        }

        // Pass 5: missions, in file order.
        Mission[] missions = new Mission[missionCount];
        int m = 0;
        for (int i = 0; i < lines.size; i++) {
            Line line = lines.data[i];
            if (!line.kind().equals("MISSION")) {
                continue;
            }
            String type = line.fields[1].toUpperCase();
            boolean last = (m == missionCount - 1);
            if (type.equals("COLLECT")) {
                Item item = itemTable.get(line.fields[2]);
                if (item == null) {
                    throw new InvalidCastleFileException(line.number,
                            "mission uses undefined item \"" + line.fields[2] + "\"");
                }
                if (item.getMissionIndex() != -1) {
                    throw new InvalidCastleFileException(line.number,
                            "item " + item.getId() + " is already the target of another mission");
                }
                if (last) {
                    throw new InvalidCastleFileException(line.number,
                            "the last mission must be REACH, " + exit.getName());
                }
                item.setMissionIndex(m);
                missions[m++] = new Mission(Mission.Type.COLLECT, item.getId());
            } else if (type.equals("REACH")) {
                Room room = requireRoom(rooms, line, line.fields[2]);
                if (room == exit && !last) {
                    throw new InvalidCastleFileException(line.number,
                            "reaching the exit must be the last mission");
                }
                if (last && room != exit) {
                    throw new InvalidCastleFileException(line.number,
                            "the last mission must be REACH, " + exit.getName());
                }
                missions[m++] = new Mission(Mission.Type.REACH, room.getName());
            } else {
                throw new InvalidCastleFileException(line.number,
                        "mission type must be COLLECT or REACH, not \"" + line.fields[1] + "\"");
            }
        }

        return new CastleData(rooms, roomCount, itemTable, items, missions, start, exit, moves);
    }

    private static LineArray readLines(File file) throws InvalidCastleFileException {
        LineArray lines = new LineArray();
        Scanner in;
        try {
            in = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new InvalidCastleFileException("file \"" + file.getPath() + "\" was not found");
        }
        try {
            int number = 0;
            while (in.hasNextLine()) {
                number++;
                String text = in.nextLine().trim();
                if (number == 1 && text.startsWith("﻿")) {
                    text = text.substring(1).trim(); // byte-order mark from some editors
                }
                if (text.isEmpty() || text.startsWith("#")) {
                    continue;
                }
                String[] fields = text.split(",", -1);
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();
                    if (fields[i].isEmpty()) {
                        throw new InvalidCastleFileException(number, "empty field in \"" + text + "\"");
                    }
                }
                lines.add(new Line(number, fields));
            }
        } finally {
            in.close();
        }
        if (lines.size == 0) {
            throw new InvalidCastleFileException("the file is empty");
        }
        return lines;
    }

    private static void requireFields(Line line, int min, int max) throws InvalidCastleFileException {
        int n = line.fields.length;
        if (n < min || n > max) {
            String expected = (min == max) ? String.valueOf(min) : (min + " or " + max);
            throw new InvalidCastleFileException(line.number, line.kind() + " needs " + expected
                    + " fields but has " + n);
        }
    }

    private static Line requireOnce(Line existing, Line line) throws InvalidCastleFileException {
        if (existing != null) {
            throw new InvalidCastleFileException(line.number, line.kind()
                    + " appears more than once (first on line " + existing.number + ")");
        }
        return line;
    }

    private static Room requireRoom(HashTable<Room> rooms, Line line, String name)
            throws InvalidCastleFileException {
        Room room = rooms.get(name);
        if (room == null) {
            throw new InvalidCastleFileException(line.number, "undefined room \"" + name + "\"");
        }
        return room;
    }
}
