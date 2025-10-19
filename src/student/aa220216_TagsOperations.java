package student;

import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_TagsOperations implements TagsOperations {

    @Override
    public Integer addTag(Integer movieId, String tag) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || tag == null) {
            return null;
        }

        // Check if movie exists
        if (!movieExists(movieId)) {
            return null;
        }

        // Check if the tag already exists for this movie
        if (hasTag(movieId, tag)) {
            return null;
        }

        try {
            // First, ensure the tag exists in the Tag table
            Integer tagId = getOrCreateTagId(tag);

            if (tagId == null) {
                return null;
            }

            // Now add the association in MovieTag
            String sql = "INSERT INTO MovieTag (MovieId, TagId) VALUES (?, ?)";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, movieId);
                statement.setInt(2, tagId);

                int affectedRows = statement.executeUpdate();

                if (affectedRows > 0) {
                    return movieId;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding tag to movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer removeTag(Integer movieId, String tag) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || tag == null) {
            return null;
        }

        // Check if the association exists
        if (!hasTag(movieId, tag)) {
            return null;
        }

        // Get the tag ID
        Integer tagId = getTagIdByName(tag);

        if (tagId == null) {
            return null;
        }

        String sql = "DELETE FROM MovieTag WHERE MovieId = ? AND TagId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setInt(2, tagId);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return movieId;
            }
        } catch (SQLException e) {
            System.err.println("Error removing tag from movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public int removeAllTagsForMovie(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null) {
            return 0;
        }

        String sql = "DELETE FROM MovieTag WHERE MovieId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

            return statement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error removing all tags for movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public boolean hasTag(Integer movieId, String tag) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || tag == null) {
            return false;
        }

        String sql =
                "SELECT COUNT(*) " +
                        "FROM MovieTag mt " +
                        "INNER JOIN Tag t ON mt.TagId = t.Id " +
                        "WHERE mt.MovieId = ? AND t.Name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setString(2, tag);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if movie has tag");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<String> getTagsForMovie(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();
        List<String> tags = new ArrayList<>();

        if (connection == null || movieId == null) {
            return tags;
        }

        String sql =
                "SELECT t.Name " +
                        "FROM MovieTag mt " +
                        "INNER JOIN Tag t ON mt.TagId = t.Id " +
                        "WHERE mt.MovieId = ? " +
                        "ORDER BY t.Name";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tags.add(resultSet.getString("Name"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting tags for movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return tags;
    }

    @Override
    public List<Integer> getMovieIdsByTag(String tag) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || tag == null) {
            return movieIds;
        }

        String sql =
                "SELECT mt.MovieId " +
                        "FROM MovieTag mt " +
                        "INNER JOIN Tag t ON mt.TagId = t.Id " +
                        "WHERE t.Name = ? " +
                        "ORDER BY mt.MovieId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tag);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("MovieId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting movie IDs by tag");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<String> getAllTags() {
        Connection connection = DB.getInstance().getConnection();
        List<String> tags = new ArrayList<>();

        if (connection == null) {
            return tags;
        }

        String sql = "SELECT Name FROM Tag ORDER BY Name";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tags.add(resultSet.getString("Name"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all tags");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return tags;
    }

    // ========== HELPER METHODS ==========

    /**
     * Gets the tag ID for a given tag name. If the tag doesn't exist, creates it.
     */
    private Integer getOrCreateTagId(String tag) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || tag == null) {
            return null;
        }

        Integer tagId = getTagIdByName(tag);

        if (tagId != null) {
            return tagId;
        }

        String sql = "INSERT INTO Tag (Name) VALUES (?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, tag);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating tag");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Gets the tag ID for a given tag name.
     */
    private Integer getTagIdByName(String tag) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || tag == null) {
            return null;
        }

        String sql = "SELECT Id FROM Tag WHERE Name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tag);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("Id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Checks if a movie exists in the database.
     */
    private boolean movieExists(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM Movie WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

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
}