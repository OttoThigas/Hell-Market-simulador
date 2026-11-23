package com.mycompany.hell.market.simulador.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author aluno
 */
public class Conexao {
    private static final String URL = "jdbc:postgresql://localhost:5432/hell_market_simulator";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "postgresql"; 

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
