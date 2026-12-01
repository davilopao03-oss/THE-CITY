package dao;

import modelo.SaveGame;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import conexao.Conexao;

public class SaveGameDAO {

    // idSave == 0: cria um save novo. idSave > 0: sobrescreve aquele save.
    public void salvar(SaveGame s) throws SQLException {
        if (s.getIdSave() == 0) {
            String sql = "INSERT INTO SaveGame (idAreaAtual, AreaIdArea, posicaoX, posicaoY, hpMaxAtual, "
                    + "luzMaxAtual, PosturaMaxAtual, FixerGradeAtual, LivrosIdLivro) "
                    + "VALUES (?,?,?,?,?,?,?,?,?)";
            try (Connection c = Conexao.conectar();
                    PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                preencher(ps, s);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        s.setIdSave(rs.getInt(1)); // devolve o id gerado para o objeto
                    }
                }
            }
        } else {
            String sql = "UPDATE SaveGame SET idAreaAtual=?, AreaIdArea=?, posicaoX=?, posicaoY=?, "
                    + "hpMaxAtual=?, luzMaxAtual=?, PosturaMaxAtual=?, FixerGradeAtual=?, LivrosIdLivro=?, "
                    + "dataSave=CURRENT_TIMESTAMP WHERE idSave=?";
            try (Connection c = Conexao.conectar();
                    PreparedStatement ps = c.prepareStatement(sql)) {
                preencher(ps, s);
                ps.setInt(10, s.getIdSave());
                ps.executeUpdate();
            }
        }
    }

    // do mais recente para o mais antigo (o primeiro da lista é o do "Continue")
    public List<SaveGame> listarTodos() throws SQLException {
        List<SaveGame> lista = new ArrayList<>();
        String sql = "SELECT * FROM SaveGame ORDER BY dataSave DESC, idSave DESC";
        try (Connection c = Conexao.conectar();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        }
        return lista;
    }

    // devolve o save mais recente, ou null se não existir nenhum
    public SaveGame buscarUltimo() throws SQLException {
        String sql = "SELECT * FROM SaveGame ORDER BY dataSave DESC, idSave DESC LIMIT 1";
        try (Connection c = Conexao.conectar();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return montar(rs);
            }
        }
        return null;
    }

    public void excluir(int idSave) throws SQLException {
        String sql = "DELETE FROM SaveGame WHERE idSave=?";
        try (Connection c = Conexao.conectar();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idSave);
            ps.executeUpdate();
        }
    }

    // preenche os 9 primeiros "?" (iguais no INSERT e no UPDATE)
    private void preencher(PreparedStatement ps, SaveGame s) throws SQLException {
        ps.setInt(1, s.getIdAreaAtual());
        ps.setInt(2, s.getIdAreaAtual()); // AreaIdArea recebe o mesmo valor
        ps.setInt(3, s.getPosicaoX());
        ps.setInt(4, s.getPosicaoY());
        ps.setInt(5, s.getHpMaxAtual());
        ps.setInt(6, s.getLuzMaxAtual());
        ps.setInt(7, s.getPosturaMaxAtual());
        ps.setString(8, s.getFixerGradeAtual());
        if (s.getLivro() == null) {
            ps.setNull(9, Types.INTEGER);
        } else {
            ps.setInt(9, s.getLivro().getIdLivro()); // ajuste o nome do getter da sua classe Livros
        }
    }

    private SaveGame montar(ResultSet rs) throws SQLException {
        SaveGame s = new SaveGame();
        s.setIdSave(rs.getInt("idSave"));
        s.setDataSave(rs.getTimestamp("dataSave"));
        s.setIdAreaAtual(rs.getInt("idAreaAtual"));
        s.setPosicaoX(rs.getInt("posicaoX"));
        s.setPosicaoY(rs.getInt("posicaoY"));
        s.setHpMaxAtual(rs.getInt("hpMaxAtual"));
        s.setLuzMaxAtual(rs.getInt("luzMaxAtual"));
        s.setPosturaMaxAtual(rs.getInt("PosturaMaxAtual"));
        s.setFixerGradeAtual(rs.getString("FixerGradeAtual"));
        return s;
    }
}