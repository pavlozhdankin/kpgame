package sk.tuke.gamestudio.game.tetravex.service;

import sk.tuke.gamestudio.game.tetravex.entity.Rating;
import java.sql.*;

public class RatingServiceJDBC implements RatingService {
    public static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    public static final String USER = "postgres";
    public static final String PASSWORD = "12345qwert";

    @Override
    public void setRating(Rating rating) throws RatingException {
        // Логика по заданию: если (game, player) уже есть, то UPDATE
        String sql = "INSERT INTO rating (game, player, rating, rated_on) VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (game, player) DO UPDATE SET rating = EXCLUDED.rating, rated_on = EXCLUDED.rated_on";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rating.getGame());
            ps.setString(2, rating.getPlayer());
            ps.setInt(3, rating.getRating());
            ps.setTimestamp(4, new Timestamp(rating.getRatedOn().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RatingException("Error setting rating", e);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement("SELECT AVG(rating) FROM rating WHERE game = ?")) {
            ps.setString(1, game);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return (int) Math.round(rs.getDouble(1));
            }
        } catch (SQLException e) {
            throw new RatingException("Error getting average rating", e);
        }
        return 0;
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement("SELECT rating FROM rating WHERE game = ? AND player = ?")) {
            ps.setString(1, game);
            ps.setString(2, player);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RatingException("Error getting rating", e);
        }
        return 0;
    }

    @Override
    public void reset() throws RatingException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM rating");
        } catch (SQLException e) {
            throw new RatingException("Error resetting ratings", e);
        }
    }
}