import java.util.*;

class Player {
    private int x, y; // Position actuelle du joueur
    private StringBuilder currentWord; // Mot en cours de formation
    private Grid grid;
    private Set<String> dictionary;
    private Stack<int[]> pathStack; // Historique des positions (x, y)

    public Player(Grid grid, Set<String> dictionary, int startX, int startY) {
        this.grid = grid;
        this.dictionary = dictionary;
        this.x = startX;
        this.y = startY;
        this.currentWord = new StringBuilder();
        this.currentWord.append(grid.getNode(x, y).letter);
        this.pathStack = new Stack<>();
    }

    // Vérifier si un déplacement est valide
    private boolean isValidMove(int newX, int newY) {
        if (newX < 0 || newX >= grid.getSize() || newY < 0 || newY >= grid.getSize()) {
            return false; // Hors de la grille
        }
        if (grid.getNode(newX, newY).isWall) {
            return false; // Mur
        }
        return true;
    }

    // Déplacer le joueur
    public void move(int newX, int newY) {
        if (!isValidMove(newX, newY)) {
            System.out.println("Déplacement invalide !");
            return;
        }

        pathStack.push(new int[]{x, y}); // Sauvegarde la position actuelle

        this.x = newX;
        this.y = newY;
        char letter = grid.getNode(x, y).letter;
        currentWord.append(letter); // Ajouter la lettre

        System.out.println("Mot actuel : " + currentWord.toString());

        if (dictionary.contains(currentWord.toString())) {
            System.out.println("✅ Mot valide : " + currentWord.toString());
        }
    }

    // Annuler le dernier déplacement
    public void undo() {
        if (currentWord.length() > 1 && !pathStack.isEmpty()) { // Ne pas effacer la première lettre
            currentWord.deleteCharAt(currentWord.length() - 1);
            int[] previousPosition = pathStack.pop(); // Récupère la position précédente
            this.x = previousPosition[0];
            this.y = previousPosition[1];

            System.out.println("Mot après annulation : " + currentWord.toString());
            System.out.println("Position après annulation : (" + x + ", " + y + ")");
        } else {
            System.out.println("Impossible d'annuler davantage !");
        }
    }

    // Vérifier si le joueur a atteint la sortie
    public boolean hasWon() {
        return x == grid.getEnd().x && y == grid.getEnd().y && dictionary.contains(currentWord.toString());
    }

    // Ajout des getters pour accéder à la position du joueur
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getCurrentWord() {
        return currentWord.toString();
    }
}
