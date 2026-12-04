public class Leaderboard {
    private maxHeap<Pair> players;
    private int numPlayers;

    public Leaderboard() {
        players = new maxHeap<>(10);
        numPlayers = 0;
    }

    public void addPlayer(String name, int score) {
        if (players.isFull()) {
            maxHeap<Pair> newHeap = new maxHeap<>(players.getHeapSize() * 2);
            for (int i = 1; i <= players.getHeapSize(); i++) {
                newHeap.insert(players.peek());
                players.dequeue();
            }
            players = newHeap;
        }
        numPlayers++;
    }

    public void displayLeaderboard() {
        System.out.println("Leaderboard:");
        maxHeap<Pair> tempHeap = new maxHeap<>(players.getHeapSize());
        while (!players.isEmpty()) {
            Pair player = players.dequeue();
            System.out.println(player.name + ": " + player.score);
            tempHeap.insert(player);
        }
        players = tempHeap;
    }

}



class Pair implements Comparable<Pair> {
    String name;
    int score;

    public Pair(String name, int score) {
        this.name = name;
        this.score = score;
    }

    @Override
    public int compareTo(Pair other) {
        return Integer.compare(other.score, this.score);
    }
}
