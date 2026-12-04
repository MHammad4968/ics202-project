import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;

class CastleGame {
    private final String playerName;
    private Room[] rooms = new Room[0];
    private Connection[] connections = new Connection[0];
    private Item[] items = new Item[0];
    private Mission[] missions = new Mission[0];
    private String startRoom;
    private String exitRoom;
    private int movesRemaining;

    public CastleGame(File castleFile, String playerName) throws InvalidCastleException {
        this.playerName = playerName;
        int lineNumber = 0;

        try (Scanner scanner = new Scanner(castleFile, "UTF-8")) {
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] fields = line.split("\\s*,\\s*", -1);
                String type = fields[0];
                int count = fields.length;

                for (String field : fields) {
                    if (field.isEmpty()) {
                        throw new InvalidCastleException("Empty field on line " + lineNumber);
                    }
                }

                if (type.equals("ROOM") && count == 2) {
                    rooms = append(rooms, new Room(fields[1]));
                } else if (type.equals("CONNECT") && (count == 3 || count == 4)) {
                    String keyId = count == 4 ? fields[3] : null;
                    connections = append(connections, new Connection(fields[1], fields[2], keyId));
                } else if (type.equals("ITEM") && count == 4) {
                    items = append(items, new Item(fields[1], fields[2], fields[3]));
                } else if (type.equals("MISSION") && count == 3) {
                    missions = append(missions, new Mission(fields[1], fields[2]));
                } else if (type.equals("START") && count == 2) {
                    startRoom = fields[1];
                } else if (type.equals("EXIT") && count == 2) {
                    exitRoom = fields[1];
                } else if (type.equals("MOVES") && count == 2) {
                    movesRemaining = Integer.parseInt(fields[1]);
                } else {
                    throw new InvalidCastleException("Invalid record on line " + lineNumber);
                }
            }

            if (scanner.ioException() != null) {
                throw new InvalidCastleException("Could not read " + castleFile);
            }
        } catch (FileNotFoundException e) {
            throw new InvalidCastleException("Could not open " + castleFile);
        } catch (NumberFormatException e) {
            throw new InvalidCastleException("Invalid move budget on line " + lineNumber);
        }

        if (startRoom == null || exitRoom == null || movesRemaining <= 0) {
            throw new InvalidCastleException("Expected START, EXIT, and a positive MOVES value");
        }
    }

    private static <T> T[] append(T[] array, T value) {
        T[] result = Arrays.copyOf(array, array.length + 1);
        result[array.length] = value;
        return result;
    }
}

record Room(String name) {}

record Connection(String roomA, String roomB, String keyId) {}

record Item(String id, String name, String roomName) {}

record Mission(String type, String target) {}

class InvalidCastleException extends Exception {
    InvalidCastleException(String message) {
        super(message);
    }
}
