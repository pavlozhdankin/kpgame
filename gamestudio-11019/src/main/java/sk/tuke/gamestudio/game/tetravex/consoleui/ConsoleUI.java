package sk.tuke.gamestudio.game.tetravex.consoleui;

import org.springframework.beans.factory.annotation.Autowired;
import sk.tuke.gamestudio.game.tetravex.core.Field;
import sk.tuke.gamestudio.game.tetravex.core.GameState;
import sk.tuke.gamestudio.game.tetravex.core.Tile;
import sk.tuke.gamestudio.game.tetravex.entity.Comment;
import sk.tuke.gamestudio.game.tetravex.entity.Rating;
import sk.tuke.gamestudio.game.tetravex.entity.Score;
import sk.tuke.gamestudio.game.tetravex.service.*;

import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUI {
    private final Field field;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RatingService ratingService;

    private final Scanner scanner = new Scanner(System.in);
    private static final Pattern INPUT_PATTERN = Pattern.compile("(\\d)([A-Z])(\\d)");

    // ИСПРАВЛЕНО: Теперь конструктор действительно сохраняет поле
    public ConsoleUI(Field field) {
        this.field = field;
    }

    public void play() {
        // ИСПРАВЛЕНО: Убрана лишняя строка this.field = field, так как поле уже в конструкторе
        do {
            show();
            handleInput();
        } while (field.getState() == GameState.PLAYING);

        show();

        if (field.getState() == GameState.SOLVED) {
            System.out.println("Solved!");

            try {
                Score score = new Score("tetravex", System.getProperty("user.name"), field.getScore(), new Date());
                scoreService.addScore(score);

                System.out.println("\n--- TOP 10 SCORES ---");
                List<Score> topScores = scoreService.getTopScores("tetravex");
                for (int i = 0; i < topScores.size(); i++) {
                    Score s = topScores.get(i);
                    System.out.printf("%d. %s: %d (at %s)%n", i + 1, s.getPlayer(), s.getPoints(), s.getPlayedOn());
                }
            } catch (ScoreException e) {
                System.err.println("Error saving score: " + e.getMessage());
            }

            handleRatingAndComment();
        }
    }

    private void handleRatingAndComment() {
        System.out.println("\nPlease rate the game (1-5):");
        try {
            int ratingValue = Integer.parseInt(scanner.nextLine());
            ratingService.setRating(new Rating("tetravex", System.getProperty("user.name"), ratingValue, new Date()));
            System.out.println("Average rating: " + ratingService.getAverageRating("tetravex"));
        } catch (Exception e) {
            System.out.println("Invalid rating format or service error.");
        }

        System.out.println("Enter your comment:");
        String commentText = scanner.nextLine();
        if (commentText != null && !commentText.trim().isEmpty()) {
            try {
                commentService.addComment(new Comment("tetravex", System.getProperty("user.name"), commentText, new Date()));
                System.out.println("Comment saved.");
            } catch (CommentException e) {
                System.err.println("Error saving comment: " + e.getMessage());
            }
        }
    }

    private void show() {
        System.out.println("\nInventory:");
        List<Tile> inventory = field.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            Tile t = inventory.get(i);
            if (t != null) {
                System.out.printf("[%d: T%d R%d B%d L%d] ", i, t.getTop(), t.getRight(), t.getBottom(), t.getLeft());
            }
        }

        System.out.print("\n\n    ");
        for (int c = 0; c < field.getSize(); c++) System.out.printf("  %d  ", c);
        System.out.println("\n    " + "-".repeat(field.getSize() * 5));

        for (int r = 0; r < field.getSize(); r++) {
            System.out.printf("%s | ", (char)('A' + r));
            for (int c = 0; c < field.getSize(); c++) {
                Tile t = field.getTile(r, c);
                if (t == null) {
                    System.out.print("[   ] ");
                } else {
                    System.out.printf("[%d%d%d%d] ", t.getTop(), t.getRight(), t.getBottom(), t.getLeft());
                }
            }
            System.out.println();
        }
    }

    private void handleInput() {
        System.out.print("\nEnter move (e.g. 0A1) or X: ");
        String input = scanner.nextLine().trim().toUpperCase();

        if ("X".equals(input)) System.exit(0);

        Matcher matcher = INPUT_PATTERN.matcher(input);
        if (matcher.matches()) {
            int tileIdx = Integer.parseInt(matcher.group(1));
            int row = matcher.group(2).charAt(0) - 'A';
            int col = Integer.parseInt(matcher.group(3));

            if (tileIdx < field.getInventory().size() && row >= 0 && row < field.getSize() && col >= 0 && col < field.getSize()) {
                field.placeTile(tileIdx, row, col);
            } else {
                System.out.println("Out of bounds or invalid tile index!");
            }
        } else {
            System.out.println("Invalid input! Use format like 0A1");
        }
    }
}