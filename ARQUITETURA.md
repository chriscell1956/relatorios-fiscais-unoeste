# Arquitetura

## Produto

O repositório atual contém uma aplicação Java/Spring com templates server-side, JPA, configuração H2/PostgreSQL e Flyway. A fonte de verdade para versões e configuração é o checkout local e seus arquivos, não o diagnóstico do clone público.

O modelo de dados adota nomes em português, UUID, organização explícita nas tabelas operacionais e chaves estrangeiras compostas para preservar isolamento entre organizações. A migration inicial define 17 tabelas. Leia `documentos/estrutura-banco-dados.md` e a própria migration antes de tocar no schema.

## Equipe OpenClaw

- Agente principal: coordenador do OpenClaw.
- Especialistas previstos: `analista-negocios`, `dba`, `backend`, `frontend`, `seguranca`, `qa`, `auditor` e `professor-academico`.
- Usar a delegação nativa do OpenClaw com lista explícita de agentes permitidos; especialistas não delegam a outros agentes.
- O auditor e o professor acadêmico são somente leitores. O tutor consulta materiais originais autorizados nos locais de origem; não copia originais para este repositório.
- Cada agente tem workspace e sessões próprios. A delegação é coordenada pelo agente principal, não representa uma fila persistente em segundo plano. O coordenador registra progresso real em `PLANO_DE_TRABALHO.md`.
- A configuração do Gateway fica no perfil local do OpenClaw; este repositório guarda contexto, regras e documentação do produto.

## Estudos e busca de materiais

Manter materiais originais nas pastas acadêmicas. Quando necessário, propor uma etapa local de catalogação e extração de texto, com metadados de curso, disciplina, bimestre, professor (se conhecido), assunto, tipo, data e caminho de origem.

Uma futura busca semântica pode usar recuperação local (RAG) sobre texto extraído, devolvendo trechos e referência ao arquivo original. Ainda não há decisão de banco vetorial, embeddings, modelo, importador ou conectores. Começar por formatos que podem ser lidos localmente e não enviar arquivos a serviços externos sem autorização específica. O Drive e o Unipod dependem de acesso autorizado e de mecanismo compatível; não contornar autenticação ou proteções.

## Pacotes Java

Os pacotes Java do produto seguem a nomenclatura em português definida pelo usuário e pelo padrão acadêmico, como entidade, controlador e configuração. Diretórios estruturais exigidos por Maven/Spring permanecem nos nomes convencionais.
