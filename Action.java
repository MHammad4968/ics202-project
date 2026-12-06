public class Action { // to be stored in a stack to undo if needed (it's basically like a snapshot of time for that move in order to undo it)
    private String type; // move, unlock, collect
    private Room previousRoom; // where the player was previously
    private Item item; // was an item involved in collection/use
    private Door door; // door player went through ( locked unlocked)
    private boolean completedMission; // was a mission completed?

    public Action(String type, Room previousRoom,
                  Item item, Door door, boolean completedMission) {
        this.type = type;
        this.previousRoom = previousRoom;
        this.item = item;
        this.door = door;
        this.completedMission = completedMission;
    }

    public String getType() {
        return type;
    }

    public Room getPreviousRoom() {
        return previousRoom;
    }

    public Item getItem() {
        return item;
    }

    public Door getDoor() {
        return door;
    }

    public boolean isCompletedMission() {
        return completedMission;
    }
}
