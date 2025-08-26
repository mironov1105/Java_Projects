package DBConnection;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class DBConnector {
    public static void main(String[] args) throws Exception {
        Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/my_site",
                "root", ""
        );

        Statement statement = connection.createStatement();
        ResultSet results = statement.executeQuery("SELECT * FROM users");

        while (results.next()){
            Integer id = results.getInt(1);
            String login = results.getString(2);
            String password = results.getString(3);
            String name = results.getString(4);
            System.out.println(results.getRow() + ". " + id + "\t" + login + "\t" + password);
        }
    }
}
