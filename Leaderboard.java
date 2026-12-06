public class Leaderboard {
    private maxHeap<Pair> players;
    private int numPlayers;

    public Leaderboard() {
        players = new maxHeap<>(10);
        numPlayers = 0;
    }

    public void addScore(String playerName, int score) {
        addPlayer(playerName, score);
    }
    // addscore and add player are the same.
    public void addPlayer(String name, int score) {
        if (players.isFull()) {
            maxHeap<Pair> newHeap =  // stored in a heap to keep the max score at the top.
                new maxHeap<>(players.getCapacity() * 2);
            while (!players.isEmpty()) {
                newHeap.insert(players.dequeue());
            }
            players = newHeap;
        }
        players.insert(new Pair(name, score));
        numPlayers++;
    }

    public void displayLeaderboard() {
        System.out.println("Leaderboard:");
        if (players.isEmpty()) {
            System.out.println("No scores recorded yet.");
            return;
        }
        maxHeap<Pair> tempHeap = 
            new maxHeap<>(players.getCapacity());
        int position = 0;
        int rank = 0;
        int previousScore = -1;
        System.out.println("Rank\tName\tScore");
        while (!players.isEmpty()) {
            Pair player = players.dequeue();
            position++; // keep track of position for leaderboard rankings
            if (player.score != previousScore) {
                rank = position;
            }
            System.out.println(rank + "\t" + player.name 
                            + "\t" + player.score);
            previousScore = player.score;
            tempHeap.insert(player);
        }
        players = tempHeap;
    }

}



class Pair implements Comparable<Pair> { // class contains both the playername and score
    String name;
    int score;

    public Pair(String name, int score) {
        this.name = name;
        this.score = score;
    }

    @Override
    public int compareTo(Pair other) {
        if (this.score != other.score) {
            return Integer.compare(this.score, other.score);
        }
        return other.name.compareToIgnoreCase(this.name);
    }
}
