-- ============================================================
-- HELL MARKET SIMULATOR - banco de dados COMPLETO (PostgreSQL) - versão 2
-- Banco: hell_market_simulator
--
-- Serve para os dois casos:
--  * banco novo/vazio       -> cria tudo do zero
--  * banco que você já tem  -> não apaga nada, só adiciona/atualiza
-- Pode rodar várias vezes sem duplicar dados.
-- Execute o script INTEIRO de uma vez (F5 no pgAdmin).
-- ============================================================


-- ------------------------------------------------------------
-- 1) TABELAS
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS jogadores (
    id       SERIAL PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    dinheiro NUMERIC(12,2) NOT NULL DEFAULT 500.00
);

CREATE TABLE IF NOT EXISTS partidas (
    id          SERIAL PRIMARY KEY,
    jogador_id  INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
    status      VARCHAR(30) NOT NULL DEFAULT 'EM_ANDAMENTO',
    data_inicio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_fim    TIMESTAMP
);

CREATE TABLE IF NOT EXISTS produtos (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(120) NOT NULL,
    categoria VARCHAR(60)  NOT NULL,
    preco     NUMERIC(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS estoque (
    id         SERIAL PRIMARY KEY,
    produto_id INT NOT NULL UNIQUE REFERENCES produtos(id) ON DELETE CASCADE,
    quantidade INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS contratos (
    id          SERIAL PRIMARY KEY,
    demonio     VARCHAR(100) NOT NULL,
    descricao   VARCHAR(255) NOT NULL,
    recompensa  NUMERIC(12,2) NOT NULL DEFAULT 0,
    dificuldade VARCHAR(30) NOT NULL DEFAULT 'Normal',
    concluido   BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS pedidos (
    id             SERIAL PRIMARY KEY,
    partida_id     INT REFERENCES partidas(id) ON DELETE CASCADE,
    contrato_id    INT REFERENCES contratos(id) ON DELETE CASCADE,
    status         VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_pedido    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_conclusao TIMESTAMP
);

CREATE TABLE IF NOT EXISTS upgrades (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    custo     NUMERIC(12,2) NOT NULL DEFAULT 0
);

-- NOVO: produtos que cada contrato pede (um contrato pode pedir vários produtos)
CREATE TABLE IF NOT EXISTS contrato_itens (
    id          SERIAL PRIMARY KEY,
    contrato_id INT NOT NULL REFERENCES contratos(id) ON DELETE CASCADE,
    produto_id  INT NOT NULL REFERENCES produtos(id)  ON DELETE CASCADE,
    quantidade  INT NOT NULL DEFAULT 1
);


-- ------------------------------------------------------------
-- 2) COLUNAS NOVAS
-- ------------------------------------------------------------

-- contratos: bônus de lucro permanente e nível (grupo)
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS bonus_recompensa NUMERIC DEFAULT 0;
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS grupo INT;

-- upgrades: tipo (LUCRO, PACIENCIA, CAPACIDADE), valor do efeito e se já foi comprado
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS bonus_lucro NUMERIC DEFAULT 0;
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS comprado BOOLEAN DEFAULT FALSE;
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS tipo VARCHAR(20) DEFAULT 'LUCRO';
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS valor NUMERIC DEFAULT 0;


-- ------------------------------------------------------------
-- 3) PRODUTOS (do documento do jogo). preco = custo de 1 unidade
-- ------------------------------------------------------------

INSERT INTO produtos(nome, categoria, preco)
SELECT v.nome, v.cat, v.preco
FROM (VALUES
  ('Tridente de Ferro Infernal',          'Armamentos', 40),
  ('Água do Mal',                         'Armamentos', 25),
  ('Chicote Espinho de Metal de Sangue',  'Armamentos', 45),
  ('Escudo de Leviatã',                   'Armamentos', 60),
  ('Machado de Ossos',                    'Armamentos', 50),
  ('Cabeça de Bode',                      'Ritual',     35),
  ('Vela Escura',                         'Ritual',     15),
  ('Cruz Invertida',                      'Ritual',     40),
  ('Lágrimas de Inocentes',               'Ritual',     55),
  ('Sangue de Pentagrama',                'Ritual',     45),
  ('Altar Demoníaco',                     'Ritual',    120),
  ('Poção da Juventude Eterna',           'Pacto',      90),
  ('Especiaria da Gula',                  'Pacto',      70),
  ('Poção de Ano de Vida',                'Pacto',     100),
  ('Poção da Obsessão',                   'Pacto',      80)
) AS v(nome, cat, preco)
WHERE NOT EXISTS (SELECT 1 FROM produtos p WHERE lower(p.nome) = lower(v.nome));

INSERT INTO estoque(produto_id, quantidade)
SELECT id, 1 FROM produtos
ON CONFLICT (produto_id) DO NOTHING;


-- ------------------------------------------------------------
-- 4) CONTRATOS
--    Mesmo "grupo" = mesmo nível: o jogador escolhe UM deles
--    (mesmo pedido, recompensa diferente).
--    Lúcifer = grupo 99 = chefe final.
-- ------------------------------------------------------------

DROP TABLE IF EXISTS tmp_contratos;
DROP TABLE IF EXISTS tmp_itens;

CREATE TEMP TABLE tmp_contratos (
    demonio TEXT, descricao TEXT, recompensa NUMERIC, dificuldade TEXT, bonus NUMERIC, grupo INT
);
CREATE TEMP TABLE tmp_itens (
    demonio TEXT, descricao TEXT, produto TEXT, qtd INT
);

INSERT INTO tmp_contratos VALUES
  -- nível 1
  ('Mamon',        'Armar a guarda do cofre',          160, 'Normal',  0, 1),
  ('Asmodeu',      'Armar os guardas do harém',        110, 'Normal', 10, 1),
  -- nível 2
  ('Belzebu',      'Iluminar o banquete',              110, 'Normal',  0, 2),
  ('Belial',       'Iluminar a cerimônia',              70, 'Normal', 10, 2),
  -- nível 3
  ('Baal',         'Decorar o salão do trono',         150, 'Normal',  0, 3),
  ('Astaroth',     'Decorar a biblioteca proibida',    100, 'Normal', 10, 3),
  -- nível 4
  ('Leviatã',      'Reforçar as muralhas',             260, 'Difícil', 0, 4),
  ('Behemoth',     'Reforçar a arena',                 190, 'Difícil',10, 4),
  -- nível 5
  ('Lilith',       'Banquete da eternidade',           400, 'Difícil', 0, 5),
  ('Azazel',       'Presente para a corte',            290, 'Difícil',15, 5),
  -- nível 6
  ('Abaddon',      'Festa sem fim',                    340, 'Difícil', 0, 6),
  ('Mefistófeles', 'Degustação maldita',               240, 'Difícil',15, 6),
  -- chefe final
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 2500, 'Chefe', 0, 99);

