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

CREATE TABLE IF NOT EXISTS contrato_itens (
    id          SERIAL PRIMARY KEY,
    contrato_id INT NOT NULL REFERENCES contratos(id) ON DELETE CASCADE,
    produto_id  INT NOT NULL REFERENCES produtos(id)  ON DELETE CASCADE,
    quantidade  INT NOT NULL DEFAULT 1
);


-- ------------------------------------------------------------
-- 2) COLUNAS NOVAS
-- ------------------------------------------------------------

ALTER TABLE contratos ADD COLUMN IF NOT EXISTS bonus_recompensa NUMERIC DEFAULT 0;
ALTER TABLE contratos ADD COLUMN IF NOT EXISTS grupo INT;

ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS bonus_lucro NUMERIC DEFAULT 0;
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS comprado BOOLEAN DEFAULT FALSE;
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS tipo VARCHAR(20) DEFAULT 'LUCRO';
ALTER TABLE upgrades ADD COLUMN IF NOT EXISTS valor NUMERIC DEFAULT 0;


-- ------------------------------------------------------------
-- 3) PRODUTOS. preco = custo base de 1 unidade
--    (o preço real depende do fornecedor, de eventos e das habilidades da classe)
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
  ('Poção da Obsessão',                   'Pacto',      80),
  -- NOVOS: Lendários (só o Contrabandista de Mammon vende; liberado com reputação ou na etapa 3)
  ('Chama Eterna',                        'Lendário',  150),
  ('Coroa de Espinhos Negros',            'Lendário',  220),
  ('Essência do Abismo',                  'Lendário',  180),
  ('Grimório Proibido',                   'Lendário',  260)
) AS v(nome, cat, preco)
WHERE NOT EXISTS (SELECT 1 FROM produtos p WHERE lower(p.nome) = lower(v.nome));

INSERT INTO estoque(produto_id, quantidade)
SELECT id, 1 FROM produtos
ON CONFLICT (produto_id) DO NOTHING;


-- ------------------------------------------------------------
-- 4) CONTRATOS
--    Mesmo "grupo" = mesmo nível: o jogador escolhe UM deles
--    (mesmo pedido, recompensa diferente).
--    'Chefe Menor' = chefe intermediário (um contrato só, fim da etapa).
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
  -- ETAPA 1: Pequeno Comerciante
  ('Mamon',        'Armar a guarda do cofre',                   180, 'Normal',      0,  1),
  ('Asmodeu',      'Armar os guardas do harém',                 130, 'Normal',     10,  1),
  ('Belzebu',      'Iluminar o banquete',                       120, 'Normal',      0,  2),
  ('Belial',       'Iluminar a cerimônia',                       80, 'Normal',     10,  2),
  -- ETAPA 2: Comerciante Reconhecido
  ('Baal',         'Decorar o salão do trono',                  200, 'Normal',      0,  3),
  ('Astaroth',     'Decorar a biblioteca proibida',             145, 'Normal',     10,  3),
  ('Leviatã',      'Reforçar as muralhas',                      380, 'Difícil',     0,  4),
  ('Behemoth',     'Reforçar a arena',                          290, 'Difícil',    10,  4),
  ('Azazel',       'PROVA DO FISCAL: armar o exército',         540, 'Chefe Menor', 5,  5),
  -- ETAPA 3: Magnata Infernal
  ('Lilith',       'Banquete da eternidade',                    500, 'Difícil',     0,  6),
  ('Asmodeu',      'Presente para a corte',                     380, 'Difícil',    15,  6),
  ('Abaddon',      'Festa sem fim',                             580, 'Difícil',     0,  7),
  ('Mefistófeles', 'Degustação maldita',                        440, 'Difícil',    15,  7),
  ('Leviatã',      'PROVA DO ORGULHO: muralhas de Leviatã',     650, 'Chefe Menor', 5,  8),
  -- ETAPA 4: Senhor do Comércio (produtos Lendários)
  ('Baal',         'Relíquias do trono',                        830, 'Difícil',     0,  9),
  ('Belzebu',      'Banquete do Senhor das Moscas',             680, 'Difícil',    20,  9),
  ('Mamon',        'O cofre eterno',                            880, 'Difícil',     0, 10),
  ('Lilith',       'Obsessão eterna',                           680, 'Difícil',    20, 10),
  ('Belzebu',      'A COBRANÇA FINAL: pacto de Belzebu',       1150, 'Chefe Menor', 5, 11),
  -- ETAPA 5: Desafio de Lúcifer
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 3500, 'Chefe',      0, 99);

