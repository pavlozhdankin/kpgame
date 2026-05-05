package sk.tuke.gamestudio.game.tetravex;

import sk.tuke.gamestudio.game.tetravex.core.Field;
import sk.tuke.gamestudio.game.tetravex.consoleui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        Field field = new Field(2, 2);
        ConsoleUI ui = new ConsoleUI(field);
        ui.play();
    }
}

// 3A0 2A1 0B0 0B1