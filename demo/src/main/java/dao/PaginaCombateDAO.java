package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import conexao.Conexao;
import modelo.DadoPagina;
import modelo.PaginasCombate;
import modelo.TipoDano;

public class PaginaCombateDAO {

    public List<PaginasCombate> listarTodas() throws SQLException {
        return listar("");
    }

    public List<PaginasCombate> listarIniciais() throws SQLException {
        return listar("WHERE p.inicial = 1 ");
    }

    private List<PaginasCombate> listar(String filtro) throws SQLException {
        String sql = "SELECT p.idPagina, p.nome, p.custo_luz, p.Descricao, p.caminhoImagem, "
                + "d.idDado, d.ordem, d.valorMin, d.valorMax, d.tipoDano "
                + "FROM PaginasCombate p "
                + "LEFT JOIN DadoPagina d ON d.PaginasCombateIdPagina = p.idPagina "
                + filtro
                + "ORDER BY p.idPagina, d.ordem";

        Map<Integer, PaginasCombate> paginas = new LinkedHashMap<>();

        try (Connection c = abrir();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idPagina = rs.getInt("idPagina");

                PaginasCombate pagina = paginas.get(idPagina);
                if (pagina == null) {
                    pagina = new PaginasCombate();
                    pagina.setIdPagina(idPagina);
                    pagina.setNome(rs.getString("nome"));
                    pagina.setCustoLuz(rs.getInt("custo_luz"));
                    pagina.setDescricao(rs.getString("Descricao"));
                    pagina.setCaminhoImagem(rs.getString("caminhoImagem"));
                    paginas.put(idPagina, pagina);
                }

                int idDado = rs.getInt("idDado");
                if (!rs.wasNull()) { // página sem nenhum dado vem com NULL aqui
                    pagina.getDados().add(new DadoPagina(
                            idDado,
                            rs.getInt("ordem"),
                            rs.getInt("valorMin"),
                            rs.getInt("valorMax"),
                            TipoDano.valueOf(rs.getString("tipoDano")),
                            pagina));
                }
            }
        }
        return new ArrayList<>(paginas.values());
    }

    private Connection abrir() throws SQLException {
        Connection c = Conexao.conectar();
        if (c == null) {
            throw new SQLException("Sem conexão com o banco de dados.");
        }
        return c;
    }
}
