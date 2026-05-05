package sk.tuke.gamestudio.game.tetravex.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.game.tetravex.core.Field;
import sk.tuke.gamestudio.game.tetravex.entity.Comment;
import sk.tuke.gamestudio.game.tetravex.entity.Rating;
import sk.tuke.gamestudio.game.tetravex.entity.Score;
import sk.tuke.gamestudio.game.tetravex.service.CommentService;
import sk.tuke.gamestudio.game.tetravex.service.RatingService;
import sk.tuke.gamestudio.game.tetravex.service.ScoreService;

import java.util.Date;

@Controller
@RequestMapping("/tetravex")
@Scope(WebApplicationContext.SCOPE_SESSION)
public class TetravexController {

    @Autowired
    private ScoreService scoreService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private RatingService ratingService;

    private Field field = new Field(2, 2);
    private String playerName = "Anonym";

    @GetMapping
    public String tetravex(@RequestParam(required = false) String move,
                           @RequestParam(required = false) String name,
                           Model model) {


        if (name != null && !name.trim().isEmpty()) {
            this.playerName = name;
        }


        if (move != null && move.length() >= 3) {
            try {
                int index = Character.getNumericValue(move.charAt(0));
                int row = move.toUpperCase().charAt(1) - 'A';
                int col = Character.getNumericValue(move.charAt(2));
                field.placeTile(index, row, col);
            } catch (Exception e) {
                System.err.println("Chyba pri spracovaní ťahu: " + e.getMessage());
            }
        }


        if (field.isSolved()) {
            scoreService.addScore(new Score("tetravex", playerName, field.getScore(), new Date()));
        }

        fillModel(model);
        return "tetravex";
    }

    @GetMapping("/new")
    public String newGame() {
        this.field = new Field(2, 2);
        return "redirect:/tetravex";
    }

    @PostMapping("/comment")
    public String addComment(String comment) {
        if (comment != null && !comment.trim().isEmpty()) {
            commentService.addComment(new Comment("tetravex", playerName, comment, new Date()));
        }
        return "redirect:/tetravex";
    }

    @GetMapping("/rating")
    public String setRating(@RequestParam int value) {
        if (value >= 1 && value <= 5) {
            ratingService.setRating(new Rating("tetravex", playerName, value, new Date()));
        }
        return "redirect:/tetravex";
    }

    private void fillModel(Model model) {
        model.addAttribute("scores", scoreService.getTopScores("tetravex"));
        model.addAttribute("comments", commentService.getComments("tetravex"));
        model.addAttribute("averageRating", ratingService.getAverageRating("tetravex"));
        model.addAttribute("playerRating", ratingService.getRating("tetravex", playerName));
        model.addAttribute("isSolved", field.isSolved());
        model.addAttribute("playerName", playerName);
    }

    public String getHtmlField() {
        StringBuilder sb = new StringBuilder();

        sb.append("<table class='tile-table'>");
        for (int row = 0; row < field.getRows(); row++) {
            sb.append("<tr>");
            for (int col = 0; col < field.getCols(); col++) {
                var tile = field.getTile(row, col);
                sb.append("<td>");
                if (tile != null) {
                    sb.append("<div class='tile'>");
                    sb.append("<div class='t'>").append(tile.getTop()).append("</div>");
                    sb.append("<div class='r'>").append(tile.getRight()).append("</div>");
                    sb.append("<div class='b'>").append(tile.getBottom()).append("</div>");
                    sb.append("<div class='l'>").append(tile.getLeft()).append("</div>");
                    sb.append("</div>");
                } else {
                    sb.append("<div class='empty'>◻</div>");
                }
                sb.append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</table>");

        sb.append("<h3 style='margin-top:20px;'>📦 Inventár dlaždíc</h3>");
        sb.append("<div class='inventory-container'>");
        var inventory = field.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            var tile = inventory.get(i);
            sb.append("<div class='inventory-item'>");
            sb.append("<div class='inventory-id'>ID: ").append(i).append("</div>");
            sb.append("<div class='tile' style='width:70px; height:70px; font-size:0.85em;'>");
            sb.append("<div class='t'>").append(tile.getTop()).append("</div>");
            sb.append("<div class='r'>").append(tile.getRight()).append("</div>");
            sb.append("<div class='b'>").append(tile.getBottom()).append("</div>");
            sb.append("<div class='l'>").append(tile.getLeft()).append("</div>");
            sb.append("</div>");
            sb.append("</div>");
        }
        sb.append("</div>");

        return sb.toString();
    }
}