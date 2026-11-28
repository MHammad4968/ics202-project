class Room {
    private String name;
    private LinkedList<Room> rooms;
    private LinkedList<Item> items;
    private boolean locked; // will change later to be a whole Door class with more nuance

    public Room(String name) {
        this.name = name;
        this.rooms = new LinkedList<>();
        this.items = new LinkedList<>();
    } 

    // methods for initiating
    public void addRoom(Room newRoom) {
        rooms.addToTail(newRoom);
    }

    public void addItem(Item newItem) {
        items.addToTail(newItem);
    }

    public void setLock(boolean flag) {
        locked = flag;
    }

    public boolean isLocked() {
        return locked;
    }

    public void removeItem(String itemID) {
        LinkedList<Item>.SLLNode<Item> current = items.getHead();
        while (current != null) {
            if (current.info != null && current.info.getId().equals(itemID)) {
                items.delete(current.info);
                return;
            }
            current = current.next;
        }
    }

    public void listRooms() {
        LinkedList<Room>.SLLNode<Room> root = rooms.getHead();
        System.out.println("Connected rooms:");
        while (root != null) {
            System.out.print(" - " + root.info.getName());
            if (root.info.isLocked()) {
                System.out.print(" [LOCKED]");
            }
            System.out.println();
            root = root.next; // moved inside the loop
        }
    }

    public String getName() {
        return name;
    }
    // missing room traversal and room connected checks
}
