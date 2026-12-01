package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import conexao.Conexao;
import modelo.Dialogo;
import modelo.Npc;

public class DialogoDAO {

    // Insere no MYSQL

    public void inserir(Dialogo dialogo) {
        String sql = "INSERT INTO Dialogo (idDialogo, texto, NPCIdNPC) VALUES (?, ?, ?)";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, dialogo.getIdDialogo());
            stmt.setString(2, dialogo.getTexto());

            if (dialogo.getNpc() != null) {
                stmt.setInt(3, dialogo.getNpc().getIdNpc());
            } else {
                stmt.setNull(3, Types.INTEGER); // salva como null no SQL caso não tenha NPC
            }

            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Deu erro ao inserir o dialogo: " + e.getMessage());
        }
    }

    // Consulta no MYSQL

    public List<Dialogo> listarTodos() {
        List<Dialogo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Dialogo";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Dialogo d = new Dialogo();
                d.setIdDialogo(rs.getInt("idDialogo"));
                d.setTexto(rs.getString("texto"));

                //olha se NPCIdNPC não é NULL antes de reconstruir o objeto Npc
                int idNpc = rs.getInt("NPCIdNPC");
                if (!rs.wasNull()) {
                    Npc npc = new Npc();
                    npc.setIdNpc(idNpc);
                    d.setNpc(npc);
                } else {
                    d.setNpc(null);
                }

                lista.add(d);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar Diálogos: " + e.getMessage());
        }
        return lista;
    }
}
