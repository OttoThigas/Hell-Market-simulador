module com.mycompany.hell.market.simulador {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.hell.market.simulador to javafx.fxml;
    exports com.mycompany.hell.market.simulador;
}
