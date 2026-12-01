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
import modelo.Danton;
import modelo.Fita;

public class DantonDAO {

    // Insere no MYSQL
    public void inserir(Danton danton) {
        String sql = "INSERT INTO danton (idDanton, hpMax, LuzMax, RankingFixer, PosicaoX, PosicaoY, "
                + "PosturaMax, FitaIdFita, AreaIdArea) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, danton.getIdDanton());
            stmt.setInt(2, danton.getHpMax());
            stmt.setInt(3, danton.getLuzMax());
            stmt.setString(4, danton.getRankingFixer());
            stmt.setInt(5, danton.getPosicaoX());
            stmt.setInt(6, danton.getPosicaoY());
            stmt.setInt(7, danton.getPosturaMax());

            // Já que a fita vai vim so no final do jogo praticamente, eu coloquei como null
            // (caso meu cerebro esqueca de explicar)
            if (danton.getFita() != null) {
                stmt.setInt(10, danton.getFita().getIdFita());
            } else {
                stmt.setNull(10, Types.INTEGER);
            }

            stmt.setInt(11, danton.getArea().getIdArea());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao inserir o Danton: " + e.getMessage());
        }
    }

    // 2. Consulta MYSQL
    public List<Danton> listarTodos() {
        List<Danton> lista = new ArrayList<>();
        String sql = "SELECT * FROM danton";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Danton d = new Danton();
                d.setIdDanton(rs.getInt("idDanton"));
                d.setHpMax(rs.getInt("hpMax"));
                d.setLuzMax(rs.getInt("LuzMax"));
                d.setRankingFixer(rs.getString("RankingFixer"));
                d.setPosicaoX(rs.getInt("PosicaoX"));
                d.setPosicaoY(rs.getInt("PosicaoY"));
                d.setPosturaMax(rs.getInt("PosturaMax"));

                int idFita = rs.getInt("FitaIdFita");
                if (!rs.wasNull()) {
                    Fita f = new Fita();
                    f.setIdFita(idFita);
                    d.setFita(f);
                }

                Area a = new Area();
                a.setIdArea(rs.getInt("AreaIdArea"));
                d.setArea(a);

                lista.add(d);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar Danton: " + e.getMessage());
        }
        return lista;
    }

    // Atualiza o movimento
    public void atualizarPosicao(Danton danton) {
        String sql = "UPDATE danton SET PosicaoX = ?, PosicaoY = ?, AreaIdArea = ? WHERE idDanton = ?";

        try (Connection con = Conexao.conectar();
                PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, danton.getPosicaoX());
            stmt.setInt(2, danton.getPosicaoY());
            stmt.setInt(3, danton.getArea().getIdArea());
            stmt.setInt(4, danton.getIdDanton());

            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar posição do Danton: " + e.getMessage());
        }
    }
}