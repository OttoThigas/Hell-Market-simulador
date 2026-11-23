module com.mycompany.hell.market.simulador {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.mycompany.hell.market.simulador to javafx.fxml;
    opens com.mycompany.hell.market.simulador.Controller to javafx.fxml;
    opens com.mycompany.hell.market.simulador.Model to javafx.base;
    exports com.mycompany.hell.market.simulador.Model;
    exports com.mycompany.hell.market.simulador.Controller;
    exports com.mycompany.hell.market.simulador;
}

