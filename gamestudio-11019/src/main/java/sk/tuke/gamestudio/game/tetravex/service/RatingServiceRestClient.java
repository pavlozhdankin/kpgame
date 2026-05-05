package sk.tuke.gamestudio.game.tetravex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import sk.tuke.gamestudio.game.tetravex.entity.Rating;

public class RatingServiceRestClient implements RatingService {
    private final String url = "http://localhost:8080/api/rating";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void setRating(Rating rating) {
        restTemplate.postForEntity(url, rating, Rating.class);
    }

    @Override
    public int getAverageRating(String gameName) {
        Integer rating = restTemplate.getForObject(url + "/" + gameName, Integer.class);
        return rating != null ? rating : 0;
    }

    @Override
    public int getRating(String gameName, String playerName) {
        Integer rating = restTemplate.getForObject(url + "/" + gameName + "/" + playerName, Integer.class);
        return rating != null ? rating : 0;
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("Not supported via web service");
    }
}