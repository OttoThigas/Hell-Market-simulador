package com.mycompany.hell.market.simulador.DAO;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.Conexao;
import com.mycompany.hell.market.simulador.Util.GameState;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author aluno
 */
public class ContratoDAO {

    /** Contratos ainda não concluídos, já com a lista de produtos que cada um pede. */
    public List<contrato> listarDisponiveis() throws SQLException {
        List<contrato> lista=new ArrayList<>();
        Map<Integer,List<ItemContrato>> itens=new HashMap<>();
        try(Connection c=Conexao.conectar()){
            String sqlItens="SELECT ci.contrato_id, ci.produto_id, ci.quantidade, p.nome, p.preco, p.categoria FROM contrato_itens ci JOIN produtos p ON p.id=ci.produto_id ORDER BY ci.id";
            try(PreparedStatement s=c.prepareStatement(sqlItens); ResultSet r=s.executeQuery()){
                while(r.next()){
                    itens.computeIfAbsent(r.getInt("contrato_id"),k->new ArrayList<>())
                         .add(new ItemContrato(r.getInt("produto_id"),r.getString("nome"),r.getInt("quantidade"),r.getDouble("preco"),r.getString("categoria")));
                }
            }
            try(PreparedStatement s=c.prepareStatement("SELECT * FROM contratos WHERE concluido=false ORDER BY id"); ResultSet r=s.executeQuery()){
                while(r.next()){
                    int id=r.getInt("id");
                    List<ItemContrato> its=itens.get(id);
                    if(its==null) its=new ArrayList<>();
                    String dem=r.getString("demonio"), dif=r.getString("dificuldade");
                    String dl=dem==null?"":dem.toLowerCase();
                    boolean chefeFinal=dl.contains("lucifer")||dl.contains("lúcifer");
                    boolean chefeMenor=dif!=null&&dif.toLowerCase().startsWith("chefe menor");
                    // recompensa varia por partida, sempre em torno do valor do nível, e nunca abaixo de 8% sobre o custo base
                    double rec=GameState.recompensaVariada(id,r.getDouble("recompensa"),chefeFinal,chefeMenor);
                    if(!chefeFinal){
                        double custoBase=0;
                        for(ItemContrato it:its) custoBase+=it.getPreco()*it.getQuantidade();
                        rec=Math.max(rec,Math.ceil(custoBase*1.08/5.0)*5.0);
                    }
                    lista.add(new contrato(id,dem,r.getString("descricao"),rec,
                        dif,r.getBoolean("concluido"),r.getDouble("bonus_recompensa"),r.getInt("grupo"),its));
                }
            }
        }
        return lista;
    }

    public void concluir(int contratoId) throws SQLException {
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement("UPDATE contratos SET concluido=true WHERE id=?")){
            s.setInt(1,contratoId);s.executeUpdate();
        }
    }

    /**
     * Entrega o contrato: tira TODOS os produtos pedidos do estoque e marca o contrato como concluído
     * (junto com os outros contratos do mesmo grupo, já que o jogador escolheu só um).
     * Retorna false se faltar algum produto no estoque (nada é alterado nesse caso).
     */
    public boolean entregar(contrato ct) throws SQLException {
        try(Connection c=Conexao.conectar()){
            c.setAutoCommit(false);
            try{
                for(ItemContrato it:ct.getItens()){
                    try(PreparedStatement s=c.prepareStatement("UPDATE estoque SET quantidade=quantidade-? WHERE produto_id=? AND quantidade>=?")){
                        s.setInt(1,it.getQuantidade());s.setInt(2,it.getProdutoId());s.setInt(3,it.getQuantidade());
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
