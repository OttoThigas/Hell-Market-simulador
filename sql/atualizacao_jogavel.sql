-- ============================================================
-- Hell Market Simulator - atualização para deixar o jogo jogável
-- Rode este script UMA VEZ no pgAdmin (banco hell_market_simulator)
-- Pode rodar de novo sem medo: ele não duplica nada.
-- ============================================================

-- 1) Novas colunas
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS produto_id INT;
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS quantidade INT DEFAULT 1;
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS bonus_recompensa NUMERIC DEFAULT 0;
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS grupo INT;

ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS bonus_lucro NUMERIC DEFAULT 0;
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS comprado BOOLEAN DEFAULT FALSE;

-- 2) Produtos do documento (preco = quanto custa repor 1 unidade)
INSERT INTO produtos(nome, categoria, preco)
SELECT v.nome, v.cat, v.preco
FROM (VALUES
  ('Tridente de Ferro Infernal',  'Armamentos', 40),
  ('Água do Mal',                 'Armamentos', 25),
  ('Chicote Espinho de Metal de Sangue', 'Armamentos', 45),
  ('Escudo de Leviatã',           'Armamentos', 60),
  ('Machado de Ossos',            'Armamentos', 50),
  ('Cabeça de Bode',              'Ritual', 35),
  ('Vela Escura',                 'Ritual', 15),
  ('Cruz Invertida',              'Ritual', 40),
  ('Lágrimas de Inocentes',       'Ritual', 55),
  ('Sangue de Pentagrama',        'Ritual', 45),
  ('Altar Demoníaco',             'Ritual', 120),
  ('Poção da Juventude Eterna',   'Pacto', 90),
  ('Especiaria da Gula',          'Pacto', 70),
  ('Poção de Ano de Vida',        'Pacto', 100),
  ('Poção da Obsessão',           'Pacto', 80)
) AS v(nome, cat, preco)
WHERE NOT EXISTS (SELECT 1 FROM produtos p WHERE lower(p.nome) = lower(v.nome));

-- 3) Esconde os contratos de teste antigos (os que não pedem produto)
UPDATE contratos SET concluido = TRUE WHERE produto_id IS NULL;

-- 4) Contratos novos. Mesmo "grupo" = mesmo nível: o jogador escolhe UM
--    (mesmo pedido, recompensa diferente). Lúcifer é o grupo 99 (chefe final).
INSERT INTO contratos(demonio, descricao, recompensa, dificuldade, produto_id, quantidade, bonus_recompensa, grupo)
SELECT v.demonio, v.descricao, v.recompensa, v.dificuldade, p.id, v.qtd, v.bonus, v.grupo
FROM (VALUES
  ('Mamon',     'Armar a guarda do cofre',          160, 'Normal', 'Tridente de Ferro Infernal', 2,  0, 1),
  ('Asmodeu',   'Armar os guardas do harém',        110, 'Normal', 'Tridente de Ferro Infernal', 2, 10, 1),

  ('Belzebu',   'Iluminar o banquete',              110, 'Normal', 'Vela Escura', 3,  0, 2),
  ('Belial',    'Iluminar a cerimônia',              70, 'Normal', 'Vela Escura', 3, 10, 2),

  ('Baal',      'Decorar o salão do trono',         150, 'Normal', 'Cabeça de Bode', 2,  0, 3),
  ('Astaroth',  'Decorar a biblioteca proibida',    100, 'Normal', 'Cabeça de Bode', 2, 10, 3),

  ('Leviatã',   'Reforçar as muralhas',             230, 'Difícil', 'Escudo de Leviatã', 2,  0, 4),
  ('Behemoth',  'Reforçar a arena',                 160, 'Difícil', 'Escudo de Leviatã', 2, 10, 4),

  ('Lilith',    'Banquete da eternidade',           340, 'Difícil', 'Poção da Juventude Eterna', 2,  0, 5),
  ('Azazel',    'Presente para a corte',            240, 'Difícil', 'Poção da Juventude Eterna', 2, 15, 5),

  ('Abaddon',   'Festa sem fim',                    280, 'Difícil', 'Especiaria da Gula', 2,  0, 6),
  ('Mefistófeles', 'Degustação maldita',            190, 'Difícil', 'Especiaria da Gula', 2, 15, 6),

  ('Lúcifer',   'CONTRATO FINAL: anos de vida para o trono', 1000, 'Chefe', 'Poção de Ano de Vida', 3, 0, 99)
) AS v(demonio, descricao, recompensa, dificuldade, produto, qtd, bonus, grupo)
JOIN produtos p ON lower(p.nome) = lower(v.produto)
WHERE NOT EXISTS (SELECT 1 FROM contratos c WHERE c.demonio = v.demonio AND c.descricao = v.descricao);

-- 5) Upgrades (bonus_lucro = % a mais em toda recompensa de contrato)
INSERT INTO upgrades(nome, descricao, custo, bonus_lucro)
SELECT v.nome, v.descricao, v.custo, v.bonus
FROM (VALUES
  ('Balcão Reforçado',   'Demônios pagam melhor por atendimento rápido', 100, 10),
  ('Placa em Chamas',    'Mais fama no inferno, mais gorjeta',            180, 15),
  ('Selo de Belzebu',    'Parceria oficial com o Senhor das Moscas',      300, 25)
) AS v(nome, descricao, custo, bonus)
WHERE NOT EXISTS (SELECT 1 FROM upgrades u WHERE lower(u.nome) = lower(v.nome));