INSERT INTO tmp_itens VALUES
  ('Mamon',        'Armar a guarda do cofre',          'Tridente de Ferro Infernal', 2),
  ('Asmodeu',      'Armar os guardas do harém',        'Tridente de Ferro Infernal', 2),
  ('Belzebu',      'Iluminar o banquete',              'Vela Escura', 3),
  ('Belial',       'Iluminar a cerimônia',             'Vela Escura', 3),
  ('Baal',         'Decorar o salão do trono',         'Cabeça de Bode', 2),
  ('Astaroth',     'Decorar a biblioteca proibida',    'Cabeça de Bode', 2),
  ('Leviatã',      'Reforçar as muralhas',             'Escudo de Leviatã', 2),
  ('Leviatã',      'Reforçar as muralhas',             'Água do Mal', 1),
  ('Behemoth',     'Reforçar a arena',                 'Escudo de Leviatã', 2),
  ('Behemoth',     'Reforçar a arena',                 'Água do Mal', 1),
  ('Lilith',       'Banquete da eternidade',           'Poção da Juventude Eterna', 2),
  ('Lilith',       'Banquete da eternidade',           'Sangue de Pentagrama', 1),
  ('Azazel',       'Presente para a corte',            'Poção da Juventude Eterna', 2),
  ('Azazel',       'Presente para a corte',            'Sangue de Pentagrama', 1),
  ('Abaddon',      'Festa sem fim',                    'Especiaria da Gula', 2),
  ('Abaddon',      'Festa sem fim',                    'Lágrimas de Inocentes', 1),
  ('Mefistófeles', 'Degustação maldita',               'Especiaria da Gula', 2),
  ('Mefistófeles', 'Degustação maldita',               'Lágrimas de Inocentes', 1),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Poção de Ano de Vida', 4),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Altar Demoníaco', 2),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Lágrimas de Inocentes', 2);

