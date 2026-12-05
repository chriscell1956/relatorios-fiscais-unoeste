-- Carga inicial de dados reais extraidos da Escala de Dezembro de 2026
-- Respeita o modelo multi-tenant e chaves UUID

-- 1. Inserir Organizacao Padrao
INSERT INTO organizacoes (id, nome, nome_fantasia, documento, situacao, criado_em)
VALUES ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Universidade Oeste Paulista - Unoeste', 'Segurança Unoeste', '12.345.678/0001-99', 'ATIVA', CURRENT_TIMESTAMP);

-- 2. Inserir Usuarios Reais (Extraidos da Escala Oficial)
INSERT INTO usuarios (id, nome, email, senha_hash, situacao, criado_em)
VALUES 
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'FABIO FELIX DE LIMA', 'fabio.felix@unoeste.br', '$2a$10$dummyhash', 'ATIVO', CURRENT_TIMESTAMP),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'JOÃO CARLOS GALVÃO', 'joao.galvao@unoeste.br', '$2a$10$dummyhash', 'ATIVO', CURRENT_TIMESTAMP),
('c1eebc99-9c0b-4ef8-bb6d-6bb9bd380a34', 'MARCOS DOS SANTOS SABINO', 'marcos.sabino@unoeste.br', '$2a$10$dummyhash', 'ATIVO', CURRENT_TIMESTAMP);

-- 3. Inserir Vinculos com a Organizacao
INSERT INTO vinculos_usuarios (id, organizacao_id, usuario_id, perfil, situacao, criado_em)
VALUES 
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'SUPERVISOR', 'ATIVO', CURRENT_TIMESTAMP),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'FISCAL', 'ATIVO', CURRENT_TIMESTAMP),
('e1eebc99-9c0b-4ef8-bb6d-6bb9bd380a56', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'c1eebc99-9c0b-4ef8-bb6d-6bb9bd380a34', 'FISCAL', 'ATIVO', CURRENT_TIMESTAMP);

-- 4. Inserir Unidades
INSERT INTO unidades (id, organizacao_id, nome, cidade, estado, situacao, criado_em)
VALUES 
('f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Campus I - Sede Principal', 'Presidente Prudente', 'SP', 'ATIVA', CURRENT_TIMESTAMP),
('f1eebc99-9c0b-4ef8-bb6d-6bb9bd380a77', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Campus I - Diurno / Supervisão', 'Presidente Prudente', 'SP', 'ATIVA', CURRENT_TIMESTAMP);

-- 5. Inserir Equipes
INSERT INTO equipes (id, organizacao_id, unidade_id, nome, situacao, criado_em)
VALUES 
('01eebc99-9c0b-4ef8-bb6d-6bb9bd380a88', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', 'Equipe Escala Dezembro 2026', 'ATIVA', CURRENT_TIMESTAMP);

-- 6. Inserir Codigos DP
INSERT INTO codigos_dp (id, organizacao_id, codigo, descricao, carga_horaria_mensal, situacao, criado_em)
VALUES 
('02eebc99-9c0b-4ef8-bb6d-6bb9bd380a99', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'DP-12H', 'Plantão 12h - Escala Oficial Dezembro', 220.00, 'ATIVO', CURRENT_TIMESTAMP);

-- 7. Inserir Vigilantes / Fiscais Oficiais (Extraidos da Escala)
INSERT INTO vigilantes (id, organizacao_id, usuario_id, unidade_id, equipe_id, codigo_dp_id, matricula, nome, situacao, criado_em)
VALUES 
('03eebc99-9c0b-4ef8-bb6d-6bb9bd380aaa', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', '01eebc99-9c0b-4ef8-bb6d-6bb9bd380a88', '02eebc99-9c0b-4ef8-bb6d-6bb9bd380a99', '76154', 'JOÃO CARLOS GALVÃO', 'ATIVO', CURRENT_TIMESTAMP),
('03eebc99-9c0b-4ef8-bb6d-6bb9bd380aab', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'c1eebc99-9c0b-4ef8-bb6d-6bb9bd380a34', 'f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', '01eebc99-9c0b-4ef8-bb6d-6bb9bd380a88', '02eebc99-9c0b-4ef8-bb6d-6bb9bd380a99', '92335', 'MARCOS DOS SANTOS SABINO', 'ATIVO', CURRENT_TIMESTAMP);
