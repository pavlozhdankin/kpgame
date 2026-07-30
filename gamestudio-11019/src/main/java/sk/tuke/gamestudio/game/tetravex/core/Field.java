package sk.tuke.gamestudio.game.tetravex.core;

import java.util.*;

public class Field {
    private final int size;
    private final Tile[][] grid;
    private final List<Tile> inventory;
    private GameState state;
    private long startTime;

    public Field(int size, int i) {
        this.size = size;
        this.grid = new Tile[size][size];
        this.inventory = new ArrayList<>();
        this.state = GameState.PLAYING;
        this.startTime = System.currentTimeMillis();
        generate();
    }

    private void generate() {
        Random rand = new Random();
        int[][] horizontal = new int[size][size + 1];
        int[][] vertical = new int[size + 1][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j <= size; j++) {
                horizontal[i][j] = rand.nextInt(10);
                vertical[j][i] = rand.nextInt(10);
            }
        }

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                inventory.add(new Tile(
                        vertical[r][c],
                        horizontal[r][c + 1],
                        vertical[r + 1][c],
                        horizontal[r][c]
                ));
            }
        }
        Collections.shuffle(inventory);
    }

    public void placeTile(int index, int row, int col) {
        if (state == GameState.PLAYING && grid[row][col] == null && index >= 0 && index < inventory.size()) {
            grid[row][col] = inventory.remove(index);
            updateState();
        }
    }

    public void removeTile(int row, int col) {
        if (state == GameState.PLAYING && grid[row][col] != null) {
            inventory.add(grid[row][col]);
            grid[row][col] = null;
            updateState();
        }
    }

    private void updateState() {
        if (inventory.isEmpty() && isSolved()) {
            state = GameState.SOLVED;
        }
    }

    public boolean isSolved() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Tile t = grid[r][c];
                if (t == null) return false;

                if (c < size - 1) {
                    Tile right = grid[r][c + 1];
                    if (right == null || t.getRight() != right.getLeft()) return false;
                }
                if (r < size - 1) {
                    Tile bottom = grid[r + 1][c];
                    if (bottom == null || t.getBottom() != bottom.getTop()) return false;
                }
            }
        }
        return true;
    }

    public int getScore() {
        if (state != GameState.SOLVED) return 0;
        long seconds = (System.currentTimeMillis() - startTime) / 1000;
        return Math.max(10, (size * size * 100) - (int) seconds * 2);
    }

    public int getSize() { return size; }
    public Tile getTile(int r, int c) { return grid[r][c]; }
    public List<Tile> getInventory() { return inventory; }
    public GameState getState() { return state; }
    public int getRows() { return size; }
    public int getCols() { return size; }
    public long getStartTime() { return startTime; }
}