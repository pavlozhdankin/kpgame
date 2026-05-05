package sk.tuke.gamestudio.game.tetravex.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FieldTest {
    @Test
    public void testFieldInitialization() {
        Field field = new Field(2, 2);
        assertEquals(4, field.getInventory().size(), "Inventory should have 4 tiles for 2x2 field");
        assertEquals(GameState.PLAYING, field.getState(), "Initial state should be PLAYING");
    }
}