package dao;

import conexao.Conexao;
import modelo.Inimigo;
import modelo.Passiva;
import modelo.Resistencias;
import modelo.TipoDano;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InimigoDAO {

    public Inimigo buscarPorId(int idInimigo) throws SQLException {
        String sql = "SELECT * FROM Inimigo WHERE idInimigo = ?";
        try (Connection c = Conexao.conectar();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idInimigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Inimigo ini = new Inimigo();
                    ini.setIdInimigo(rs.getInt("idInimigo"));
                    ini.setNome(rs.getString("nome"));
                    ini.setHpMax(rs.getInt("hpMax"));
                    ini.setLuzMax(rs.getInt("LuzMax"));
                    ini.setPostura(rs.getInt("Postura"));
                    ini.setResistencias(carregarResistencias(c, idInimigo));
                    ini.setPassivas(carregarPassivas(c, idInimigo));
                    return ini;
                }
            }
        }
        return null;
    }

    private Resistencias carregarResistencias(Connection c, int idInimigo) throws SQLException {
        Resistencias res = new Resistencias();
        String sql = "SELECT tipoDano, multHp, multStagger FROM ResistenciaInimigo WHERE InimigoIdInimigo = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idInimigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TipoDano tipo = TipoDano.valueOf(rs.getString("tipoDano"));
                    res.setHp(tipo, rs.getFloat("multHp"));
                    res.setStagger(tipo, rs.getFloat("multStagger"));
                }
            }
        }
        return res;
    }

    private List<Passiva> carregarPassivas(Connection c, int idInimigo) throws SQLException {
        List<Passiva> lista = new ArrayList<>();
        String sql = "SELECT p.idPassiva, p.nomeInterno, p.descricao FROM Passiva p "
                + "INNER JOIN inimigoHasPassiva ihp ON ihp.PassivaIdPassiva = p.idPassiva "
                + "WHERE ihp.InimigoIdInimigo = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idInimigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Passiva p = new Passiva();
                    p.setIdPassiva(rs.getInt("idPassiva"));
                    p.setNomeInterno(rs.getString("nomeInterno"));
                    p.setDescricao(rs.getString("descricao"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }
}