package sk.tuke.gamestudio.game.tetravex.service;

import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.tetravex.entity.Score;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

public class ScoreServiceTest {
    private ScoreService scoreService = new ScoreServiceJDBC(); // Или ScoreServiceJDBC

    @Test
    public void testReset() {
        scoreService.reset();
        assertEquals(0, scoreService.getTopScores("tetravex").size());
    }

    @Test
    public void testAddScore() {
        scoreService.reset();
        Score score = new Score("tetravex", "Player1", 100, new Date());
        scoreService.addScore(score);

        var scores = scoreService.getTopScores("tetravex");
        assertEquals(1, scores.size());
        assertEquals("Player1", scores.get(0).getPlayer());
        assertEquals(100, scores.get(0).getPoints());
    }
}