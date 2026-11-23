package com.mycompany.hell.market.simulador.DAO;

import com.mycompany.hell.market.simulador.Util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author aluno
 */
public class PedidoDAO {
    public void registrar(int partidaId,int contratoId) throws SQLException {
        String sql="INSERT INTO pedidos(partida_id,contrato_id) VALUES(?,?)";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setInt(1,partidaId);s.setInt(2,contratoId);s.executeUpdate();
        }
    }
    public void concluir(int pedidoId) throws SQLException {
        String sql="UPDATE pedidos SET status='CONCLUIDO', data_conclusao=CURRENT_TIMESTAMP WHERE id=?";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setInt(1,pedidoId);s.executeUpdate();
        }
    }
}
