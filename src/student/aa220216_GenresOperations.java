package student;

import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_GenresOperations implements GenresOperations {

    @Override
    public Integer addGenre(String name) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || name == null) {
            return null;
        }

        // Check if genre already exists
        if (doesGenreExist(name)) {
            return null;
        }

        String sql = "INSERT INTO Genre (Name) VALUES (?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                // Retrieve the auto-generated ID
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding genre");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer updateGenre(Integer id, String newName) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null || newName == null) {
            return null;
        }

        String sql = "UPDATE Genre SET Name = ? WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newName);
            statement.setInt(2, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error updating genre");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer removeGenre(Integer id) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null) {
            return null;
        }

        String sql = "DELETE FROM Genre WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error removing genre");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean doesGenreExist(String name) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || name == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM Genre WHERE Name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if genre exists");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Integer getGenreId(String name) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || name == null) {
            return null;
        }

        String sql = "SELECT Id FROM Genre WHERE Name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("Id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting genre ID");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> genreIds = new ArrayList<>();

        if (connection == null) {
            return genreIds;
        }

        String sql = "SELECT Id FROM Genre ORDER BY Id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                genreIds.add(resultSet.getInt("Id"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all genre IDs");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return genreIds;
    }
}