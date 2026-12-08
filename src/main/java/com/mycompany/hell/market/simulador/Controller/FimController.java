package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Game.Conquistas;
import com.mycompany.hell.market.simulador.Game.Finais;
import com.mycompany.hell.market.simulador.Util.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Tela de final: Imperador, Servo, Traidor ou Falência. */
public class FimController {
    @FXML private Label titulo;
    @FXML private Label subtitulo;
    @FXML private Label texto;
    @FXML private Label estatisticas;
    @FXML private Label conquistas;

    @FXML private void initialize() {
        Finais.Tipo tipo = GameState.getFimTipo();
        titulo.setText(tipo.titulo());
        titulo.getStyleClass().add(tipo == Finais.Tipo.FALENCIA ? "derrota" : "vitoria");
        switch (tipo) {
            case IMPERADOR: subtitulo.setText("Você conquistou a liberdade e o maior mercado do Inferno."); break;
            case SERVO: subtitulo.setText("Você cumpriu os desafios, mas continua preso ao contrato."); break;
            case TRAIDOR: subtitulo.setText("Com seus aliados, você transformou o comércio do Inferno."); break;
            default: subtitulo.setText("O Inferno cobra caro de quem falha."); break;
        }
        texto.setText(GameState.getFimTexto());
        estatisticas.setText(String.format("%s (%s)  |  Etapa: %s  |  Contratos: %d  |  Reputação: %d  |  Dívida: R$ %.0f  |  Dinheiro final: R$ %.2f",
                GameState.getNome(), GameState.getClasse(), GameState.getNomeEtapa(), GameState.getEntregas(),
                GameState.getReputacao(), GameState.getDivida(), GameState.getDinheiro()));
        StringBuilder sb = new StringBuilder("Conquistas (" + GameState.getConquistas().size() + "): ");
        boolean primeiro = true;
        for (String id : GameState.getConquistas()) {
            String nome = id;
            for (Conquistas.Conquista c : Conquistas.todas()) if (c.id.equals(id)) nome = c.nome;
            if (id.startsWith("F")) nome = Conquistas.nomeDeFinal(id);
            if (!primeiro) sb.append(", ");
            sb.append(nome);
            primeiro = false;
        }
        if (primeiro) sb.append("nenhuma");
        conquistas.setText(sb.toString());
    }

    @FXML private void jogarDeNovo() throws Exception { App.setRoot("personagem"); }
    @FXML private void menu() throws Exception { App.setRoot("primary"); }
}
