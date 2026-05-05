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
        ratingService.setRating(new Rating("tetravex", playerName, value, new Date()));
        return "redirect:/tetravex";
    }

    private void fillModel(Model model) {
        model.addAttribute("scores", scoreService.getTopScores("tetravex"));
        model.addAttribute("comments", commentService.getComments("tetravex"));
        model.addAttribute("averageRating", ratingService.getAverageRating("tetravex"));
        model.addAttribute("isSolved", field.isSolved());
        model.addAttribute("playerName", playerName);
    }

    public String getHtmlField() {
        StringBuilder sb = new StringBuilder();


        sb.append("<table style='margin: 0 auto; border-collapse: separate; border-spacing: 10px;'>");
        for (int row = 0; row < field.getRows(); row++) {
            sb.append("<tr>");
            for (int col = 0; col < field.getCols(); col++) {
                var tile = field.getTile(row, col);
                sb.append("<td>");
                if (tile != null) {
                    sb.append("<div class='tile'>");
                    sb.append("<div class='t'>" + tile.getTop() + "</div>");
                    sb.append("<div class='r'>" + tile.getRight() + "</div>");
                    sb.append("<div class='b'>" + tile.getBottom() + "</div>");
                    sb.append("<div class='l'>" + tile.getLeft() + "</div>");
                    sb.append("</div>");
                } else {
                    sb.append("<div class='empty'>[ ]</div>");
                }
                sb.append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</table>");


        sb.append("<h3 style='margin-top:20px;'>Inventár dlaždíc</h3>");
        sb.append("<div style='display: flex; gap: 15px; justify-content: center; flex-wrap: wrap;'>");
        var inventory = field.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            var tile = inventory.get(i);
            sb.append("<div style='text-align:center; border: 1px solid #ddd; padding: 10px; border-radius: 8px;'>");
            sb.append("<span style='font-weight:bold; color:#3498db;'>ID: " + i + "</span>");
            sb.append("<div class='tile' style='width:60px; height:60px; font-size:0.9em; margin-top:5px;'>");
            sb.append("<div class='t'>" + tile.getTop() + "</div>");
            sb.append("<div class='r'>" + tile.getRight() + "</div>");
            sb.append("<div class='b'>" + tile.getBottom() + "</div>");
            sb.append("<div class='l'>" + tile.getLeft() + "</div>");
            sb.append("</div>");
            sb.append("</div>");
        }
        sb.append("</div>");

        return sb.toString();
    }
}