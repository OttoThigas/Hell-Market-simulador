package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Util.Conexao;
import com.mycompany.hell.market.simulador.Util.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UpgradesController {
    private static class Up {
        int id; String nome; String descricao; double custo; double bonus; boolean comprado;
    }

    @FXML private ListView<String> lista;
    @FXML private Label mensagem;
    @FXML private Label saldo;
    private final List<Up> ups = new ArrayList<>();

    @FXML private void initialize(){ carregar(); }

    private void carregar(){
        ups.clear();
        lista.getItems().clear();
        saldo.setText(GameState.isAtivo() ? GameState.saldoTexto() : "");
        String sql="SELECT id,nome,descricao,custo,COALESCE(bonus_lucro,0) bonus_lucro,COALESCE(comprado,false) comprado FROM upgrades ORDER BY id";
        try(Connection c=Conexao.conectar();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){
            while(r.next()){
                Up u=new Up();
                u.id=r.getInt("id"); u.nome=r.getString("nome"); u.descricao=r.getString("descricao");
                u.custo=r.getDouble("custo"); u.bonus=r.getDouble("bonus_lucro"); u.comprado=r.getBoolean("comprado");
                ups.add(u);
                lista.getItems().add((u.comprado?"[COMPRADO] ":"")+u.nome+" | "+u.descricao+" | +"+(int)u.bonus+"% lucro | Custo: R$ "+u.custo);
            }
        }catch(Exception e){mensagem.setText("Erro ao carregar upgrades: "+e.getMessage());}
    }

    @FXML private void comprar(){
        if(!GameState.isAtivo()){ mensagem.setText("Inicie uma jornada primeiro."); return; }
        int i=lista.getSelectionModel().getSelectedIndex();
        if(i<0){ mensagem.setText("Selecione um upgrade."); return; }
        Up u=ups.get(i);
        if(u.comprado){ mensagem.setText("Você já comprou esse upgrade."); return; }
        if(GameState.getDinheiro()<u.custo){ mensagem.setText("Dinheiro insuficiente."); return; }
        try(Connection c=Conexao.conectar();PreparedStatement s=c.prepareStatement("UPDATE upgrades SET comprado=true WHERE id=?")){
            s.setInt(1,u.id); s.executeUpdate();
            GameState.mudarDinheiro(-u.custo);
            GameState.somarBonus(u.bonus);
            carregar();
            mensagem.setText("Upgrade comprado: "+u.nome+"!");
        }catch(Exception e){ mensagem.setText("Erro ao comprar: "+e.getMessage()); }
    }

    @FXML private void voltar() throws Exception {App.setRoot("jogo");}
}
