package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import conexao.Conexao;
import modelo.Area;

public class AreaDAO {

     //Insere no MYSQL

    public void inserir(Area area) {
        String sql = "INSERT INTO area (idArea, AreaNome) VALUES (?, ?)";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, area.getIdArea());
            stmt.setString(2, area.getAreaNome());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao inserir Área: " + e.getMessage());
        }
    }

    //Consulta o MYSQL

    public List<Area> listarTodas() {
        List<Area> lista = new ArrayList<>();
        String sql = "SELECT * FROM Area";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Area a = new Area();
                a.setIdArea(rs.getInt("idArea"));
                a.setAreaNome(rs.getString("AreaNome")); // Match your SQL column name here too
                lista.add(a);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar Areas: " + e.getMessage());
        }
        return lista;
    }
}
