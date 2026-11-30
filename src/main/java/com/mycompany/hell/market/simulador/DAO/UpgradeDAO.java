package com.mycompany.hell.market.simulador.DAO;

import com.mycompany.hell.market.simulador.Model.Upgrade;
import com.mycompany.hell.market.simulador.Util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UpgradeDAO {
    public List<Upgrade> listar() throws SQLException {
        List<Upgrade> lista=new ArrayList<>();
        String sql="SELECT id,nome,descricao,custo,COALESCE(tipo,'LUCRO') tipo,COALESCE(valor,0) valor,COALESCE(comprado,false) comprado FROM upgrades ORDER BY custo,id";
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement(sql); ResultSet r=s.executeQuery()){
            while(r.next()) lista.add(new Upgrade(r.getInt("id"),r.getString("nome"),r.getString("descricao"),
                r.getDouble("custo"),r.getString("tipo"),r.getDouble("valor"),r.getBoolean("comprado")));
        }
        return lista;
    }
    public void marcarComprado(int id) throws SQLException {
        try(Connection c=Conexao.conectar(); PreparedStatement s=c.prepareStatement("UPDATE upgrades SET comprado=true WHERE id=?")){
            s.setInt(1,id); s.executeUpdate();
        }
    }
}
