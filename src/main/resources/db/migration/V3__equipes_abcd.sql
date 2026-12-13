-- Equipes operacionais independentes da escala; unidade/campus será associado depois.
INSERT INTO equipes (id, organizacao_id, unidade_id, nome, situacao, criado_em)
SELECT '11eebc99-9c0b-4ef8-bb6d-6bb9bd380b01', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', NULL, 'Equipe A', 'ATIVA', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipes WHERE organizacao_id='a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' AND nome='Equipe A');
INSERT INTO equipes (id, organizacao_id, unidade_id, nome, situacao, criado_em)
SELECT '11eebc99-9c0b-4ef8-bb6d-6bb9bd380b02', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', NULL, 'Equipe B', 'ATIVA', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipes WHERE organizacao_id='a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' AND nome='Equipe B');
INSERT INTO equipes (id, organizacao_id, unidade_id, nome, situacao, criado_em)
SELECT '11eebc99-9c0b-4ef8-bb6d-6bb9bd380c03', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', NULL, 'Equipe C', 'ATIVA', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipes WHERE organizacao_id='a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' AND nome='Equipe C');
INSERT INTO equipes (id, organizacao_id, unidade_id, nome, situacao, criado_em)
SELECT '11eebc99-9c0b-4ef8-bb6d-6bb9bd380d04', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', NULL, 'Equipe D', 'ATIVA', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipes WHERE organizacao_id='a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' AND nome='Equipe D');
