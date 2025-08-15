import java.util.ArrayList;
import java.util.List;

class Node {
    char letter;
    int x, y;
    boolean isWall; // Indique si la case est un mur
    List<Node> neighbors;

    public Node(char letter, int x, int y) {
        this.letter = letter;
        this.x = x;
        this.y = y;
        this.isWall = false;
        this.neighbors = new ArrayList<>();
    }

    public void addNeighbor(Node neighbor) {
        if (!this.isWall && !neighbor.isWall) { // Ne pas connecter les murs
            neighbors.add(neighbor);
        }
    }

    @Override
    public String toString() {
        return isWall ? "#" : Character.toString(letter);
    }
}
