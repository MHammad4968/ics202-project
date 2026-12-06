public class Mission {
    
    private String type;  // collect or reach
    private String target; // collect what item or reach what destination
    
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
