# Contexto do projeto

**Nome:** Central de Relatórios — Segurança Unoeste  
**Repositório local examinado:** `D:\relatorios-fiscais-unoeste`  
**Data do diagnóstico:** 2026-12-03

## Estado observado

- Checkout local na branch `feature/fundacao-multitenant`, com alterações preexistentes do usuário: `pom.xml` modificado, classes de modelo ainda não rastreadas e `src/main/resources/application-azure.properties` ainda não rastreado. Preserve esses arquivos.
- Aplicação Java com Spring Boot. As dependências e a versão efetiva devem ser confirmadas no `pom.xml` atual; não use o clone público como fonte do estado local.
- Há uma migration Flyway `V1__fundacao_portugues.sql` com 17 tabelas e índices, e documentação do modelo em `documentos/estrutura-banco-dados.md`.
- Há configuração local H2 e configuração Azure em arquivos separados. Nenhuma conexão persistente foi testada nesta implantação.
- A branch local e as mudanças não foram publicadas. Não fazer push.
- O checkout estava sem as instruções compartilhadas atuais antes desta preparação; este arquivo e `AGENTS.md` agora documentam o contexto para o OpenClaw e outros assistentes de código.

## Objetivo

Construir uma plataforma de relatórios de segurança, inicialmente usada pela Unoeste, mas preparada para organizações distintas. A aplicação deve preservar rastreabilidade, separar dados por organização e permitir o fluxo completo de registro, entrega, leitura, aditamentos e tratativas.

## Área acadêmica independente

O tutor acadêmico é uma área de estudo separada do produto. Fontes locais inicialmente identificadas:

- `D:\Faculdade\1 BIM`, `D:\Faculdade\2 BIM` e `D:\Faculdade\PO` — pastas de disciplinas, atividades, código e documentos.
- `D:\Unoeste\Projeto B3` — projeto com arquivos DWG, PDFs e imagens; o curso/tema exato ainda precisa ser confirmado pelos próprios materiais.
- Google Drive: `Meu Drive\Unoeste - Sistemas de Informação\2026\2º Semestre`, com pastas de bimestres. O 1º semestre contém pastas vazias no local inspecionado.
- Unipod: ainda não consultado. A sessão do navegador bloqueou acesso ao endereço interno dos favoritos; solicitar endereço HTTPS direto.

Não copiar esses materiais para o repositório. O tutor deve ler as fontes autorizadas no local e citar nome/caminho, sem transmitir conteúdo para serviço externo. Leia `estudos/INSTRUCOES_ACADEMICAS.md`.