INSERT INTO tmp_itens VALUES
  ('Mamon',        'Armar a guarda do cofre',          'Tridente de Ferro Infernal', 2),
  ('Asmodeu',      'Armar os guardas do harém',        'Tridente de Ferro Infernal', 2),
  ('Belzebu',      'Iluminar o banquete',              'Vela Escura', 3),
  ('Belial',       'Iluminar a cerimônia',             'Vela Escura', 3),

  ('Baal',         'Decorar o salão do trono',         'Cabeça de Bode', 2),
  ('Baal',         'Decorar o salão do trono',         'Vela Escura', 2),
  ('Astaroth',     'Decorar a biblioteca proibida',    'Cabeça de Bode', 2),
  ('Astaroth',     'Decorar a biblioteca proibida',    'Vela Escura', 2),
  ('Leviatã',      'Reforçar as muralhas',             'Escudo de Leviatã', 3),
  ('Leviatã',      'Reforçar as muralhas',             'Água do Mal', 2),
  ('Behemoth',     'Reforçar a arena',                 'Escudo de Leviatã', 3),
  ('Behemoth',     'Reforçar a arena',                 'Água do Mal', 2),
  ('Azazel',       'PROVA DO FISCAL: armar o exército','Tridente de Ferro Infernal', 3),
  ('Azazel',       'PROVA DO FISCAL: armar o exército','Machado de Ossos', 2),
  ('Azazel',       'PROVA DO FISCAL: armar o exército','Chicote Espinho de Metal de Sangue', 2),

  ('Lilith',       'Banquete da eternidade',           'Poção da Juventude Eterna', 2),
  ('Lilith',       'Banquete da eternidade',           'Sangue de Pentagrama', 2),
  ('Asmodeu',      'Presente para a corte',            'Poção da Juventude Eterna', 2),
  ('Asmodeu',      'Presente para a corte',            'Sangue de Pentagrama', 2),
  ('Abaddon',      'Festa sem fim',                    'Especiaria da Gula', 3),
  ('Abaddon',      'Festa sem fim',                    'Lágrimas de Inocentes', 2),
  ('Mefistófeles', 'Degustação maldita',               'Especiaria da Gula', 3),
  ('Mefistófeles', 'Degustação maldita',               'Lágrimas de Inocentes', 2),
  ('Leviatã',      'PROVA DO ORGULHO: muralhas de Leviatã', 'Escudo de Leviatã', 3),
  ('Leviatã',      'PROVA DO ORGULHO: muralhas de Leviatã', 'Água do Mal', 2),
  ('Leviatã',      'PROVA DO ORGULHO: muralhas de Leviatã', 'Cruz Invertida', 2),

  ('Baal',         'Relíquias do trono',               'Chama Eterna', 1),
  ('Baal',         'Relíquias do trono',               'Altar Demoníaco', 2),
  ('Baal',         'Relíquias do trono',               'Cruz Invertida', 2),
  ('Belzebu',      'Banquete do Senhor das Moscas',    'Chama Eterna', 1),
  ('Belzebu',      'Banquete do Senhor das Moscas',    'Poção da Obsessão', 2),
  ('Belzebu',      'Banquete do Senhor das Moscas',    'Especiaria da Gula', 2),
  ('Mamon',        'O cofre eterno',                   'Coroa de Espinhos Negros', 1),
  ('Mamon',        'O cofre eterno',                   'Escudo de Leviatã', 3),
  ('Mamon',        'O cofre eterno',                   'Tridente de Ferro Infernal', 2),
  ('Lilith',       'Obsessão eterna',                  'Coroa de Espinhos Negros', 1),
  ('Lilith',       'Obsessão eterna',                  'Poção da Obsessão', 3),
  ('Belzebu',      'A COBRANÇA FINAL: pacto de Belzebu','Grimório Proibido', 1),
  ('Belzebu',      'A COBRANÇA FINAL: pacto de Belzebu','Essência do Abismo', 1),
  ('Belzebu',      'A COBRANÇA FINAL: pacto de Belzebu','Poção da Juventude Eterna', 3),

  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Poção de Ano de Vida', 5),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Altar Demoníaco', 2),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Lágrimas de Inocentes', 3),
  ('Lúcifer',      'CONTRATO FINAL: anos de vida para o trono', 'Chama Eterna', 1);

