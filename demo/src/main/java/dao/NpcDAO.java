package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import conexao.Conexao;
import modelo.Area;
import modelo.Npc;

public class NpcDAO {

    // Insere no MYSQL

    public void inserir(Npc npc) {
        String sql = "INSERT INTO Npc (idNPC, nome, AreaIdArea) VALUES (?, ?, ?)";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, npc.getIdNpc());
            stmt.setString(2, npc.getNome());
            if (npc.getArea() != null) {
                stmt.setInt(3, npc.getArea().getIdArea());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }

            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Erro ao inserir NPC: " + e.getMessage());
        }
    }

    // Consulta no MySQL
    public List<Npc> listarTodos() {
        List<Npc> lista = new ArrayList<>();
        String sql = "SELECT * FROM Npc";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Npc n = new Npc();
                n.setIdNpc(rs.getInt("idNPC"));
                n.setNome(rs.getString("nome"));

                int idArea = rs.getInt("AreaIdArea");
                if (!rs.wasNull()) {
                    Area area = new Area();
                    area.setIdArea(idArea);
                    n.setArea(area);
                } else {
                    n.setArea(null);
                }

                lista.add(n);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar NPCs: " + e.getMessage());
        }
        return lista;
    }
}
