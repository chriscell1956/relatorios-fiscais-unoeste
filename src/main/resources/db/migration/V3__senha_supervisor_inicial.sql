-- Credencial temporaria do supervisor de homologacao.
-- Deve ser trocada no primeiro acesso antes da abertura externa.
UPDATE usuarios
SET senha_hash = '$2a$10$t0DIGzVzTwezelfsYCKLwuQhW4FwOg.vECmlmgkb/PVoFfiBDV4zq',
    atualizado_em = CURRENT_TIMESTAMP
WHERE email = 'fabio.felix@unoeste.br';
