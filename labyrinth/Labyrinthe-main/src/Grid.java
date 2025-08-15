import java.util.*;

class Grid {
    private int size;
    private Node[][] grid;
    private List<String> dictionary;
    private boolean[][] visited;
    private Node start, end;
    private int height;
    private int width;
    private int startX, startY;
    private int endX, endY;

    public Grid(List<String> dictionary) {
        this.dictionary = dictionary;
        this.size = dictionary.stream().mapToInt(String::length).max().orElse(5);
        this.grid = new Node[size][size];
        this.visited = new boolean[size][size];

        generateGrid();
        generateMazeDFS(0, 0);
        addWalls();
    }

    private void generateGrid() {
        Random random = new Random();
        List<String> placedWords = new ArrayList<>();

        // Remplir la grille avec des espaces vides
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = new Node(' ', i, j);
            }
        }

        // Placer des mots du dictionnaire
        for (String word : dictionary) {
            if (placedWords.size() >= size) break; // Ne pas trop en mettre

            int wordLen = word.length();
            int startX = random.nextInt(size);
            int startY = random.nextInt(size);
            int direction = random.nextInt(3); // 0 = horizontal, 1 = vertical, 2 = diagonal

            if (canPlaceWord(startX, startY, word, direction)) {
                placeWord(startX, startY, word, direction);
                placedWords.add(word);
            }
        }

        // Remplir les cases vides avec des lettres aléatoires du dictionnaire
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j].letter == ' ') {
                    String word = dictionary.get(random.nextInt(dictionary.size()));
                    grid[i][j].letter = word.charAt(random.nextInt(word.length()));
                }
            }
        }
    }

    // Vérifier si un mot peut être placé
    private boolean canPlaceWord(int x, int y, String word, int direction) {
        int wordLen = word.length();

        if (direction == 0 && y + wordLen > size) return false; // Horizontal
        if (direction == 1 && x + wordLen > size) return false; // Vertical
        if (direction == 2 && (x + wordLen > size || y + wordLen > size)) return false; // Diagonal

        return true;
    }

    // Placer un mot dans la grille
    private void placeWord(int x, int y, String word, int direction) {
        for (int i = 0; i < word.length(); i++) {
            grid[x][y].letter = word.charAt(i);

            if (direction == 0) y++;  // Horizontal
            else if (direction == 1) x++; // Vertical
            else { x++; y++; } // Diagonal
        }
    }


    public void setStartAndEnd(int startX, int startY, int endX, int endY) {
        if (isValid(startX, startY) && isValid(endX, endY) && !grid[startX][startY].isWall && !grid[endX][endY].isWall) {
            this.start = grid[startX][startY];
            this.end = grid[endX][endY];
            ensurePathExists();
        } else {
            throw new IllegalArgumentException("Les positions de départ et de fin doivent être valides et non sur un mur.");
        }
    }

    public boolean isValid(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }


    private void generateMazeDFS(int x, int y) {
        visited[x][y] = true;
        List<int[]> directions = Arrays.asList(new int[]{-1, 0}, new int[]{1, 0}, new int[]{0, -1}, new int[]{0, 1});
        Collections.shuffle(directions);

        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (isValid(nx, ny) && !visited[nx][ny]) {
                grid[x][y].addNeighbor(grid[nx][ny]);
                grid[nx][ny].addNeighbor(grid[x][y]);
                generateMazeDFS(nx, ny);
            }
        }
    }

    private void addWalls() {
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if ((i == 0 && j == 0) || (i == size - 1 && j == size - 1)) {
                    continue; // Ne pas mettre de mur aux positions de départ et arrivée
                }
                if (random.nextDouble() < 0.2) {
                    grid[i][j].isWall = true;
                    grid[i][j].neighbors.clear();
                }
            }
        }
    }


    public boolean isPathExists() {
        boolean[][] visited = new boolean[height][width];
        return dfsCheck(startX, startY, visited, 0); // On démarre avec 0 murs traversés
    }


    public boolean dfsCheck(int x, int y, boolean[][] visited, int wallsTraversed) {
        if (x == endX && y == endY) return true; // Si on atteint la destination

        if (!isValid(x, y) || visited[x][y]) return false; // Hors limite ou déjà visité

        visited[x][y] = true;

        // Vérifie si c'est un mur et incrémente le compteur
        boolean isWall = grid[x][y].isWall;
        if (isWall) {
            wallsTraversed++;
        }

        // Définis une limite pour le nombre de murs traversés (modifiable selon les règles du jeu)
        int maxWallsAllowed = 3;
        if (wallsTraversed > maxWallsAllowed) {
            visited[x][y] = false; // Backtracking
            return false;
        }

        // Déplacement dans les 4 directions
        if (dfsCheck(x + 1, y, visited, wallsTraversed) ||
                dfsCheck(x - 1, y, visited, wallsTraversed) ||
                dfsCheck(x, y + 1, visited, wallsTraversed) ||
                dfsCheck(x, y - 1, visited, wallsTraversed)) {
            return true;
        }

        visited[x][y] = false; // Backtracking
        return false;
    }


    private void ensurePathExists() {
        while (!isPathExists()) {
            generateMazeDFS(0, 0);
            addWalls();
        }
    }

    public void displayGrid() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == start) {
                    System.out.print("S  ");
                } else if (grid[i][j] == end) {
                    System.out.print("E  ");
                } else {
                    System.out.print(grid[i][j] + "  ");
                }
            }
            System.out.println();
        }
    }
    public int getSize() {
        return size;
    }

    public Node getStart() {
        return start;
    }

    public Node getEnd() {
        return end;
    }

    public void setStart(int x, int y) {
        this.start = grid[x][y];
        start.isWall = false;
    }

    public void setEnd(int x, int y) {
        this.end = grid[x][y];
        end.isWall = false;
    }

    public Node getNode(int x, int y) {
        if (isValid(x, y)) {
            return grid[x][y];
        }
        return null;
    }


    public int getHeight() {
        return size;
    }

    public int getWidth() {
        return size;
    }

    public Node getCell(int x, int y) {
        if (isValid(x, y)) {
            return grid[x][y];
        }
        return null;
    }




}
