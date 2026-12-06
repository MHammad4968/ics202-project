class Room {
    private String name;
    private LinkedList<Door> doors; // changed this from rooms to doors
    private LinkedList<Item> items;

    public Room(String name) {
        this.name = name;
        this.doors = new LinkedList<>();
        this.items = new LinkedList<>();
    } 

    // methods for initiating
    public void addDoor(Door newDoor) {
        doors.addToTail(newDoor);
    }

    public void addItem(Item newItem) {
        items.addToTail(newItem);
    }

    public void removeItem(String itemID) {
        LinkedList<Item>.SLLNode<Item> current = items.getHead();
        while (current != null) {
            if (current.info != null && current.info.getID().equals(itemID)) {
                items.delete(current.info);
                return;
            }
            current = current.next;
        }
    }

    public Item getItem(String itemID) {
    LinkedList<Item>.SLLNode<Item> current = items.getHead();
    while (current != null) {
        if (current.info.getID().equals(itemID)) {
            return current.info;
        }
        current = current.next;
        }
    return null;
    }

    public void listItems() {
    System.out.println("Items in this room:");
    if (items.isEmpty()) {
        System.out.println("None");
        return;
        }
    LinkedList<Item>.SLLNode<Item> current = items.getHead();
    while (current != null) {
        System.out.println(" - " + current.info);
        current = current.next;
        }
    }

    public void listRooms() {
        LinkedList<Door>.SLLNode<Door> root = doors.getHead();
        System.out.println("Connected rooms:");
        while (root != null) {
            Door door = root.info;
            Room other = door.getOtherRoom(this);
            System.out.print(" - " + other.getName());
            if (door.isLocked()) {
                System.out.print(" [LOCKED]");
            }
            System.out.println();
            root = root.next;
        }
    }

    public Room translate(String roomName) {
        LinkedList<Door>.SLLNode<Door> root = doors.getHead();
        while (root != null) {
            Door door = root.info;
            Room other = door.getOtherRoom(this);
            if (other.getName().equalsIgnoreCase(roomName)) {
                return other;
            }
            root = root.next;
        } 
        return null;
    }

    public Door getDoorTo(String roomName) {
        LinkedList<Door>.SLLNode<Door> root = doors.getHead();
        while (root != null) {
            Door door = root.info;
            Room other = door.getOtherRoom(this);
            if (other.getName().equalsIgnoreCase(roomName)) {
                return door;
            }
            root = root.next;
        }
        return null;
    }

    public String getName() {
        return name;
    }
}
