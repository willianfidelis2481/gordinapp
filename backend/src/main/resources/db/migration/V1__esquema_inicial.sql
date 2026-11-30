-- GordinApp - esquema inicial (Macro Entrega 2)

CREATE TABLE usuario (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    senha_hash  VARCHAR(100) NOT NULL,
    perfil      VARCHAR(20)  NOT NULL CHECK (perfil IN ('ADMIN', 'VENDEDOR')),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE vendedor (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT UNIQUE REFERENCES usuario (id),
    nome        VARCHAR(100) NOT NULL,
    telefone    VARCHAR(20),
    ativo       BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE produto (
    id                 BIGSERIAL PRIMARY KEY,
    sabor              VARCHAR(60)   NOT NULL,
    categoria          VARCHAR(40),
    preco              NUMERIC(10,2) NOT NULL CHECK (preco > 0),
    comissao_unitaria  NUMERIC(10,2) NOT NULL CHECK (comissao_unitaria >= 0),
    ativo              BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE carrinho (
    id            BIGSERIAL PRIMARY KEY,
    codigo        VARCHAR(20) NOT NULL UNIQUE,
    status        VARCHAR(20) NOT NULL CHECK (status IN ('ATIVO', 'MANUTENCAO', 'INATIVO')),
    nfc_uid       VARCHAR(32) UNIQUE,
    slug_publico  VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE saida (
    id                   BIGSERIAL PRIMARY KEY,
    carrinho_id          BIGINT    NOT NULL REFERENCES carrinho (id),
    vendedor_id          BIGINT    NOT NULL REFERENCES vendedor (id),
    data_hora_saida      TIMESTAMP NOT NULL DEFAULT NOW(),
    data_hora_devolucao  TIMESTAMP,
    status               VARCHAR(20) NOT NULL CHECK (status IN ('ABERTA', 'FECHADA'))
);

-- RN01 e RN02: no máximo uma saída aberta por carrinho e por vendedor
CREATE UNIQUE INDEX ux_saida_carrinho_aberta ON saida (carrinho_id) WHERE status = 'ABERTA';
CREATE UNIQUE INDEX ux_saida_vendedor_aberta ON saida (vendedor_id) WHERE status = 'ABERTA';

CREATE TABLE item_saida (
    id                 BIGSERIAL PRIMARY KEY,
    saida_id           BIGINT        NOT NULL REFERENCES saida (id),
    produto_id         BIGINT        NOT NULL REFERENCES produto (id),
    qtd_saida          INTEGER       NOT NULL CHECK (qtd_saida > 0),
    qtd_devolvida      INTEGER       NOT NULL DEFAULT 0 CHECK (qtd_devolvida >= 0),
    qtd_avaria         INTEGER       NOT NULL DEFAULT 0 CHECK (qtd_avaria >= 0),
    preco_unitario     NUMERIC(10,2) NOT NULL,
    comissao_unitaria  NUMERIC(10,2) NOT NULL,
    -- RN03: devolvido + avaria não pode passar do que saiu
    CHECK (qtd_devolvida + qtd_avaria <= qtd_saida),
    UNIQUE (saida_id, produto_id)
);

CREATE TABLE acerto (
    id               BIGSERIAL PRIMARY KEY,
    saida_id         BIGINT        NOT NULL UNIQUE REFERENCES saida (id),
    valor_bruto      NUMERIC(10,2) NOT NULL,
    valor_comissao   NUMERIC(10,2) NOT NULL,
    valor_liquido    NUMERIC(10,2) NOT NULL,
    valor_pago       NUMERIC(10,2) NOT NULL DEFAULT 0,
    status           VARCHAR(20)   NOT NULL CHECK (status IN ('PENDENTE', 'PARCIAL', 'PAGO')),
    forma_pagamento  VARCHAR(20)   CHECK (forma_pagamento IN ('DINHEIRO', 'PIX', 'CARTAO')),
    atualizado_em    TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE manutencao (
    id           BIGSERIAL PRIMARY KEY,
    carrinho_id  BIGINT        NOT NULL REFERENCES carrinho (id),
    data         DATE          NOT NULL,
    descricao    VARCHAR(255)  NOT NULL,
    custo        NUMERIC(10,2) CHECK (custo >= 0)
);

CREATE INDEX ix_saida_data ON saida (data_hora_saida);
CREATE INDEX ix_item_saida_produto ON item_saida (produto_id);
