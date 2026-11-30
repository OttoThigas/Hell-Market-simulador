package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.ContratoDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.DAO.PedidoDAO;
import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 *
 * @author aluno
 */
public class ContratoController {
    @FXML private ListView<String> listaContratos;
    @FXML private Label mensagem;
    @FXML private Label saldo;
    private List<contrato> visiveis = new ArrayList<>();

    @FXML private void initialize(){
        if(!GameState.isAtivo()){
            mensagem.setText("Nenhuma jornada ativa. Volte ao painel e inicie uma jornada.");
            return;
        }
        try{ carregar(); }catch(Exception e){ mensagem.setText("Erro ao carregar contratos: "+e.getMessage()); }
    }

    private void carregar() throws Exception {
        visiveis = filtrar(new ContratoDAO().listarDisponiveis());
        saldo.setText(GameState.saldoTexto());
        listaContratos.setItems(FXCollections.observableArrayList());
        for(contrato c:visiveis) listaContratos.getItems().add(descrever(c));

        if(visiveis.isEmpty()){
            mensagem.setText("Não há contratos disponíveis. Você rodou o script SQL de atualização?");
            return;
        }
        if(impasse()){
            // runLater: não trocar de tela no meio do carregamento desta tela
            Platform.runLater(() -> {
                try{ fimDeJogo(false,"Você não tem dinheiro para repor o estoque nem produtos para entregar. O Inferno tomou o seu mercado."); }
                catch(Exception ignorada){}
            });
        } else if(visiveis.get(0).isChefe()){
            mensagem.setText("Lúcifer exige o contrato final. Não há como recusar. Tenha os produtos no estoque!");
        } else {
            mensagem.setText("Escolha UM contrato. Os outros do mesmo nível somem quando você fechar um.");
        }
    }

    /** Mostra só os contratos do nível atual. Quando acabam, aparece o chefe. */
    private List<contrato> filtrar(List<contrato> todos){
        List<contrato> normais=new ArrayList<>(), chefes=new ArrayList<>();
        for(contrato c:todos){ if(c.isChefe()) chefes.add(c); else normais.add(c); }
        if(normais.isEmpty()) return chefes;
        int menor=Integer.MAX_VALUE;
        for(contrato c:normais) menor=Math.min(menor,c.getGrupo());
        List<contrato> nivel=new ArrayList<>();
        for(contrato c:normais) if(c.getGrupo()==menor) nivel.add(c);
        return nivel;
    }

    private String descrever(contrato c){
        String premio=String.format("R$ %.0f",c.getRecompensa());
        if(c.getBonusRecompensa()>0) premio+=" + "+(int)c.getBonusRecompensa()+"% de lucro permanente";
        String pede=c.getProdutoId()>0 ? c.getQuantidade()+"x "+c.getProdutoNome() : "nada (contrato livre)";
        return (c.isChefe()?"[CHEFE] ":"")+c.getDemonio()+" - "+c.getDescricao()+"  |  pede "+pede+"  |  paga "+premio+"  ["+c.getDificuldade()+"]";
    }

    /** Sem dinheiro para comprar nem produto para entregar = falência. */
    private boolean impasse() throws Exception {
        List<Produto> prods=new ProdutoDAO().listar();
        if(prods.isEmpty()) return false;
        double menor=Double.MAX_VALUE;
        for(Produto p:prods) menor=Math.min(menor,p.getPreco());
        if(GameState.getDinheiro()>=menor) return false;
        for(contrato c:visiveis){
            if(c.getProdutoId()<=0) return false;
            for(Produto p:prods)
                if(p.getId()==c.getProdutoId() && p.getQuantidade()>=c.getQuantidade()) return false;
        }
        return true;
    }

    @FXML private void entregar(){
        if(!GameState.isAtivo()){ mensagem.setText("Nenhuma jornada ativa."); return; }
        int i=listaContratos.getSelectionModel().getSelectedIndex();
        if(i<0){ mensagem.setText("Selecione um contrato."); return; }
        contrato ct=visiveis.get(i);
        try{
            if(!new ContratoDAO().entregar(ct)){
                mensagem.setText("Estoque insuficiente: você precisa de "+ct.getQuantidade()+"x "+ct.getProdutoNome()+". Compre mais na tela de Estoque.");
                return;
            }
            double ganho=ct.getRecompensa()*(1+GameState.getBonusLucro()/100.0);
            GameState.mudarDinheiro(ganho-GameState.CUSTO_POR_ENTREGA);
            GameState.somarBonus(ct.getBonusRecompensa());
            GameState.registrarEntrega();
            try{ new PedidoDAO().registrar(GameState.getPartidaId(),ct.getId()); }
            catch(Exception ignorada){ System.err.println("Pedido não registrado: "+ignorada.getMessage()); }

            if(ct.isChefe()){
                fimDeJogo(true,String.format("Lúcifer assinou o contrato final e reconheceu o seu mercado.%nDinheiro final: R$ %.2f%nContratos feitos: %d",GameState.getDinheiro(),GameState.getEntregas()));
                return;
            }
            if(GameState.getDinheiro()<0){
                fimDeJogo(false,"Seu dinheiro ficou negativo. O Inferno cobra caro de quem falha.");
                return;
            }
            carregar();
            mensagem.setText(String.format("Contrato entregue! Você recebeu R$ %.2f (já descontado o aluguel de R$ %.0f).",ganho,GameState.CUSTO_POR_ENTREGA));
        }catch(Exception e){ mensagem.setText("Erro: "+e.getMessage()); }
    }

    private void fimDeJogo(boolean venceu,String texto) throws Exception {
        try{ new JornadaDAO().finalizar(GameState.getPartidaId(),venceu?"VENCEU":"FALIU"); }
        catch(Exception ignorada){ System.err.println("Partida não finalizada no banco: "+ignorada.getMessage()); }
        GameState.encerrar();
        Alert a=new Alert(venceu?Alert.AlertType.INFORMATION:Alert.AlertType.ERROR);
        a.setTitle(venceu?"Vitória":"Falência");
        a.setHeaderText(venceu?"VOCÊ VENCEU LÚCIFER!":"FALÊNCIA!");
        a.setContentText(texto);
        a.showAndWait();
        App.setRoot("primary");
    }

    @FXML private void voltar() throws Exception { App.setRoot("jogo"); }
}
