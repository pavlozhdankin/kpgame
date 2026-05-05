package sk.tuke.gamestudio.consoleui;

import sk.tuke.gamestudio.game.tetravex.core.Field;
import sk.tuke.gamestudio.game.tetravex.core.GameState;
import sk.tuke.gamestudio.game.tetravex.core.Tile;
import java.util.Scanner;

public class ConsoleUI {
    private final Field field;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(Field field) {
        this.field = field;
    }

    public void play() {
        System.out.println("--- Welcome to Tetravex! ---");
        while (field.getState() == GameState.PLAYING) {
            printField();
            handleInput();
        }
        printField();
        System.out.println("Congratulations! You solved it!");
    }

    private void printField() {
        System.out.println("\nInventory:");
        for (int i = 0; i < field.getInventory().size(); i++) {
            Tile t = field.getInventory().get(i);
            System.out.printf("[%d] (T:%d R:%d B:%d L:%d)  ", i, t.getTop(), t.getRight(), t.getBottom(), t.getLeft());
        }
        System.out.println("\n\nGrid:");
        for (int r = 0; r < field.getSize(); r++) {
            for (int c = 0; c < field.getSize(); c++) {
                Tile t = field.getTile(r, c);
                if (t == null) System.out.print("[ EMPTY ] ");
                else System.out.printf("[%d|%d|%d|%d] ", t.getTop(), t.getRight(), t.getBottom(), t.getLeft());
            }
            System.out.println();
        }
    }

    private void handleInput() {
        System.out.print("\nEnter: index_inventory row col (e.g., 0 0 0): ");
        try {
            int idx = scanner.nextInt();
            int r = scanner.nextInt();
            int c = scanner.nextInt();
            field.placeTile(idx, r, c);
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }
}