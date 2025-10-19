package student;

import rs.ac.bg.etf.sab.operations.MoviesOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class aa220216_MoviesOperations implements MoviesOperations {

    @Override
    public Integer addMovie(String title, Integer genreId, String director) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || title == null || genreId == null || director == null) {
            return null;
        }

        String insertMovieSql = "INSERT INTO Movie (Title, Director) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(insertMovieSql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, title);
            statement.setString(2, director);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Integer movieId = generatedKeys.getInt(1);

                        String insertGenreSql = "INSERT INTO MovieGenre (MovieId, GenreId) VALUES (?, ?)";
                        try (PreparedStatement genreStatement = connection.prepareStatement(insertGenreSql)) {
                            genreStatement.setInt(1, movieId);
                            genreStatement.setInt(2, genreId);
                            genreStatement.executeUpdate();
                        }

                        return movieId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer updateMovieTitle(Integer id, String newTitle) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null || newTitle == null) {
            return null;
        }

        String sql = "UPDATE Movie SET Title = ? WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newTitle);
            statement.setInt(2, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error updating movie title");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer addGenreToMovie(Integer movieId, Integer genreId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || genreId == null) {
            return null;
        }

        if (!movieExists(movieId)) {
            return null;
        }

        if (!genreExists(genreId)) {
            return null;
        }

        if (isGenreLinkedToMovie(movieId, genreId)) {
            return null;
        }

        String sql = "INSERT INTO MovieGenre (MovieId, GenreId) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setInt(2, genreId);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return movieId;
            }
        } catch (SQLException e) {
            System.err.println("Error adding genre to movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer removeGenreFromMovie(Integer movieId, Integer genreId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || genreId == null) {
            return null;
        }

        if (!isGenreLinkedToMovie(movieId, genreId)) {
            return null;
        }

        String sql = "DELETE FROM MovieGenre WHERE MovieId = ? AND GenreId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setInt(2, genreId);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return movieId;
            }
        } catch (SQLException e) {
            System.err.println("Error removing genre from movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer updateMovieDirector(Integer id, String newDirector) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null || newDirector == null) {
            return null;
        }

        String sql = "UPDATE Movie SET Director = ? WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newDirector);
            statement.setInt(2, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error updating movie director");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer removeMovie(Integer id) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || id == null) {
            return null;
        }

        String deleteGenresSql = "DELETE FROM MovieGenre WHERE MovieId = ?";
        String deleteMovieSql = "DELETE FROM Movie WHERE Id = ?";

        try {
            try (PreparedStatement statement = connection.prepareStatement(deleteGenresSql)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteMovieSql)) {
                statement.setInt(1, id);

                int affectedRows = statement.executeUpdate();

                if (affectedRows > 0) {
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error removing movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Integer> getMovieIds(String title, String director) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || title == null || director == null) {
            return movieIds;
        }

        String sql = "SELECT Id FROM Movie WHERE Title = ? AND Director = ? ORDER BY Id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setString(2, director);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("Id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting movie IDs by title and director");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<Integer> getAllMovieIds() {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null) {
            return movieIds;
        }

        String sql = "SELECT Id FROM Movie ORDER BY Id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                movieIds.add(resultSet.getInt("Id"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all movie IDs");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<Integer> getMovieIdsByGenre(Integer genreId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || genreId == null) {
            return movieIds;
        }

        String sql = "SELECT MovieId FROM MovieGenre WHERE GenreId = ? ORDER BY MovieId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, genreId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("MovieId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting movie IDs by genre");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    @Override
    public List<Integer> getGenreIdsForMovie(Integer movieId) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> genreIds = new ArrayList<>();

        if (connection == null || movieId == null) {
            return genreIds;
        }

        String sql = "SELECT GenreId FROM MovieGenre WHERE MovieId = ? ORDER BY GenreId";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    genreIds.add(resultSet.getInt("GenreId"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting genre IDs for movie");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return genreIds;
    }

    @Override
    public List<Integer> getMovieIdsByDirector(String director) {
        Connection connection = DB.getInstance().getConnection();
        List<Integer> movieIds = new ArrayList<>();

        if (connection == null || director == null) {
            return movieIds;
        }

        String sql = "SELECT Id FROM Movie WHERE Director = ? ORDER BY Id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, director);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    movieIds.add(resultSet.getInt("Id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting movie IDs by director");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }

        return movieIds;
    }

    // ========== HELPER METHODS ==========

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

    private boolean genreExists(Integer genreId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || genreId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM Genre WHERE Id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, genreId);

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

    private boolean isGenreLinkedToMovie(Integer movieId, Integer genreId) {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null || movieId == null || genreId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM MovieGenre WHERE MovieId = ? AND GenreId = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.setInt(2, genreId);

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