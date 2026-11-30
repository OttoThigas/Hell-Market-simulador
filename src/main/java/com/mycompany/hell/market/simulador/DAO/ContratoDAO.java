package com.mycompany.hell.market.simulador.DAO;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author aluno
 */
public class ContratoDAO {
    public List<contrato> listarDisponiveis() throws SQLException {
        List<contrato> lista=new ArrayList<>();
        String sql="SELECT c.*, p.nome AS produto_nome FROM contratos c LEFT JOIN produtos p ON p.id=c.produto_id WHERE c.concluido=false ORDER BY c.id";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql); ResultSet r=s.executeQuery()){
            while(r.next()) lista.add(new contrato(
                r.getInt("id"),r.getString("demonio"),r.getString("descricao"),r.getDouble("recompensa"),
                r.getString("dificuldade"),r.getBoolean("concluido"),
                r.getInt("produto_id"),r.getString("produto_nome"),Math.max(1,r.getInt("quantidade")),
                r.getDouble("bonus_recompensa"),r.getInt("grupo")));
        } return lista;
    }
    public void inserir(String demonio,String descricao,double recompensa,String dificuldade) throws SQLException {
        String sql="INSERT INTO contratos(demonio,descricao,recompensa,dificuldade) VALUES(?,?,?,?)";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setString(1,demonio);s.setString(2,descricao);s.setDouble(3,recompensa);s.setString(4,dificuldade);s.executeUpdate();
        }
    }
    public void atualizar(int id,String demonio,String descricao,double recompensa,String dificuldade) throws SQLException {
        String sql="UPDATE contratos SET demonio=?,descricao=?,recompensa=?,dificuldade=? WHERE id=?";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql)){
            s.setString(1,demonio);s.setString(2,descricao);s.setDouble(3,recompensa);s.setString(4,dificuldade);s.setInt(5,id);s.executeUpdate();
        }
    }
    public void excluir(int id) throws SQLException {
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement("DELETE FROM contratos WHERE id=?")){
            s.setInt(1,id);s.executeUpdate();
        }
    }
    public void concluir(int contratoId) throws SQLException {
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement("UPDATE contratos SET concluido=true WHERE id=?")){
            s.setInt(1,contratoId);s.executeUpdate();
        }
    }

    /**
     * Entrega o contrato: tira os produtos do estoque e marca como concluído
     * (junto com os outros contratos do mesmo grupo, já que o jogador escolheu só um).
     * Retorna false se não tiver estoque suficiente.
     */
    public boolean entregar(contrato ct) throws SQLException {
        try(Connection c=Conexao.conectar()){
            c.setAutoCommit(false);
            try{
                if(ct.getProdutoId()>0){
                    try(PreparedStatement s=c.prepareStatement("UPDATE estoque SET quantidade=quantidade-? WHERE produto_id=? AND quantidade>=?")){
                        s.setInt(1,ct.getQuantidade());s.setInt(2,ct.getProdutoId());s.setInt(3,ct.getQuantidade());
                        if(s.executeUpdate()==0){ c.rollback(); return false; }
                    }
                }
                String sql="UPDATE contratos SET concluido=true WHERE id=? OR (grupo IS NOT NULL AND grupo=(SELECT grupo FROM contratos WHERE id=?))";
                try(PreparedStatement s=c.prepareStatement(sql)){
                    s.setInt(1,ct.getId());s.setInt(2,ct.getId());s.executeUpdate();
                }
                c.commit();
                return true;
            }catch(SQLException e){ c.rollback(); throw e; }
        }
    }
}
