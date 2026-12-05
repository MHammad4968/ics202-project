public class Item {
    private String id; //Item id
    private String name; //Item name
    
    public Item(String id, String name){
        this.id = id;
        this.name = name;
    }

    public String getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
    
    
    