-- Esconde contratos de teste antigos (os que não têm grupo). Não apaga nada.
UPDATE contratos SET concluido = TRUE WHERE grupo IS NULL;

-- Contratos de versões anteriores que não existem mais nesta lista ficam escondidos para sempre
UPDATE contratos c
   SET concluido = TRUE, grupo = NULL
 WHERE c.grupo IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM tmp_contratos t WHERE t.demonio = c.demonio AND t.descricao = c.descricao);

-- Atualiza contratos que já existiam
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

-- Remove itens antigos que não fazem mais parte do contrato
DELETE FROM contrato_itens ci
 USING contratos c
 WHERE ci.contrato_id = c.id
   AND EXISTS (SELECT 1 FROM tmp_itens t WHERE t.demonio = c.demonio AND t.descricao = c.descricao)
   AND NOT EXISTS (SELECT 1 FROM tmp_itens t
                     JOIN produtos p ON lower(p.nome) = lower(t.produto)
                    WHERE t.demonio = c.demonio AND t.descricao = c.descricao AND p.id = ci.produto_id);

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
  ('Balcão Reforçado',          'Demônios pagam melhor por atendimento rápido', 100, 'LUCRO',      10),
  ('Placa em Chamas',           'Mais fama no inferno, mais gorjeta',           180, 'LUCRO',      15),
  ('Selo de Belzebu',           'Parceria oficial com o Senhor das Moscas',     300, 'LUCRO',      25),
  ('Ampulheta Maldita',         'O tempo passa mais devagar para os clientes',  120, 'PACIENCIA',  30),
  ('Ampulheta Eterna',          'Demônios esperam muito mais',                  250, 'PACIENCIA',  45),
  ('Prateleiras Infernais',     'Cabe mais produto no estoque',                 150, 'CAPACIDADE',  5),
  -- novos (fim de jogo, caros de propósito: você não consegue comprar tudo)
  ('Cofre Blindado',            'Lucro de verdade para quem já é grande',       450, 'LUCRO',      20),
  ('Prateleiras Abissais',      'Um depósito sem fundo',                        400, 'CAPACIDADE',  5),
  ('Ampulheta do Tempo Parado', 'Quase parar o tempo para os demônios',         500, 'PACIENCIA',  60);

UPDATE upgrades u
   SET descricao = t.descricao, custo = t.custo, tipo = t.tipo, valor = t.valor
  FROM tmp_upgrades t
 WHERE lower(u.nome) = lower(t.nome);

INSERT INTO upgrades(nome, descricao, custo, tipo, valor)
SELECT t.nome, t.descricao, t.custo, t.tipo, t.valor
  FROM tmp_upgrades t
 WHERE NOT EXISTS (SELECT 1 FROM upgrades u WHERE lower(u.nome) = lower(t.nome));
