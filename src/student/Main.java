package student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        Connection connection = DB.getInstance().getConnection();
        try {
            System.out.println("entry");
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM Movie");
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                System.out.println("while");
                System.out.println(rs.getInt(1)+" | "+rs.getString(2)+" | "+rs.getString(3));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}