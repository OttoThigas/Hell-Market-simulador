package com.mycompany.hell.market.simulador.Game;

import java.util.ArrayList;
import java.util.List;

/** Habilidades de classe. Os efeitos são aplicados em GameState (consulta tem(id)). */
public class Habilidades {
    public static final String ARMEIRO = "ARMEIRO";
    public static final String RITUALISTA = "RITUALISTA";
    public static final String ALQUIMISTA = "ALQUIMISTA";

    public static class Hab {
        public final String id, classeId, nome, descricao;
        public final int custo, etapaMin;

        Hab(String id, String classeId, String nome, String descricao, int custo, int etapaMin) {
            this.id = id; this.classeId = classeId; this.nome = nome; this.descricao = descricao;
            this.custo = custo; this.etapaMin = etapaMin;
        }
    }

    private static final List<Hab> TODAS = new ArrayList<>();

    static {
        TODAS.add(new Hab("ARM_1", ARMEIRO, "Aço Maldito", "+15% de pagamento em contratos que pedem Armamentos.", 1, 1));
        TODAS.add(new Hab("ARM_2", ARMEIRO, "Intimidação", "+8s no relógio de escolha dos contratos.", 2, 2));
        TODAS.add(new Hab("ARM_3", ARMEIRO, "Mestre Armeiro", "Armamentos custam 10% menos (acumula com a Forja Própria) e +3 de capacidade nas prateleiras.", 3, 3));

        TODAS.add(new Hab("RIT_1", RITUALISTA, "Véu de Proteção", "Roubos levam metade do estoque; esconder o estoque do fiscal tem 75% de chance.", 1, 1));
        TODAS.add(new Hab("RIT_2", RITUALISTA, "Barganha Sombria", "+12% de pagamento em contratos de Ritual e 20% de desconto no Mercador Misterioso.", 2, 2));
        TODAS.add(new Hab("RIT_3", RITUALISTA, "Senhor dos Ritos", "+2 de reputação extra em cada contrato entregue.", 3, 3));

        TODAS.add(new Hab("ALQ_1", ALQUIMISTA, "Destilaria", "Produtos de Pacto custam 15% menos.", 1, 1));
        TODAS.add(new Hab("ALQ_2", ALQUIMISTA, "Transmutação", "Cada contrato entregue rende ouro extra: R$ 15 x etapa atual.", 2, 2));
        TODAS.add(new Hab("ALQ_3", ALQUIMISTA, "Pacto Lucrativo", "+20% de pagamento em contratos de Pacto e produtos Lendários.", 3, 3));
    }

    public static List<Hab> da(String classeId) {
        List<Hab> r = new ArrayList<>();
        for (Hab h : TODAS) if (h.classeId.equals(classeId)) r.add(h);
        return r;
    }

    public static Hab buscar(String id) {
        for (Hab h : TODAS) if (h.id.equals(id)) return h;
        return null;
    }

    public static String idDaClasse(String nomeClasse) {
        if (nomeClasse == null) return ARMEIRO;
        if (nomeClasse.startsWith("Ritualista")) return RITUALISTA;
        if (nomeClasse.startsWith("Alquimista")) return ALQUIMISTA;
        return ARMEIRO;
    }

    public static String nomeClasse(String classeId) {
        if (RITUALISTA.equals(classeId)) return "Ritualista Sombrio";
        if (ALQUIMISTA.equals(classeId)) return "Alquimista de Pactos";
        return "Armeiro Infernal";
    }

    public static String categoria(String classeId) {
        if (RITUALISTA.equals(classeId)) return "Ritual";
        if (ALQUIMISTA.equals(classeId)) return "Pacto";
        return "Armamentos";
    }

    public static String passiva(String classeId) {
        if (RITUALISTA.equals(classeId)) return "Aura Sombria: +1 de reputação por contrato entregue e taxas/perdas de eventos 20% menores.";
        if (ALQUIMISTA.equals(classeId)) return "Poção do Tempo: +4% de pagamento em todos os contratos, +10% extra nos de Pacto e +8s no relógio de escolha.";
        return "Forja Própria: produtos de Armamentos custam 10% menos.";
    }

    public static String estilo(String classeId) {
        if (RITUALISTA.equals(classeId)) return "Estilo: reputação e proteção contra eventos ruins.";
        if (ALQUIMISTA.equals(classeId)) return "Estilo: lucro alto e clientes pacientes.";
        return "Estilo: economia nas compras e pagamento forte em armas.";
    }
}
