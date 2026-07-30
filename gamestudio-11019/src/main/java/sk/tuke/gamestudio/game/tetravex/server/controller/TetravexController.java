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

import java.util.*;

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
    public String tetravex(@RequestParam(required = false) String name, Model model) {
        if (name != null && !name.trim().isEmpty()) {
            this.playerName = name;
        }
        fillModel(model);
        return "tetravex";
    }

    @GetMapping("/new")
    public String newGame(@RequestParam(required = false, defaultValue = "2") int size) {
        if (size < 2 || size > 4) size = 2;
        this.field = new Field(size, size);
        return "redirect:/tetravex";
    }

    @PostMapping("/comment")
    @ResponseBody
    public Map<String, Object> addComment(@RequestParam String comment) {
        Map<String, Object> response = new HashMap<>();
        if (comment != null && !comment.trim().isEmpty()) {
            commentService.addComment(new Comment("tetravex", playerName, comment, new Date()));
            response.put("success", true);
            response.put("player", playerName);
            response.put("comment", comment);
        } else {
            response.put("success", false);
        }
        return response;
    }

    @PostMapping("/rating")
    @ResponseBody
    public Map<String, Object> setRating(@RequestParam int value) {
        Map<String, Object> response = new HashMap<>();
        if (value >= 1 && value <= 5) {
            ratingService.setRating(new Rating("tetravex", playerName, value, new Date()));
            response.put("success", true);
        } else {
            response.put("success", false);
        }
        response.put("averageRating", ratingService.getAverageRating("tetravex"));
        response.put("playerRating", ratingService.getRating("tetravex", playerName));
        return response;
    }

    @PostMapping("/place")
    @ResponseBody
    public Map<String, Object> placeTile(@RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            int index = body.get("index");
            int row = body.get("row");
            int col = body.get("col");
            field.placeTile(index, row, col);
            boolean solved = field.isSolved();
            if (solved) {
                scoreService.addScore(new Score("tetravex", playerName, field.getScore(), new Date()));
            }
            response.put("success", true);
            response.put("solved", solved);
            response.put("score", field.getScore());
            response.put("fieldHtml", getHtmlField());
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @PostMapping("/remove")
    @ResponseBody
    public Map<String, Object> removeTile(@RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            int row = body.get("row");
            int col = body.get("col");
            field.removeTile(row, col);
            response.put("success", true);
            response.put("fieldHtml", getHtmlField());
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    private void fillModel(Model model) {
        model.addAttribute("scores", scoreService.getTopScores("tetravex"));
        model.addAttribute("comments", commentService.getComments("tetravex"));
        model.addAttribute("averageRating", ratingService.getAverageRating("tetravex"));
        model.addAttribute("playerRating", ratingService.getRating("tetravex", playerName));
        model.addAttribute("isSolved", field.isSolved());
        model.addAttribute("playerName", playerName);
        model.addAttribute("fieldSize", field.getSize());
        model.addAttribute("gameStartTime", field.getStartTime());
    }

    public String getHtmlField() {
        StringBuilder sb = new StringBuilder();

        sb.append("<table class='tile-table'>");
        for (int row = 0; row < field.getRows(); row++) {
            sb.append("<tr>");
            for (int col = 0; col < field.getCols(); col++) {
                var tile = field.getTile(row, col);
                sb.append("<td class='grid-cell' data-row='").append(row)
                  .append("' data-col='").append(col)
                  .append("' ondragover='Game.allowDrop(event)' ondragleave='Game.dragLeave(event)' ondrop='Game.drop(event)'>");
                if (tile != null) {
                    sb.append("<div class='tile placed-tile' data-row='").append(row)
                      .append("' data-col='").append(col)
                      .append("' onclick='Game.removeTile(").append(row).append(",").append(col).append(")'>");
                    sb.append("<div class='t'>").append(tile.getTop()).append("</div>");
                    sb.append("<div class='r'>").append(tile.getRight()).append("</div>");
                    sb.append("<div class='b'>").append(tile.getBottom()).append("</div>");
                    sb.append("<div class='l'>").append(tile.getLeft()).append("</div>");
                    sb.append("</div>");
                } else {
                    sb.append("<div class='empty drop-zone'>◻</div>");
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
            sb.append("<div class='inventory-item' draggable='true' data-index='").append(i)
              .append("' ondragstart='Game.dragStart(event)'>");
            sb.append("<div class='inventory-id'>ID: ").append(i).append("</div>");
            sb.append("<div class='tile'>");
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