-- Esconde contratos de teste antigos (os que não têm grupo). Não apaga nada.
UPDATE contratos SET concluido = TRUE WHERE grupo IS NULL;

-- Atualiza contratos que já existiam (de versões anteriores deste script)
UPDATE contratos c
   SET recompensa = t.recompensa, dificuldade = t.dificuldade,
       bonus_recompensa = t.bonus, grupo = t.grupo
  FROM tmp_contratos t
 WHERE c.demonio = t.demonio AND c.descricao = t.descricao;

-- Cria os que faltam
INSERT INTO contratos(demonio, descricao, recompensa, dificuldade, bonus_recompensa, grupo)
SELECT t.demonio, t.descricao, t.recompensa, t.dificuldade, t.bonus, t.grupo
  FROM tmp_contratos t
 WHERE NOT EXISTS (SELECT 1 FROM contratos c WHERE c.demonio = t.demonio AND c.descricao = t.descricao);

-- Itens pedidos por cada contrato
UPDATE contrato_itens ci
   SET quantidade = t.qtd
  FROM tmp_itens t, contratos c, produtos p
 WHERE c.demonio = t.demonio AND c.descricao = t.descricao
   AND lower(p.nome) = lower(t.produto)
   AND ci.contrato_id = c.id AND ci.produto_id = p.id;

INSERT INTO contrato_itens(contrato_id, produto_id, quantidade)
SELECT c.id, p.id, t.qtd
  FROM tmp_itens t
  JOIN contratos c ON c.demonio = t.demonio AND c.descricao = t.descricao
  JOIN produtos  p ON lower(p.nome) = lower(t.produto)
 WHERE NOT EXISTS (SELECT 1 FROM contrato_itens ci WHERE ci.contrato_id = c.id AND ci.produto_id = p.id);


-- ------------------------------------------------------------
-- 5) UPGRADES
--    tipo LUCRO      -> valor = % a mais em toda recompensa
--    tipo PACIENCIA  -> valor = segundos a mais de paciência dos demônios
--    tipo CAPACIDADE -> valor = unidades a mais por produto no estoque
-- ------------------------------------------------------------

DROP TABLE IF EXISTS tmp_upgrades;
CREATE TEMP TABLE tmp_upgrades (
    nome TEXT, descricao TEXT, custo NUMERIC, tipo TEXT, valor NUMERIC
);

INSERT INTO tmp_upgrades VALUES
  ('Balcão Reforçado',       'Demônios pagam melhor por atendimento rápido', 100, 'LUCRO',      10),
  ('Placa em Chamas',        'Mais fama no inferno, mais gorjeta',           180, 'LUCRO',      15),
  ('Selo de Belzebu',        'Parceria oficial com o Senhor das Moscas',     300, 'LUCRO',      25),
  ('Ampulheta Maldita',      'O tempo passa mais devagar para os clientes',  120, 'PACIENCIA',  30),
  ('Ampulheta Eterna',       'Demônios esperam muito mais',                  250, 'PACIENCIA',  45),
  ('Prateleiras Infernais',  'Cabe mais produto no estoque',                 150, 'CAPACIDADE',  5);

UPDATE upgrades u
   SET descricao = t.descricao, custo = t.custo, tipo = t.tipo, valor = t.valor
  FROM tmp_upgrades t
 WHERE lower(u.nome) = lower(t.nome);

INSERT INTO upgrades(nome, descricao, custo, tipo, valor)
SELECT t.nome, t.descricao, t.custo, t.tipo, t.valor
  FROM tmp_upgrades t
 WHERE NOT EXISTS (SELECT 1 FROM upgrades u WHERE lower(u.nome) = lower(t.nome));

-- Upgrades antigos que não estão na lista acima continuam existindo,
-- mas sem efeito (valor 0). Se quiser limpá-los: DELETE FROM upgrades WHERE valor = 0;


-- ------------------------------------------------------------
-- 6) CONFERÊNCIA (rode estas linhas depois para ver se deu certo)
-- ------------------------------------------------------------
-- SELECT count(*) AS produtos        FROM produtos;                          -- 15 ou mais
-- SELECT count(*) AS contratos       FROM contratos WHERE grupo IS NOT NULL; -- 13
-- SELECT count(*) AS itens_contratos FROM contrato_itens;                    -- 21
-- SELECT count(*) AS upgrades        FROM upgrades WHERE valor > 0;          -- 6
