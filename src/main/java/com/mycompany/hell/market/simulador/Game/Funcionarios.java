package com.mycompany.hell.market.simulador.Game;

import java.util.ArrayList;
import java.util.List;

/** Funcionários que ajudam na administração. Cobram salário a cada contrato entregue. */
public class Funcionarios {
    public static final int MAXIMO = 4;
    public static final String DIABRETE = "DIABRETE";
    public static final String IMP = "IMP";
    public static final String SUCUBA = "SUCUBA";
    public static final String CERBERO = "CERBERO";

    public static class Func {
        public final String id, nome, descricao;
        public final double custo, salario;
        public final int etapaMin;

        Func(String id, String nome, String descricao, double custo, double salario, int etapaMin) {
            this.id = id; this.nome = nome; this.descricao = descricao;
            this.custo = custo; this.salario = salario; this.etapaMin = etapaMin;
        }
    }

    private static final List<Func> TODOS = new ArrayList<>();

    static {
        TODOS.add(new Func(DIABRETE, "Diabrete Carregador", "+3 de capacidade em cada prateleira.", 150, 10, 1));
        TODOS.add(new Func(IMP, "Imp Atendente", "+12s de paciência dos demônios.", 180, 12, 1));
        TODOS.add(new Func(SUCUBA, "Súcubo Contador", "+8% de pagamento em todos os contratos.", 300, 18, 2));
        TODOS.add(new Func(CERBERO, "Cérbero Guarda", "Perdas e taxas de eventos 30% menores.", 340, 20, 2));
    }

    public static List<Func> todos() { return TODOS; }

    public static Func buscar(String id) {
        for (Func f : TODOS) if (f.id.equals(id)) return f;
        return null;
    }
}
