import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;

class CastleGame {
    private final String playerName;
    private LinkedList<Room> rooms = new LinkedList<>();
    private LinkedList<Item> items = new LinkedList<>();
    private LinkedList<Item> inventory = new LinkedList<>();
    private Stack<Action> history = new Stack<>();
    private Mission[] missions = new Mission[0];
    private int currentMissionIndex = 0;
    private Room currentRoom;
    private Room exitRoom;
    private int movesRemaining;
    private int initialMoves;

    
    public CastleGame(File castleFile, String playerName) throws InvalidCastleException {
        this.playerName = playerName;
        LinkedList<String[]> records = new LinkedList<>();
        // Read all records from the file
        try (Scanner scanner = new Scanner(castleFile)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();

                    if (fields[i].isEmpty()) {
                        throw new InvalidCastleException(
                            "Empty field: " + line);
                    }
                }
                records.addToTail(fields);
            }
            if (scanner.ioException() != null) {
                throw new InvalidCastleException(
                    "Error reading castle file.");
            }
        } catch (FileNotFoundException e) {
            throw new InvalidCastleException(
                "Castle file not found.");
        }
        initializeRooms(records);
        initializeItems(records);
        initializeConnections(records);
        initializeGame(records);
    }

    private void initializeRooms(LinkedList<String[]> records) throws InvalidCastleException {
        LinkedList<String[]>.SLLNode<String[]> current = records.getHead();
        while (current != null) {
            String[] fields = current.info;
            if (fields[0].equals("ROOM")) {
                if (fields.length != 2) {
                    throw new InvalidCastleException(
                        "Invalid ROOM record.");
                }
                if (findRoom(fields[1]) != null) {
                    throw new InvalidCastleException(
                        "Duplicate room: " + fields[1]);
                }
                rooms.addToTail(new Room(fields[1]));
            }
            current = current.next;
        }
    }

    private void initializeItems(LinkedList<String[]> records) throws InvalidCastleException {
        LinkedList<String[]>.SLLNode<String[]> current = records.getHead();
        while (current != null) {
            String[] fields = current.info;
            if (fields[0].equals("ITEM")) {
                if (fields.length != 4) {
                    throw new InvalidCastleException(
                        "Invalid ITEM record.");
                }
                if (findItem(fields[1]) != null) {
                    throw new InvalidCastleException(
                        "Duplicate item: " + fields[1]);
                }
                Room room = findRoom(fields[3]);
                if (room == null) {
                    throw new InvalidCastleException(
                        "Unknown room: " + fields[3]);
                }
                Item item = new Item(fields[1], fields[2]);
                items.addToTail(item);
                room.addItem(item);
            }
            current = current.next;
        }
    }

    private void initializeConnections(LinkedList<String[]> records) throws InvalidCastleException {
        LinkedList<String[]>.SLLNode<String[]> current = records.getHead();
        while (current != null) {
            String[] fields = current.info;
            if (fields[0].equals("CONNECT")) {
                if (fields.length != 3 && fields.length != 4) {
                    throw new InvalidCastleException(
                        "Invalid CONNECT record.");
                }
                Room roomA = findRoom(fields[1]);
                Room roomB = findRoom(fields[2]);
                if (roomA == null || roomB == null) {
                    throw new InvalidCastleException(
                        "Connection contains an unknown room.");
                }
                if (roomA == roomB ||
                    roomA.getDoorTo(roomB.getName()) != null) {
                    throw new InvalidCastleException(
                        "Invalid or duplicate connection.");
                }
                String keyID = null;
                if (fields.length == 4) {
                    keyID = fields[3];
                    if (findItem(keyID) == null) {
                        throw new InvalidCastleException(
                            "Unknown key: " + keyID);
                    }
                }
                Door door = new Door(roomA, roomB, keyID);
                roomA.addDoor(door);
                roomB.addDoor(door);
            }
            current = current.next;
        }
    }


    private void initializeGame(LinkedList<String[]> records) throws InvalidCastleException {
        LinkedList<String[]>.SLLNode<String[]> current = records.getHead();
        while (current != null) {
            String[] fields = current.info;
            switch (fields[0]) {
                case "MISSION":
                    if (fields.length != 3) {
                        throw new InvalidCastleException(
                            "Invalid MISSION record.");
                    }
                    if (fields[1].equals("COLLECT")) {
                        if (findMissionIndex(fields[2]) != -1) {
                            throw new InvalidCastleException(
                                "Duplicate collection mission: " + fields[2]);
                        }
                        if (findItem(fields[2]) == null) {
                            throw new InvalidCastleException(
                                "Unknown mission item.");
                        }
                    } else if (fields[1].equals("REACH")) {
                        if (findRoom(fields[2]) == null) {
                            throw new InvalidCastleException(
                                "Unknown mission room.");
                        }
                    } else {
                        throw new InvalidCastleException(
                            "Unknown mission type.");
                    }
                    missions = Arrays.copyOf(
                        missions, missions.length + 1);

                    missions[missions.length - 1] =
                        new Mission(fields[1], fields[2]);

                    break;
                case "START":
                    if (fields.length != 2 ||
                        currentRoom != null) {
                        throw new InvalidCastleException(
                            "Invalid START record.");
                    }
                    currentRoom = findRoom(fields[1]);
                    if (currentRoom == null) {
                        throw new InvalidCastleException(
                            "Unknown starting room.");
                    }
                    break;
                case "EXIT":
                    if (fields.length != 2 ||
                        exitRoom != null) {
                        throw new InvalidCastleException(
                            "Invalid EXIT record.");
                    }
                    exitRoom = findRoom(fields[1]);
                    if (exitRoom == null) {
                        throw new InvalidCastleException(
                            "Unknown exit room.");
                    }
                    break;
                case "MOVES":
                    if (fields.length != 2 ||
                        initialMoves != 0) {
                        throw new InvalidCastleException(
                            "Invalid MOVES record.");
                    }
                    try {
                        movesRemaining =
                            Integer.parseInt(fields[1]);
                    } catch (NumberFormatException e) {
                        throw new InvalidCastleException(
                            "Invalid move budget.");
                    }
                    if (movesRemaining <= 0) {
                        throw new InvalidCastleException(
                            "Moves must be positive.");
                    }
                    initialMoves = movesRemaining;
                    break;
                case "ROOM":
                case "ITEM":
                case "CONNECT":
                    break;
                default:
                    throw new InvalidCastleException(
                        "Unknown record: " + fields[0]);
            }
            current = current.next;
        }
        if (currentRoom == null || exitRoom == null ||
            movesRemaining <= 0 || missions.length == 0) {
            throw new InvalidCastleException(
                "Missing required castle information.");
        }
        if (currentRoom == exitRoom) {
            throw new InvalidCastleException(
                "Starting room and exit room cannot be the same.");
        }
        Mission lastMission = missions[missions.length - 1];
        for (int i = 0; i < missions.length - 1; i++) {
            if (missions[i].getType().equals("REACH") &&
                findRoom(missions[i].getTarget()) == exitRoom) {
                throw new InvalidCastleException(
                    "Reaching the exit must be the final mission.");
            }
        }
        if (!lastMission.getType().equals("REACH") ||
            findRoom(lastMission.getTarget()) != exitRoom) {
            throw new InvalidCastleException(
                "Final mission must be reaching the exit.");
        }
        System.out.println("Castle loaded successfully: "
            + rooms.size() + " rooms, "
            + items.size() + " items, "
            + missions.length + " missions.");
    }

    private Room findRoom(String roomName) {
        LinkedList<Room>.SLLNode<Room> current = rooms.getHead();
        while (current != null) {
            if (current.info.getName().equalsIgnoreCase(roomName)) {
                return current.info;
            }
            current = current.next;
        }
        return null;
    }

    private Item findItem(String itemID) {
        LinkedList<Item>.SLLNode<Item> current = items.getHead();
        while (current != null) {
            if (current.info.getID().equals(itemID)) {
                return current.info;
            }
            current = current.next;
        }
        return null;
    }

    private Item findInventoryItem(String itemID) {
        LinkedList<Item>.SLLNode<Item> current = inventory.getHead();
        while (current != null) {
            if (current.info.getID().equals(itemID)) {
                return current.info;
            }
            current = current.next;
        }
        return null;
    }

    private void checkGameRunning() throws InvalidActionException {
        if (movesRemaining <= 0 || currentRoom == exitRoom) {
            throw new InvalidActionException("The game has already ended.");
        }
    }


    public void move(String roomName) throws InvalidActionException {
        checkGameRunning();
        Door door = currentRoom.getDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException(roomName + " is not connected to " + currentRoom.getName());
        }
        if (door.isLocked()) {
            throw new InvalidActionException("The door to " + roomName + " is locked.");
        }
        Room nextRoom = door.getOtherRoom(currentRoom);
        if (nextRoom == exitRoom &&
            currentMissionIndex != missions.length - 1) {
            throw new InvalidActionException("Complete all earlier missions first.");
        }
        // Save the current state for undo
        history.push(new Action("MOVE", currentRoom, null, null, currentMissionIndex));
        currentRoom = nextRoom;
        movesRemaining--;
        // Check if moving completed a mission
        if (currentMissionIndex < missions.length) {
            Mission mission = missions[currentMissionIndex];
            if (mission.getType().equals("REACH") &&
                mission.getTarget().equalsIgnoreCase(
                    currentRoom.getName())) {
                currentMissionIndex++;
            }
        }
    }

    private int findMissionIndex(String itemID) {
        for (int i = 0; i < missions.length; i++) {
            if (missions[i].getType().equals("COLLECT") &&
                missions[i].getTarget().equals(itemID)) {
                return i;
            }
        }
        return -1;
    }


    public void collect(String itemID) throws InvalidActionException {
        checkGameRunning();
        Item item = currentRoom.getItem(itemID);
        if (item == null) {
            throw new InvalidActionException("Item " + itemID + " is not in this room.");
        }
        int missionIndex = findMissionIndex(itemID);
        if (missionIndex != -1 &&
            missionIndex != currentMissionIndex) {
            throw new InvalidActionException("This item's mission is not active.");
        }
        // Save the state before collecting
        history.push(new Action("COLLECT", currentRoom, item, null, currentMissionIndex));
        currentRoom.removeItem(itemID);
        inventory.addToTail(item);
        if (missionIndex == currentMissionIndex) {
            currentMissionIndex++;
        }
        movesRemaining--;
        System.out.println("Collected: " + item.getName());
    }


    public void useItem(String itemID, String roomName) throws InvalidActionException {
        checkGameRunning();
        Item item = findInventoryItem(itemID);
        if (item == null) {
            throw new InvalidActionException("You do not have item " + itemID);
        }
        Door door = currentRoom.getDoorTo(roomName);
        if (door == null) {
            throw new InvalidActionException(
                roomName + " is not connected to " + currentRoom.getName());
        }
        if (!door.isLocked()) {
            throw new InvalidActionException("The door is already unlocked.");
        }
        if (!door.canUnlock(item)) {
            throw new InvalidActionException("This item cannot unlock the door.");
        }
        // Save the action for undo
        history.push(new Action("UNLOCK", currentRoom, item, door, currentMissionIndex));
        door.unlockDoor(item);
        inventory.delete(item);
        movesRemaining--;
        System.out.println("Door to " + roomName + " unlocked successfully.");
    }


    public void undo() throws InvalidActionException {
        checkGameRunning();
        if (history.isEmpty()) {
            throw new InvalidActionException("Nothing to undo.");
        }
        Action action = history.pop();
        switch (action.getType()) {
            case "MOVE":
                currentRoom = action.getPreviousRoom();
                break;
            case "COLLECT":
                inventory.delete(action.getItem());
                action.getPreviousRoom().addItem(
                    action.getItem());
                break;
            case "UNLOCK":
                action.getDoor().lockDoor();
                inventory.addToTail(action.getItem());
                break;
        }
        // Restore previous mission progress
        currentMissionIndex = action.getPreviousMissionIndex();
        movesRemaining--;
        System.out.println("Action undone successfully.");
    }

    public void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Inventory: empty");
        } else {
            System.out.println("Inventory: " + inventory);
        }
    }

    private String getMissionDescription(Mission mission) {
        if (mission.getType().equals("COLLECT")) {
            Item item = findItem(mission.getTarget());
            return "Collect the " + item.getName();
        }
        return "Reach " + mission.getTarget();
    }

    public void showMissions() {
        System.out.println("Mission progress:");
        for (int i = 0; i < missions.length; i++) {
            String status;
            if (i < currentMissionIndex) {
                status = "COMPLETED";
            } else if (i == currentMissionIndex) {
                status = "ACTIVE";
            } else {
                status = "PENDING";
            }
            System.out.println((i + 1) + ". "
                + getMissionDescription(missions[i])
                + " [" + status + "]");
        }
    }

    public void showStatus() {
        System.out.println("\n----------------------------");
        System.out.println("Location: " + currentRoom.getName());
        System.out.println("Moves remaining: " + movesRemaining);
        showInventory();
        if (currentMissionIndex < missions.length) {
            System.out.println("Current mission: " + getMissionDescription(missions[currentMissionIndex]));
        } else {
            System.out.println("All missions completed.");
        }
        currentRoom.listRooms();
        currentRoom.listItems();
        System.out.println("----------------------------");
    }

    public boolean isWon() {
        return currentRoom == exitRoom && currentMissionIndex == missions.length;
    }

    public boolean isLost() {
        return movesRemaining <= 0 && !isWon();
    }

    public int getScore() {
        if (!isWon()) {
            return 0;
        }
        int score = movesRemaining;
        LinkedList<Item>.SLLNode<Item> current = inventory.getHead();
        while (current != null) {
            if (current.info.getName().toLowerCase().contains("coin")) {
                score += 10;
            }
            current = current.next;
        }
        return score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getMovesRemaining() {
        return movesRemaining;
    }

    public int getActionsUsed() {
        return initialMoves - movesRemaining;
    }

    public int getCompletedMissions() {
        return currentMissionIndex;
    }

    public int getTotalMissions() {
        return missions.length;
    }

    public void showResult() {
        if (isWon()) {
            System.out.println(
                "Congratulations! You escaped the castle.");
            System.out.println("Missions completed: "
                + getCompletedMissions() + "/"
                + getTotalMissions());
            System.out.println("Actions used: "
                + getActionsUsed());
            System.out.println("Moves remaining: "
                + movesRemaining);
            System.out.println("Score: " + getScore());
        } 
        else if (isLost()) {
            System.out.println("You ran out of moves!");
            System.out.println("Game over.");
        }
    }

    
}


class InvalidCastleException extends Exception {
    InvalidCastleException(String message) {
        super(message);
    }
}

class InvalidActionException extends Exception {
    public InvalidActionException(String message) {
        super(message);
    }
}
