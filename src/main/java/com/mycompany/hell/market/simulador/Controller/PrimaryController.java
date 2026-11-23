package com.mycompany.hell.market.simulador.Controller;

import javafx.fxml.FXML;
import com.mycompany.hell.market.simulador.App;

public class PrimaryController {

    @FXML private void jogar() throws Exception { App.setRoot("jogo"); }
    @FXML private void comoJogar() throws Exception { App.setRoot("explicarjogo"); }
    @FXML private void sair() { System.exit(0); }
}
