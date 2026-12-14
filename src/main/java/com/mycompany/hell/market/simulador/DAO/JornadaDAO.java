package com.mycompany.hell.market.simulador.DAO;

import com.mycompany.hell.market.simulador.Util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author aluno
 */
public class JornadaDAO {
    public int iniciar(int jogadorId) throws SQLException {
        String sql="INSERT INTO partidas(jogador_id,status) VALUES(?,'EM_ANDAMENTO') RETURNING id";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setInt(1,jogadorId); ResultSet r=s.executeQuery(); if(r.next()) return r.getInt(1);
        } return 0;
    }
    public void finalizar(int partidaId,String status) throws SQLException {
        String sql="UPDATE partidas SET status=?, data_fim=CURRENT_TIMESTAMP WHERE id=?";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setString(1,status);s.setInt(2,partidaId);s.executeUpdate();
        }
    }

    /** Deixa o mundo como no começo: contratos abertos, upgrades à venda e 1 unidade de cada produto. */
    public void reiniciarMundo() throws SQLException {
        try(Connection c=Conexao.conectar(); Statement s=c.createStatement()){
            s.executeUpdate("UPDATE contratos SET concluido=false WHERE grupo IS NOT NULL");
            s.executeUpdate("UPDATE upgrades SET comprado=false");
            s.executeUpdate("INSERT INTO estoque(produto_id,quantidade) SELECT id,0 FROM produtos ON CONFLICT (produto_id) DO UPDATE SET quantidade=0");
            // produtos Lendários começam em 0: só aparecem com reputação/etapa e fornecedor especial
            s.executeUpdate("UPDATE estoque SET quantidade=0 WHERE produto_id IN (SELECT id FROM produtos WHERE categoria='Lendário')");
        }
    }

    /** Bônus da especialização do personagem: +1 unidade de cada produto da categoria (o resto do estoque começa zerado). */
    public void bonusInicial(String categoria) throws SQLException {
        String sql="UPDATE estoque SET quantidade=quantidade+1 WHERE produto_id IN (SELECT id FROM produtos WHERE categoria=?)";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setString(1,categoria); s.executeUpdate();
        }
    }
}
