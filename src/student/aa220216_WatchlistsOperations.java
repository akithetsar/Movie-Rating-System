package student;

import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_WatchlistsOperations implements WatchlistsOperations {

    @Override
    public boolean addMovieToWatchlist(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return false;
        }

        if (isMovieInWatchlist(userId, movieId)) {
            return false;
        }

        String sql = "INSERT INTO WatchList (UserId, MovieId) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error adding movie to watchlist");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean removeMovieFromWatchlist(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return false;
        }

        if (!isMovieInWatchlist(userId, movieId)) {
            return false;
        }

        String sql = "DELETE FROM WatchList WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error removing movie from watchlist");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean isMovieInWatchlist(Integer userId, Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null || movieId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM WatchList WHERE UserId = ? AND MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if movie is in watchlist");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<Integer> getMoviesInWatchlist(Integer userId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || userId == null) {
            return movieIds;
        }

        String sql = "SELECT MovieId FROM WatchList WHERE UserId = ? ORDER BY MovieId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("MovieId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting movies in watchlist");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<Integer> getUsersWithMovieInWatchlist(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> userIds = new ArrayList<>();

        if (connection == null || movieId == null) {
            return userIds;
        }

        String sql = "SELECT UserId FROM WatchList WHERE MovieId = ? ORDER BY UserId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    userIds.add(resultSet.getInt("UserId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting users with movie in watchlist");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return userIds;
    }
}