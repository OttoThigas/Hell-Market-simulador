package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Util.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Tela de vitória ou falência. */
public class FimController {
    @FXML private Label titulo;
    @FXML private Label texto;
    @FXML private Label estatisticas;

    @FXML private void initialize() {
        boolean venceu = GameState.isFimVenceu();
        titulo.setText(venceu ? "VOCÊ VENCEU LÚCIFER!" : "FALÊNCIA!");
        titulo.getStyleClass().add(venceu ? "vitoria" : "derrota");
        texto.setText(GameState.getFimTexto());
        estatisticas.setText(String.format("%s  |  Contratos feitos: %d  |  Upgrades: %d  |  Dinheiro final: R$ %.2f",
                GameState.getNome(), GameState.getEntregas(), GameState.getUpgradesComprados(), GameState.getDinheiro()));
    }

    @FXML private void jogarDeNovo() throws Exception { App.setRoot("personagem"); }
    @FXML private void menu() throws Exception { App.setRoot("primary"); }
}
