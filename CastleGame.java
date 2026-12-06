import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

class CastleGame {
    private final String playerName;
    private LinkedList<Room> rooms = new LinkedList<>(); // list of all rooms
    private LinkedList<Item> items = new LinkedList<>(); // list of all items
    private LinkedList<Item> inventory = new LinkedList<>(); // list of items the player has collected
    private Stack<Action> history = new Stack<>(); // for the undo action
    private Queue<Mission> missions = new Queue<>(); // unfinished missions in order
    private LinkedList<Mission> completedMissions = new LinkedList<>();
    private Room currentRoom;
    private Room exitRoom; // keeps track of exit room
    private int movesRemaining;
    private int initialMoves;

    
    public CastleGame(File castleFile, String playerName) throws InvalidCastleException {
        this.playerName = playerName;
        LinkedList<String[]> records = new LinkedList<>();
        // Read all records from the file
        try (Scanner scanner = new Scanner(castleFile)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().strip();
                if (line.isEmpty() || line.startsWith("#")) { // when reading the file, ignore empty lines or comments
                    continue;
                }

                String[] fields = line.split(",", -1);

                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].strip();

                    if (fields[i].isEmpty()) {
                        throw new InvalidCastleException(
                            "Empty field: " + line);
                    }
                }
                records.addToTail(fields); // has a record for each line in the file
            }
            if (scanner.ioException() != null) {
                throw new InvalidCastleException("Error reading castle file."); // malformed file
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
                        "Invalid ROOM record."); // malformed file check
                }
                if (findRoom(fields[1]) != null) {
                    throw new InvalidCastleException(
                        "Duplicate room: " + fields[1]);
                }
                rooms.addToTail(new Room(fields[1])); // adds the room name to the linkedlist of rooms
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
                        "Invalid ITEM record."); // too long
                }
                if (findItem(fields[1]) != null) {
                    throw new InvalidCastleException(
                        "Duplicate item: " + fields[1]); // already in the list
                }
                Room room = findRoom(fields[3]);
                if (room == null) {
                    throw new InvalidCastleException(
                        "Unknown room: " + fields[3]); // no room matches the item
                }
                Item item = new Item(fields[1], fields[2]); // after the previous checks, creates the new item, and adds it to the corresponding room.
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
                        "Invalid CONNECT record."); // not correct length
                }
                Room roomA = findRoom(fields[1]);
                Room roomB = findRoom(fields[2]);
                if (roomA == null || roomB == null) { // check for duplicates
                    throw new InvalidCastleException(
                        "Connection contains an unknown room.");
                }
                if (roomA == roomB ||
                    roomA.getDoorTo(roomB.getName()) != null) { // checks for door connection or same room entries. 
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
                Door door = new Door(roomA, roomB, keyID); // each room has two doors and a key (if needed), the door connects to both rooms
                roomA.addDoor(door);
                roomB.addDoor(door);
            }
            current = current.next;
        }
    }


    private void initializeGame(LinkedList<String[]> records) throws InvalidCastleException {
        Mission lastMission = null;
        LinkedList<String[]>.SLLNode<String[]> current = records.getHead();
        while (current != null) {
            String[] fields = current.info;
            switch (fields[0]) {
                case "MISSION":
                    if (fields.length != 3) {
                        throw new InvalidCastleException(
                            "Invalid MISSION record."); // length problem
                    }
                    if (fields[1].equals("COLLECT")) {
                        if (hasCollectMission(fields[2])) { // duplicate
                            throw new InvalidCastleException(
                                "Duplicate collection mission: " + fields[2]);
                        }
                        if (findItem(fields[2]) == null) {
                            throw new InvalidCastleException( // not a valid item
                                "Unknown mission item.");
                        }
                    } else if (fields[1].equals("REACH")) {
                        if (findRoom(fields[2]) == null) {
                            throw new InvalidCastleException( // not a valid room by checking the rooms linkedlist
                                "Unknown mission room.");
                        }
                    } else {
                        throw new InvalidCastleException(
                            "Unknown mission type.");
                    }
                    Mission mission = new Mission(fields[1], fields[2]);
                    missions.enqueue(mission); 
                    lastMission = mission;
                    break;
                case "START":
                    if (fields.length != 2 ||currentRoom != null) {
                        throw new InvalidCastleException(
                            "Invalid START record."); // checks if the start room is correct (currentRoom)
                    }
                    currentRoom = findRoom(fields[1]);
                    if (currentRoom == null) {
                        throw new InvalidCastleException( // since all rooms are in the linkedlist, if it is not found, it is invalid
                            "Unknown starting room.");
                    }
                    break;
                case "EXIT":
                    if (fields.length != 2 || exitRoom != null) {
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
                    if (fields.length != 2 || initialMoves != 0) {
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
                case "ITEM": // added so it doesnt go to default when room or item are written.
                case "CONNECT":
                    break;
                default:
                    throw new InvalidCastleException(
                        "Unknown record: " + fields[0]);
            }
            current = current.next;
        }
        if (currentRoom == null || exitRoom == null || movesRemaining <= 0 || missions.isEmpty()) {
            throw new InvalidCastleException("Missing required castle information."); // checks for missing vital info
        }
        if (currentRoom == exitRoom) {
            throw new InvalidCastleException(
                "Starting room and exit room cannot be the same.");
        }
        // Check that reaching exit only appears as the final mission
        Queue<Mission> temp = new Queue<>();
        int idx = 0;
        int total = missions.size();
        while (!missions.isEmpty()) {
            Mission m = missions.dequeue();
            if (idx < total - 1 && m.getType().equals("REACH") &&
                findRoom(m.getTarget()) == exitRoom) {
                throw new InvalidCastleException(
                    "Reaching the exit must be the final mission.");
            }
            temp.enqueue(m);
            idx++;
        }
        missions = temp;

        if (!lastMission.getType().equals("REACH") ||
            findRoom(lastMission.getTarget()) != exitRoom) {
            throw new InvalidCastleException(
                "Final mission must be reaching the exit.");
        }
        System.out.println("Castle loaded successfully: "
            + rooms.size() + " rooms, "
            + items.size() + " items, "
            + missions.size() + " missions.");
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
            if (current.info.getID().equalsIgnoreCase(itemID)) {
                return current.info;
            }
            current = current.next;
        }
        return null;
    }

    private Item findInventoryItem(String itemID) {
        LinkedList<Item>.SLLNode<Item> current = inventory.getHead();
        while (current != null) {
            if (current.info.getID().equalsIgnoreCase(itemID)) {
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
        if (nextRoom == exitRoom && missions.size() != 1) {
            throw new InvalidActionException("Complete all earlier missions first.");
        }
        boolean completed = false;
        if (!missions.isEmpty()) {
            Mission active = missions.peek();
            if (active.getType().equals("REACH") &&
                active.getTarget().equalsIgnoreCase(nextRoom.getName())) {
                completedMissions.addToTail(missions.dequeue());
                completed = true;
            }
        }
        // Save the current state for undo
        history.push(new Action("MOVE", currentRoom, null, null, completed));
        currentRoom = nextRoom;
        movesRemaining--;
    }

    private boolean hasCollectMission(String itemID) {
        boolean found = false;
        Queue<Mission> temp = new Queue<>();
        while (!missions.isEmpty()) {
            Mission m = missions.dequeue();
            if (m.getType().equals("COLLECT") &&
                m.getTarget().equalsIgnoreCase(itemID)) {
                found = true;
            }
            temp.enqueue(m);
        }
        missions = temp;
        return found;
    }

    private void undoMission() {
        Mission lastCompleted = completedMissions.deleteFromTail();
        if (lastCompleted == null) {
            return;
        }
        Queue<Mission> temp = new Queue<>();
        temp.enqueue(lastCompleted);
        while (!missions.isEmpty()) {
            temp.enqueue(missions.dequeue());
        }
        missions = temp;
    }


    public void collect(String itemID) throws InvalidActionException {
        checkGameRunning();
        Item item = currentRoom.getItem(itemID);
        if (item == null) {
            throw new InvalidActionException("Item " + itemID + " is not in this room.");
        }
        boolean completed = false;
        if (hasCollectMission(itemID)) {
            Mission active = missions.peek();
            if (active == null || !active.getType().equals("COLLECT") ||
                !active.getTarget().equalsIgnoreCase(itemID)) {
                throw new InvalidActionException("This item's mission is not active.");
            }
            completedMissions.addToTail(missions.dequeue());
            completed = true;
        }
        // Save the state before collecting
        history.push(new Action("COLLECT", currentRoom, item, null, completed));
        currentRoom.removeItem(itemID);
        inventory.addToTail(item);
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
        history.push(new Action("UNLOCK", currentRoom, item, door, false));
        door.unlockDoor(item);
        inventory.delete(item);
        movesRemaining--;
        System.out.println("Door to " + roomName + " unlocked successfully.");
    }


    public void undo() throws InvalidActionException { // undo function
        checkGameRunning();
        if (history.isEmpty()) {
            throw new InvalidActionException("Nothing to undo.");
        }
        Action action = history.pop();
        switch (action.getType()) { // based on action snapshot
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
        // Restore previous mission progress if this action completed one
        if (action.isCompletedMission()) {
            undoMission();
        }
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

    public void showMissions() {  // traverse the queue and return it to the original state using a temp queue.
        System.out.println("Mission progress:");
        int number = 1;
        LinkedList<Mission>.SLLNode<Mission> current = completedMissions.getHead();
        while (current != null) {
            System.out.println(number + ". "
                + getMissionDescription(current.info)
                + " [COMPLETED]");
            number++;
            current = current.next;
        }
        Queue<Mission> temp = new Queue<>();
        boolean isFirst = true;
        while (!missions.isEmpty()) {
            Mission m = missions.dequeue();
            String status = isFirst ? "ACTIVE" : "PENDING";
            isFirst = false;
            System.out.println(number + ". "
                + getMissionDescription(m)
                + " [" + status + "]");
            number++;
            temp.enqueue(m);
        }
        missions = temp;
    }

    public void showStatus() {
        System.out.println("\n----------------------------");
        System.out.println("Location: " + currentRoom.getName());
        System.out.println("Moves remaining: " + movesRemaining);
        showInventory();
        if (!missions.isEmpty()) {
            System.out.println("Current mission: " + getMissionDescription(missions.peek()));
        } else {
            System.out.println("All missions completed.");
        }
        currentRoom.listRooms();
        currentRoom.listItems();
        System.out.println("----------------------------");
    }

    public boolean isWon() {
        return currentRoom == exitRoom && missions.isEmpty();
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
        return completedMissions.size();
    }

    public int getTotalMissions() {
        return completedMissions.size() + missions.size();
    }

    public void showResult() { // game won or lost result prints.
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
