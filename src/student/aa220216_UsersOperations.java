package student;

import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_UsersOperations implements UsersOperations {

    @Override
    public Integer addUser(String username) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || username == null) {
            return null;
        }

        if (doesUserExist(username)) {
            return null;
        }

        String sql = "INSERT INTO [User] (Username, AwardCount) VALUES (?, 0)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding user");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer updateUser(Integer id, String newUsername) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null || newUsername == null) {
            return null;
        }

        String sql = "UPDATE [User] SET Username = ? WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newUsername);
            statement.setInt(2, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error updating user");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer removeUser(Integer id) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null) {
            return null;
        }

        String deleteRatings = "DELETE FROM Rating WHERE UserId = ?";
        String deleteWatchList = "DELETE FROM WatchList WHERE UserId = ?";
        String deleteUser = "DELETE FROM [User] WHERE Id = ?";

        try {
            try (PreparedStatement statement = connection.prepareStatement(deleteRatings)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteWatchList)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteUser)) {
                statement.setInt(1, id);

                int affectedRows = statement.executeUpdate();

                if (affectedRows > 0) {
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error removing user");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean doesUserExist(String username) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || username == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM [User] WHERE Username = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if user exists");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Integer getUserId(String username) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || username == null) {
            return null;
        }

        String sql = "SELECT Id FROM [User] WHERE Username = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("Id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting user ID");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Integer> getAllUserIds() {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> userIds = new ArrayList<>();

        if (connection == null) {
            return userIds;
        }

        String sql = "SELECT Id FROM [User] ORDER BY Id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                userIds.add(resultSet.getInt("Id"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all user IDs");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return userIds;
    }

    @Override
    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer userId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> recommendedMovies = new ArrayList<>();

        if (connection == null || userId == null) {
            return recommendedMovies;
        }

        String sql =
                "WITH FavoriteGenres AS ( " +
                        "    SELECT DISTINCT mg.GenreId " +
                        "    FROM Rating r " +
                        "    INNER JOIN MovieGenre mg ON r.MovieId = mg.MovieId " +
                        "    WHERE r.UserId = ? " +
                        "    GROUP BY mg.GenreId " +
                        "    HAVING AVG(CAST(r.RatingValue AS DECIMAL(10,3))) >= 8.0 " +
                        "), " +
                        "MovieStats AS ( " +
                        "    SELECT m.Id, " +
                        "           COUNT(r.Id) AS RatingCount, " +
                        "           ISNULL(AVG(CAST(r.RatingValue AS DECIMAL(10,3))), 0) AS AvgRating " +
                        "    FROM Movie m " +
                        "    LEFT JOIN Rating r ON m.Id = r.MovieId " +
                        "    GROUP BY m.Id " +
                        ") " +
                        "SELECT m.Id, ms.AvgRating " +
                        "FROM Movie m " +
                        "INNER JOIN MovieGenre mg ON m.Id = mg.MovieId " +
                        "INNER JOIN FavoriteGenres fg ON mg.GenreId = fg.GenreId " +
                        "INNER JOIN MovieStats ms ON m.Id = ms.Id " +
                        "WHERE m.Id NOT IN (SELECT MovieId FROM Rating WHERE UserId = ?) " +
                        "  AND m.Id NOT IN (SELECT MovieId FROM WatchList WHERE UserId = ?) " +
                        "  AND ( " +
                        "      (ms.RatingCount >= 4 AND ms.AvgRating >= 7.5) " +
                        "      OR (ms.RatingCount > 0 AND ms.RatingCount < 4 AND ms.AvgRating >= 9.0) " +
                        "  ) " +
                        "GROUP BY m.Id, ms.AvgRating " +
                        "ORDER BY ms.AvgRating DESC, m.Id ASC";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, userId);
            statement.setInt(3, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    recommendedMovies.add(resultSet.getInt("Id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting recommended movies");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return recommendedMovies;
    }

    @Override
    public Integer getRewards(Integer userId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null) {
            return 0;
        }

        String sql = "SELECT AwardCount FROM [User] WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("AwardCount");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rewards");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public List<String> getThematicSpecializations(Integer userId) {
        Connection connection = DB.getInstance().getConnection();
        List<String> specializations = new ArrayList<>();

        if (connection == null || userId == null) {
            return specializations;
        }

        String sql =
                "SELECT t.Name " +
                        "FROM Rating r " +
                        "INNER JOIN MovieTag mt ON r.MovieId = mt.MovieId " +
                        "INNER JOIN Tag t ON mt.TagId = t.Id " +
                        "WHERE r.UserId = ? AND r.RatingValue >= 8 " +
                        "GROUP BY t.Id, t.Name " +
                        "HAVING COUNT(*) >= 2 " +
                        "ORDER BY t.Name";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    specializations.add(resultSet.getString("Name"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting thematic specializations");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return specializations;
    }

    @Override
    public String getUserDescription(Integer userId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || userId == null) {
            return "undefined";
        }

        String sql =
                "SELECT " +
                        "    COUNT(DISTINCT r.MovieId) AS RatingCount, " +
                        "    COUNT(DISTINCT mt.TagId) AS TagCount " +
                        "FROM Rating r " +
                        "LEFT JOIN MovieTag mt ON r.MovieId = mt.MovieId " +
                        "WHERE r.UserId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int ratingCount = resultSet.getInt("RatingCount");
                    int tagCount = resultSet.getInt("TagCount");

                    if (ratingCount < 10) {
                        return "undefined";
                    } else if (tagCount >= 10) {
                        return "curious";
                    } else {
                        return "focused";
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting user description");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return "undefined";
    }
}