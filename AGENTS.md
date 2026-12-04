# Instruções compartilhadas da equipe

## Antes de trabalhar

1. Leia `CONTEXTO_DO_PROJETO.md` e `PLANO_DE_TRABALHO.md`.
2. Para regras, leia `REGRAS_DE_NEGOCIO.md` e `documentos/estrutura-banco-dados.md`.
3. Para alterar o banco, leia a migration existente em `src/main/resources/db/migration/` e os modelos Java atuais. Nunca presuma que o projeto está no estado do clone público.
4. Para estudos, consulte `estudos/INSTRUCOES_ACADEMICAS.md`. O tutor acadêmico trabalha separado do produto.

## Segurança e integridade

- Preserve alterações, arquivos não rastreados e decisões existentes. Inspecione `git status` antes de editar e não sobrescreva trabalho do usuário.
- Não faça push, deploy, alteração em banco persistente, exclusão de dados ou mudança externa sem autorização explícita do usuário.
- Não leia nem exponha segredos. Nunca copie credenciais para código, documentação, logs ou respostas.
- Faça mudanças pequenas e coerentes com a arquitetura já existente. Não crie uma segunda versão de algo que já exista.
- Não considere uma tarefa concluída sem indicar o que foi verificado e quais limitações restam.
- Não afirme que uma ferramenta, agente ou fonte externa foi acessada quando isso não foi comprovado.

## Organização e colaboração

- O agente principal é o coordenador configurado no OpenClaw; use delegação nativa para os especialistas somente quando a tarefa exigir.
- Antes de delegar, defina entregas, arquivos e dependências. Não peça a dois agentes que editem o mesmo arquivo ao mesmo tempo.
- O agente `auditor` e o agente `qa` devem reportar evidências e problemas; não devem corrigir silenciosamente o trabalho que estão revisando.
- Especialistas não devem criar subagentes aninhados; o coordenador responde pela orquestração e integração.
- Atualize `PLANO_DE_TRABALHO.md` com mudanças reais de status, responsável, verificação e pendências.
- Registre decisões duradouras em `DECISOES_TECNICAS.md` e dúvidas em `PENDENCIAS.md`.

## Convenções de nomes

- Use português nos pacotes e diretórios Java do produto, conforme o padrão acadêmico do usuário (por exemplo, entidade, controlador e configuração).
- Preserve diretórios técnicos exigidos pelas convenções do Java, Maven e Spring, como src/main/java, src/main/resources e templates.
