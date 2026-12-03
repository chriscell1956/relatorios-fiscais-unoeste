-- Fundacao inicial da Central de Relatorios
-- Identificadores UUID sao gerados pela aplicacao (Java), nao pelo banco.
-- Compatibilidade pretendida: H2 2.x e PostgreSQL.

CREATE TABLE organizacoes (
    id UUID PRIMARY KEY,
    nome VARCHAR(180) NOT NULL,
    nome_fantasia VARCHAR(180),
    documento VARCHAR(30),
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE
);

CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    nome VARCHAR(180) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    ultimo_acesso_em TIMESTAMP WITH TIME ZONE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE
);

CREATE TABLE vinculos_usuarios (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    perfil VARCHAR(40) NOT NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_vinculos_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_vinculos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT uq_vinculo_usuario_organizacao UNIQUE (organizacao_id, usuario_id)
);

CREATE TABLE unidades (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    nome VARCHAR(160) NOT NULL,
    cidade VARCHAR(120),
    estado VARCHAR(2),
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_unidades_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT uq_unidade_nome UNIQUE (organizacao_id, nome)
);

CREATE TABLE equipes (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    unidade_id UUID,
    nome VARCHAR(120) NOT NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_equipes_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_equipes_unidade FOREIGN KEY (unidade_id) REFERENCES unidades(id),
    CONSTRAINT uq_equipe_nome UNIQUE (organizacao_id, nome)
);

CREATE TABLE codigos_dp (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    codigo VARCHAR(40) NOT NULL,
    descricao VARCHAR(180),
    carga_horaria_semanal DECIMAL(7,2),
    carga_horaria_mensal DECIMAL(7,2),
    observacoes TEXT,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_codigos_dp_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT uq_codigo_dp UNIQUE (organizacao_id, codigo)
);

CREATE TABLE vigilantes (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    usuario_id UUID,
    unidade_id UUID,
    equipe_id UUID,
    codigo_dp_id UUID,
    matricula VARCHAR(40) NOT NULL,
    nome VARCHAR(180) NOT NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_vigilantes_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_vigilantes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_vigilantes_unidade FOREIGN KEY (unidade_id) REFERENCES unidades(id),
    CONSTRAINT fk_vigilantes_equipe FOREIGN KEY (equipe_id) REFERENCES equipes(id),
    CONSTRAINT fk_vigilantes_codigo_dp FOREIGN KEY (codigo_dp_id) REFERENCES codigos_dp(id),
    CONSTRAINT uq_vigilante_matricula UNIQUE (organizacao_id, matricula),
    CONSTRAINT uq_vigilante_usuario UNIQUE (usuario_id)
);

CREATE TABLE plantoes (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    fiscal_id UUID NOT NULL,
    unidade_id UUID,
    inicio_em TIMESTAMP WITH TIME ZONE NOT NULL,
    fim_em TIMESTAMP WITH TIME ZONE,
    situacao VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_plantoes_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_plantoes_fiscal FOREIGN KEY (fiscal_id) REFERENCES vigilantes(id),
    CONSTRAINT fk_plantoes_unidade FOREIGN KEY (unidade_id) REFERENCES unidades(id)
);

CREATE TABLE relatorios (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    plantao_id UUID NOT NULL UNIQUE,
    fiscal_id UUID NOT NULL,
    data_relatorio DATE NOT NULL,
    data_ocorrencia TIMESTAMP WITH TIME ZONE,
    texto_relatorio TEXT,
    importancia VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    situacao VARCHAR(25) NOT NULL DEFAULT 'EM_EDICAO',
    entregue_em TIMESTAMP WITH TIME ZONE,
    lido_em TIMESTAMP WITH TIME ZONE,
    lido_por_usuario_id UUID,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_relatorios_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_relatorios_plantao FOREIGN KEY (plantao_id) REFERENCES plantoes(id),
    CONSTRAINT fk_relatorios_fiscal FOREIGN KEY (fiscal_id) REFERENCES vigilantes(id),
    CONSTRAINT fk_relatorios_leitor FOREIGN KEY (lido_por_usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE tratativas (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    relatorio_id UUID NOT NULL,
    criado_por_usuario_id UUID NOT NULL,
    responsavel_usuario_id UUID,
    trecho_selecionado TEXT NOT NULL,
    descricao TEXT,
    importancia VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    situacao VARCHAR(25) NOT NULL DEFAULT 'PENDENTE',
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizada_em TIMESTAMP WITH TIME ZONE,
    concluida_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_tratativas_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_tratativas_relatorio FOREIGN KEY (relatorio_id) REFERENCES relatorios(id),
    CONSTRAINT fk_tratativas_criador FOREIGN KEY (criado_por_usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_tratativas_responsavel FOREIGN KEY (responsavel_usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE mensagens_tratativas (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    tratativa_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    mensagem TEXT NOT NULL,
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_mensagens_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_mensagens_tratativa FOREIGN KEY (tratativa_id) REFERENCES tratativas(id),
    CONSTRAINT fk_mensagens_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE modulos (
    id UUID PRIMARY KEY,
    codigo VARCHAR(60) NOT NULL UNIQUE,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE planos (
    id UUID PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE planos_modulos (
    id UUID PRIMARY KEY,
    plano_id UUID NOT NULL,
    modulo_id UUID NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_planos_modulos_plano FOREIGN KEY (plano_id) REFERENCES planos(id),
    CONSTRAINT fk_planos_modulos_modulo FOREIGN KEY (modulo_id) REFERENCES modulos(id),
    CONSTRAINT uq_plano_modulo UNIQUE (plano_id, modulo_id)
);

CREATE TABLE assinaturas (
    id UUID PRIMARY KEY,
    organizacao_id UUID NOT NULL,
    plano_id UUID NOT NULL,
    situacao VARCHAR(25) NOT NULL DEFAULT 'EM_TESTE',
    inicio_em TIMESTAMP WITH TIME ZONE NOT NULL,
    fim_em TIMESTAMP WITH TIME ZONE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_assinaturas_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_assinaturas_plano FOREIGN KEY (plano_id) REFERENCES planos(id)
);

CREATE TABLE registros_auditoria (
    id UUID PRIMARY KEY,
    organizacao_id UUID,
    usuario_id UUID,
    tipo_acao VARCHAR(80) NOT NULL,
    entidade VARCHAR(80) NOT NULL,
    entidade_id UUID,
    detalhes TEXT,
    registrado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_auditoria_organizacao FOREIGN KEY (organizacao_id) REFERENCES organizacoes(id),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE INDEX idx_vinculos_usuario ON vinculos_usuarios(usuario_id);
CREATE INDEX idx_vigilantes_unidade ON vigilantes(unidade_id);
CREATE INDEX idx_plantoes_fiscal_inicio ON plantoes(fiscal_id, inicio_em);
CREATE INDEX idx_relatorios_organizacao_data ON relatorios(organizacao_id, data_relatorio);
CREATE INDEX idx_tratativas_relatorio ON tratativas(relatorio_id);
CREATE INDEX idx_tratativas_situacao ON tratativas(organizacao_id, situacao);
CREATE INDEX idx_mensagens_tratativa_data ON mensagens_tratativas(tratativa_id, criada_em);
CREATE INDEX idx_auditoria_organizacao_data ON registros_auditoria(organizacao_id, registrado_em);
