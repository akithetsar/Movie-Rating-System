package student;

import rs.ac.bg.etf.sab.operations.GeneralOperations;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class aa220216_GeneralOperations implements GeneralOperations {

    @Override
    public void eraseAll() {
        Connection connection = DB.getInstance().getConnection();

        if (connection == null) {
            System.err.println("Failed to get database connection");
            return;
        }

        Statement statement = null;
        boolean autoCommitOriginal = true;

        try {
            autoCommitOriginal = connection.getAutoCommit();
            connection.setAutoCommit(false);

            statement = connection.createStatement();


            statement.execute("DELETE FROM Rating");
            statement.execute("DELETE FROM WatchList");
            statement.execute("DELETE FROM MovieTag");
            statement.execute("DELETE FROM MovieGenre");
            statement.execute("DELETE FROM Tag");
            statement.execute("DELETE FROM Movie");
            statement.execute("DELETE FROM Genre");
            statement.execute("DELETE FROM [User]");

            // Reset identity seeds to 0
            statement.execute("DBCC CHECKIDENT ('Rating', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('WatchList', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('MovieTag', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('MovieGenre', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('Tag', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('Movie', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('Genre', RESEED, 0)");
            statement.execute("DBCC CHECKIDENT ('[User]', RESEED, 0)");

            connection.commit();


        } catch (SQLException e) {
            System.err.println("Error erasing all data");
            System.err.println("Error code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();

            try {
                if (connection != null) {
                    connection.rollback();
                    System.err.println("Transaction rolled back");
                }
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction");
                ex.printStackTrace();
            }
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(autoCommitOriginal);
                }
                if (statement != null) {
                    statement.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing resources");
                e.printStackTrace();
            }
        }
    }
}