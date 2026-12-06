public class Action {
    private String type;
    private Room previousRoom;
    private Item item;
    private Door door;
    private int previousMissionIndex;

    public Action(String type, Room previousRoom, 
                  Item item, Door door, int previousMissionIndex) {
        this.type = type;
        this.previousRoom = previousRoom;
        this.item = item;
        this.door = door;
        this.previousMissionIndex = previousMissionIndex;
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

    public int getPreviousMissionIndex() {
        return previousMissionIndex;
    }
}

