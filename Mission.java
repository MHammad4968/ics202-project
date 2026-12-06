public class Mission {
    
    private String type;
    private String target;
    
    public Mission(String type, String target) {
        this.type = type;
        this.target = target;
    }

    public String getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    @Override
    public String toString() {
        return type + " " + target;
    }
}
