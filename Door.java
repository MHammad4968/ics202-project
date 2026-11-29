class Door {
    private Room prevRoom;
    private Room newRoom;
    private boolean locked;
    private boolean exit;

    public Door(Room newPrev, Room newNew, boolean lock, boolean exit) {
        prevRoom = newPrev;
        newRoom = newNew;
        locked = lock;
        this.exit = exit;
    }

    public boolean unlockDoor(Item key) {
        if (locked) {
            if (exit) {
                if (key.getID().equals("S1")) {
                    locked = false;
                    return true;
                }
            }
            else {
                if (key.getID().equals("K1")) {
                    locked = false;
                    return true;
                }
            }
        }
        return false; // either unlocked or didn't work
    }
    public boolean canUnlock(Item key) { // checks if can be unlocked as to avoid the above method
        if (locked) {
            if (exit) {
                if (key.getID().equals("S1")) {
                    return true;
                }
            }
            else {
                if (key.getID().equals("K1")) {
                    return true;
                }
            }
        }
        return false; // either unlocked or didn't work
    }
    public Room getNextRoom() {
        return newRoom;
    }
    public Room getOtherRoom(Room current) {
        if (current == prevRoom) {
            return newRoom;
        } else {
            return prevRoom;
        }
    }
    public boolean isLocked() {
        return locked;
    }
    
}