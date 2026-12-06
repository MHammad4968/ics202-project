class Door {
    private Room prevRoom;
    private Room newRoom;
    private boolean locked; // locked both ways
    private String requiredKeyID; // if key needed

    public Door(Room newPrev, Room newNew, String requiredKeyID) {
        prevRoom = newPrev;
        newRoom = newNew;
        this.requiredKeyID = requiredKeyID;
        locked = requiredKeyID != null;
    }

    public boolean canUnlock(Item key) {
        return locked && key != null && requiredKeyID.equalsIgnoreCase(key.getID());
    }

    public boolean unlockDoor(Item key) { 
        if (canUnlock(key)) {
            locked = false;
            return true;
        }
        return false;
    }

    public void lockDoor() {//In case of undo 
        if (requiredKeyID != null) {
            locked = true;
        }
    }

    public Room getNextRoom() {
        return newRoom;
    }

    public Room getOtherRoom(Room current) { // since there is a prevRoom and newRoom always set for this door
                                            // we check the current room whether it's previous or newRoom to ground ourselves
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