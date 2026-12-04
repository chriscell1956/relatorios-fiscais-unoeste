# Decisões técnicas

## 2026-12-03 — Equipe coordenada no OpenClaw

- O usuário corrigiu a ferramenta pretendida: OpenClaw, não OpenCode.
- Usar um agente coordenador e delegação nativa do OpenClaw para especialistas, com allowlist e permissões mínimas.
- Não fixar modelos ou provedores no repositório; a escolha depende do provedor autenticado no OpenClaw.
- Manter revisão e QA como etapas registradas; não presumir execução contínua em segundo plano.
- O Gateway local e o plugin oficial `@openclaw/codex` foram instalados. O usuário concluiu o login Codex por código de dispositivo e o perfil OAuth está utilizável.
- A ativação do modelo ainda falha: o assistente informa que o modelo padrão não foi encontrado; o catálogo local listou `openai/gpt-6-luna` e `openai/gpt-5.6-luna`. A operação de provedor ficou pendente após reiniciar o Gateway, e a UI local pede pareamento do navegador com acesso de administrador.
- Não conceder pareamento administrativo nem iniciar agentes sem confirmar o escopo efetivo de permissões e configurar o modo Guardian/workspace-write. O Gateway responde em loopback, mas o cliente CLI atual só tem escopo connect-only.
- O banco Azure `relatorios` aceita conexões apenas da VM CHRIS; o usuário PostgreSQL `CHRIS` é a identidade gerenciada da VM, não uma credencial local para o IntelliJ. A conexão local exige uma rota privada/túnel e autenticação apropriada; não abrir acesso público.
- Acesso a materiais acadêmicos deve permanecer restrito a pastas identificadas e autorizadas, sem varredura em massa de backups pessoais.

## 2026-12-03 — Fontes acadêmicas locais e privacidade

- Manter originais no lugar; não copiar materiais acadêmicos para o repositório do produto.
- Não enviar documentos a serviços de embeddings, modelos ou terceiros sem autorização específica.
- Busca RAG fica como proposta para uma fase futura; primeiro verificar formatos, fontes, acesso, rastreabilidade e preferência por processamento local.

## 2026-12-04 — Pacotes Java em português

- Seguir o padrão acadêmico do usuário para diretórios/pacotes Java do produto: entidade, controlador e configuração; não usar model, entity ou controller nesses pacotes.
- Manter os diretórios técnicos convencionais de Java/Maven/Spring quando necessários para descoberta e funcionamento da aplicação.
