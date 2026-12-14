-- Módulo 29: banco de dados do cadastro de clientes e produtos
--
-- Antes: crie o banco vendas_online_2 e abra o Query Tool nele.
-- Depois: execute este arquivo inteiro, uma única vez, com o usuário postgres.

CREATE TABLE tb_cliente_2 (
    id BIGINT,
    nome VARCHAR(50) NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    CONSTRAINT pk_id_cliente_2 PRIMARY KEY (id),
    CONSTRAINT uq_codigo_cliente_2 UNIQUE (codigo)
);

CREATE SEQUENCE sq_cliente_2 START 1 INCREMENT 1 OWNED BY tb_cliente_2.id;

CREATE TABLE tb_produto_2 (
    id BIGINT,
    codigo VARCHAR(50) NOT NULL,
    nome VARCHAR(50) NOT NULL,
    valor NUMERIC(10, 2) NOT NULL,
    CONSTRAINT pk_id_produto_2 PRIMARY KEY (id),
    CONSTRAINT uq_codigo_produto_2 UNIQUE (codigo),
    CONSTRAINT check_valor_produto_2 CHECK (valor > 0)
);

CREATE SEQUENCE sq_produto_2 START 1 INCREMENT 1 OWNED BY tb_produto_2.id;

-- Usuário só para este projeto. Ele usa as duas tabelas, mas não pode criar nem apagar tabelas.
CREATE ROLE ebac LOGIN PASSWORD 'ebac';

GRANT SELECT, INSERT, UPDATE, DELETE ON tb_cliente_2, tb_produto_2 TO ebac;
GRANT USAGE ON SEQUENCE sq_cliente_2, sq_produto_2 TO ebac;
