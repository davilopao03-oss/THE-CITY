package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/THECITY";
    private static final String USER = "root";
    private static final String PASSWORD = "myS9L-theThumb@";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Erro ao tentar entrar no banco de dados: " + e.getMessage());
            return null;
        }
    }
}