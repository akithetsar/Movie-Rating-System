package student;

import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_RatingsOperations implements RatingsOperations {

    @Override
    public boolean addRating(Integer userId, Integer movieId, Integer score) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null || score == null) {
            return false;
        }

        if (score < 1 || score > 10) {
            return false;
        }

        if (ratingExists(userId, movieId)) {
            return false;
        }

        String sql = "INSERT INTO Rating (UserId, MovieId, RatingValue) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);
            statement.setInt(3, score);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                // Call the reward procedure after successfully adding a rating
                callRewardProcedure(userId, movieId);
                return true;
            }
        } catch (SQLException e) {
            // The trigger might have blocked the rating
            System.err.println("Error adding rating (might be blocked by trigger)");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            // Return false if trigger blocks the rating
            return false;
        }

        return false;
    }

    @Override
    public boolean updateRating(Integer userId, Integer movieId, Integer newScore) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null || newScore == null) {
            return false;
        }

        // Validate score range (1-10)
        if (newScore < 1 || newScore > 10) {
            return false;
        }

        // Check if rating exists
        if (!ratingExists(userId, movieId)) {
            return false;
        }

        String sql = "UPDATE Rating SET RatingValue = ? WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newScore);
            statement.setInt(2, userId);
            statement.setInt(3, movieId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        } catch (SQLException e) {
            // The trigger might have blocked the update
            System.err.println("Error updating rating (might be blocked by trigger)");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean removeRating(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return false;
        }

        // Check if rating exists
        if (!ratingExists(userId, movieId)) {
            return false;
        }

        String sql = "DELETE FROM Rating WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error removing rating");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Integer getRating(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return null;
        }

        String sql = "SELECT RatingValue FROM Rating WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("RatingValue");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rating");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer userId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || userId == null) {
            return movieIds;
        }

        String sql = "SELECT MovieId FROM Rating WHERE UserId = ? ORDER BY MovieId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("MovieId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rated movies by user");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> userIds = new ArrayList<>();

        if (connection == null || movieId == null) {
            return userIds;
        }

        String sql = "SELECT UserId FROM Rating WHERE MovieId = ? ORDER BY UserId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    userIds.add(resultSet.getInt("UserId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting users who rated movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return userIds;
    }

    // ========== HELPER METHODS ==========

    private boolean ratingExists(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM Rating WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Calls the stored procedure SP_REWARD_USER_ON_RATING
     * This rewards users for rating poorly-rated movies in their favorite genres
     */
    private void callRewardProcedure(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return;
        }

        String sql = "{CALL SP_REWARD_USER_ON_RATING(?, ?)}";

        try (CallableStatement statement = connection.prepareCall(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            statement.execute();
        } catch (SQLException e) {
            System.err.println("Error calling reward procedure");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            // Don't propagate the error - reward is optional
        }
    }
}