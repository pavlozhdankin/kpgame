package sk.tuke.gamestudio.game.tetravex.service;

import sk.tuke.gamestudio.game.tetravex.entity.Rating;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

@Transactional
public class RatingServiceJPA implements RatingService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void setRating(Rating rating) {
        Rating existingRating = null;
        try {
            existingRating = (Rating) entityManager.createNamedQuery("Rating.getRating")
                    .setParameter("game", rating.getGame())
                    .setParameter("player", rating.getPlayer())
                    .getSingleResult();
        } catch (Exception e) {

        }

        if (existingRating == null) {
            entityManager.persist(rating);
        } else {
            existingRating.setRating(rating.getRating());
            existingRating.setRatedOn(rating.getRatedOn());
        }
    }

    @Override
    public int getAverageRating(String game) {
        Double avg = (Double) entityManager.createNamedQuery("Rating.getAverageRating")
                .setParameter("game", game)
                .getSingleResult();
        return avg != null ? (int) Math.round(avg) : 0;
    }

    @Override
    public int getRating(String game, String player) {
        try {
            Rating r = (Rating) entityManager.createNamedQuery("Rating.getRating")
                    .setParameter("game", game)
                    .setParameter("player", player)
                    .getSingleResult();
            return r.getRating();
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public void reset() {
        entityManager.createNamedQuery("Rating.resetRatings").executeUpdate();
    }
}