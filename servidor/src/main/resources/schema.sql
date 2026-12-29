-- Estruturas mantidas pelo servidor (Tabela 1 do relatório e as que F4, F5 e a ajuda acrescentam).
CREATE TABLE IF NOT EXISTS area (
    id   VARCHAR(20) PRIMARY KEY,
    nome VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS utilizador (
    id                 VARCHAR(40) PRIMARY KEY,
    email              VARCHAR(120) NOT NULL UNIQUE,
    nome               VARCHAR(120) NOT NULL,
    area_id            VARCHAR(20) NOT NULL REFERENCES area (id),
    perfil             VARCHAR(20) NOT NULL,
    hash_palavra_passe VARCHAR(255),            -- Argon2id em formato PHC (inclui o sal)
    google_sub         VARCHAR(255) UNIQUE,
    falhas_login       INT NOT NULL DEFAULT 0,
    bloqueado_ate      TIMESTAMP(3) WITH TIME ZONE,
    criado_em          TIMESTAMP(3) WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS sessao (
    hash_sid      CHAR(64) PRIMARY KEY,
    utilizador_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    dispositivo   VARCHAR(120) NOT NULL,
    criada_em     TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    expira_em     TIMESTAMP(3) WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS tentativas_codigo (
    hash_sid      CHAR(64) PRIMARY KEY REFERENCES sessao (hash_sid) ON DELETE CASCADE,
    janela_inicio TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    contagem      INT NOT NULL
);

CREATE TABLE IF NOT EXISTS chave_publica (
    id            VARCHAR(40) PRIMARY KEY,
    utilizador_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    chave         VARCHAR(1000) NOT NULL,
    dispositivo   VARCHAR(120) NOT NULL,
    criada_em     TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    revogada_em   TIMESTAMP(3) WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS equipamento (
    id           VARCHAR(40) PRIMARY KEY,
    codigo       VARCHAR(40) NOT NULL UNIQUE,
    nome         VARCHAR(120) NOT NULL,
    tipo         VARCHAR(20) NOT NULL,
    categoria    VARCHAR(40) NOT NULL,
    descricao    VARCHAR(500) NOT NULL DEFAULT '',
    numero_serie VARCHAR(60) NOT NULL DEFAULT '',
    estado       VARCHAR(20) NOT NULL DEFAULT 'DISPONIVEL'
);

CREATE TABLE IF NOT EXISTS local_registado (
    id         VARCHAR(40) PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    tipo       VARCHAR(20) NOT NULL,
    lat        DOUBLE PRECISION,
    lng        DOUBLE PRECISION,
    raio       INT,
    criado_por VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS local_ssid (
    local_id VARCHAR(40) NOT NULL REFERENCES local_registado (id) ON DELETE CASCADE,
    ssid     VARCHAR(64) NOT NULL,
    PRIMARY KEY (local_id, ssid)
);

CREATE SEQUENCE IF NOT EXISTS pedido_seq START WITH 124;

CREATE TABLE IF NOT EXISTS pedido (
    id                  VARCHAR(40) PRIMARY KEY,
    tecnico_id          VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    solicitante_id      VARCHAR(40) REFERENCES utilizador (id),
    responsavel_id      VARCHAR(40) REFERENCES utilizador (id),
    responsavel_desde   TIMESTAMP(3) WITH TIME ZONE,
    estado              VARCHAR(30) NOT NULL,
    versao              INT NOT NULL,
    codigo              CHAR(6) NOT NULL,
    codigo_activo       CHAR(6) UNIQUE,         -- igual a codigo enquanto o pedido está activo (I4)
    hash_qr_token       CHAR(64) NOT NULL UNIQUE,
    criado_em           TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    expira_em           TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    data_devolucao      TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    local_id            VARCHAR(40) NOT NULL REFERENCES local_registado (id),
    nome_proprio        BOOLEAN NOT NULL,
    recebido_por_id     VARCHAR(40) REFERENCES utilizador (id),
    devolvido_em        TIMESTAMP(3) WITH TIME ZONE,
    ultimo_aviso_atraso TIMESTAMP(3) WITH TIME ZONE
);
CREATE INDEX IF NOT EXISTS pedido_estado ON pedido (estado);

CREATE TABLE IF NOT EXISTS item_pedido (
    pedido_id      VARCHAR(40) NOT NULL REFERENCES pedido (id),
    equipamento_id VARCHAR(40) NOT NULL REFERENCES equipamento (id),
    ordem          INT NOT NULL,
    PRIMARY KEY (pedido_id, equipamento_id)
);

-- Todos os que já responderam pelo pedido: é o que o põe no histórico de ambos após um repasse.
CREATE TABLE IF NOT EXISTS pedido_responsavel (
    pedido_id     VARCHAR(40) NOT NULL REFERENCES pedido (id),
    utilizador_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    PRIMARY KEY (pedido_id, utilizador_id)
);

CREATE TABLE IF NOT EXISTS leitura_codigo (
    pedido_id     VARCHAR(40) NOT NULL REFERENCES pedido (id),
    utilizador_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    PRIMARY KEY (pedido_id, utilizador_id)
);

CREATE TABLE IF NOT EXISTS evento (
    seq       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pedido_id VARCHAR(40) NOT NULL REFERENCES pedido (id),
    tipo      VARCHAR(20) NOT NULL,
    titulo    VARCHAR(120) NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    data_hora TIMESTAMP(3) WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS relato_problema (
    id             VARCHAR(40) PRIMARY KEY,
    pedido_id      VARCHAR(40) NOT NULL REFERENCES pedido (id),
    equipamento_id VARCHAR(40) NOT NULL REFERENCES equipamento (id),
    autor_id       VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    tipo           VARCHAR(20) NOT NULL,
    descricao      VARCHAR(500) NOT NULL,
    data_hora      TIMESTAMP(3) WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS acto_responsabilidade (
    pedido_id     VARCHAR(40) NOT NULL REFERENCES pedido (id),
    ordem         INT NOT NULL,
    utilizador_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    tipo          VARCHAR(20) NOT NULL,
    data_hora     TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    dispositivo   VARCHAR(120) NOT NULL,
    lat           DOUBLE PRECISION,
    lng           DOUBLE PRECISION,
    chave_id      VARCHAR(40) REFERENCES chave_publica (id),
    mensagem      VARCHAR(2000),
    assinatura    VARCHAR(500),
    hash_anterior VARCHAR(64) NOT NULL,
    hash          CHAR(64) NOT NULL,
    PRIMARY KEY (pedido_id, ordem)
);

CREATE TABLE IF NOT EXISTS repasse (
    codigo          VARCHAR(20) PRIMARY KEY,
    pedido_id       VARCHAR(40) NOT NULL REFERENCES pedido (id),
    passante_id     VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    destinatario_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    local_descricao VARCHAR(120),
    criado_em       TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    estado          VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS repasse_offline (
    pedido_id                VARCHAR(40) NOT NULL REFERENCES pedido (id),
    codigo                   VARCHAR(40) NOT NULL,
    passante_id              VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    destinatario_id          VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    efectuado_em             TIMESTAMP(3) WITH TIME ZONE NOT NULL,
    local_descricao          VARCHAR(120),
    passante_dispositivo     VARCHAR(120),
    passante_chave_id        VARCHAR(40) REFERENCES chave_publica (id),
    passante_mensagem        VARCHAR(2000),
    passante_assinatura      VARCHAR(500),
    destinatario_dispositivo VARCHAR(120),
    destinatario_chave_id    VARCHAR(40) REFERENCES chave_publica (id),
    destinatario_mensagem    VARCHAR(2000),
    destinatario_assinatura  VARCHAR(500),
    estado                   VARCHAR(30) NOT NULL,
    PRIMARY KEY (pedido_id, codigo)
);

CREATE TABLE IF NOT EXISTS ajuda (
    id             VARCHAR(40) PRIMARY KEY,
    pedido_id      VARCHAR(40) NOT NULL REFERENCES pedido (id),
    solicitante_id VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    ajudador_id    VARCHAR(40) NOT NULL REFERENCES utilizador (id),
    estado         VARCHAR(30) NOT NULL,
    criada_em      TIMESTAMP(3) WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS resposta_idempotente (
    chave       CHAR(64) PRIMARY KEY,           -- resumo de X-Request-Id + utilizador
    impressao   CHAR(64) NOT NULL,              -- resumo do método, caminho e corpo
    codigo_http INT NOT NULL,
    corpo       VARBINARY(1000000) NOT NULL,    -- cifrado com uma chave derivada do X-Request-Id
    expira_em   TIMESTAMP(3) WITH TIME ZONE NOT NULL
);
