package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import conexao.Conexao;
import modelo.PaginaDoJogador;
import modelo.PaginasCombate;

/** Lê e grava as cartas que o jogador possui (e quais estão no baralho) para um save. */
public class ColecaoDAO {

    public List<PaginaDoJogador> carregar(int idSave) throws SQLException {
        // todas as páginas do jogo (com dados), para ligar com as linhas do save
        Map<Integer, PaginasCombate> todas = new HashMap<>();
        for (PaginasCombate p : new PaginaCombateDAO().listarTodas()) {
            todas.put(p.getIdPagina(), p);
        }

        List<PaginaDoJogador> colecao = new ArrayList<>();
        String sql = "SELECT Paginas_Combate_idPagina, quantidade, quantidade_no_deck "
                + "FROM save_game_has_paginas WHERE Save_game_idSave = ? "
                + "ORDER BY Paginas_Combate_idPagina";

        try (Connection c = abrir();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idSave);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PaginasCombate pagina = todas.get(rs.getInt("Paginas_Combate_idPagina"));
                    if (pagina != null) {
                        colecao.add(new PaginaDoJogador(
                                pagina,
                                rs.getInt("quantidade"),
                                rs.getInt("quantidade_no_deck")));
                    }
                }
            }
        }
        return colecao;
    }

    // Apaga o que o save tinha e grava tudo de novo. Se algo falhar, nada muda (rollback).
    public void salvar(int idSave, List<PaginaDoJogador> colecao) throws SQLException {
        try (Connection c = abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement del = c.prepareStatement(
                        "DELETE FROM save_game_has_paginas WHERE Save_game_idSave = ?")) {
                    del.setInt(1, idSave);
                    del.executeUpdate();
                }

                String sql = "INSERT INTO save_game_has_paginas "
                        + "(Save_game_idSave, Paginas_Combate_idPagina, quantidade, quantidade_no_deck) "
                        + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ins = c.prepareStatement(sql)) {
                    for (PaginaDoJogador item : colecao) {
                        ins.setInt(1, idSave);
                        ins.setInt(2, item.getPagina().getIdPagina());
                        ins.setInt(3, item.getQuantidade());
                        ins.setInt(4, item.getQuantidadeNoDeck());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private Connection abrir() throws SQLException {
        Connection c = Conexao.conectar();
        if (c == null) {
            throw new SQLException("Sem conexão com o banco de dados.");
        }
        return c;
    }
}
