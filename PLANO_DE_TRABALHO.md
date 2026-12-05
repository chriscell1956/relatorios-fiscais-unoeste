# Plano de trabalho

## Status da implantação

| Item | Responsável | Status | Observação |
|---|---|---|---|
| Provisionar PostgreSQL Azure e banco `relatorios` | Coordenador | Concluído | Servidor `unoeste-central-pg-cr`; autenticação Microsoft Entra. |
| Habilitar identidade gerenciada na VM CHRIS e mapear usuário PostgreSQL | Coordenador | Concluído | Role `CHRIS` criada; conexão e criação no schema `public` concedidas em `relatorios`. Regra temporária do Cloud Shell removida; firewall permite somente a VM. |
| Preparar perfil Spring Azure para a identidade CHRIS | Coordenador | Concluído | `application-azure.properties` usa `CHRIS` como padrão de `DB_USERNAME`; a aplicação ainda não foi implantada/iniciada. |
| Diagnosticar o checkout local | Coordenador | Concluído | Branch `feature/fundacao-multitenant`; foram preservadas mudanças preexistentes. |
| Padronizar os pacotes Java em português | Coordenador | Concluído | Pastas entidade, controlador e configuração; compilação e teste local conferidos. |
| Instalar e iniciar Gateway OpenClaw local | Coordenador | Aguardando configuração pelo Companion | Verificação atual: Gateway parado, `ws://127.0.0.1:18789` recusa conexão e não existe a distro WSL `OpenClawGateway` (somente `Debian`). O CLI foi bloqueado pelo modo de supervisor externo. Próximo caminho: Companion → Configurações → Geral → Gateway local → Abrir configuração. Antes de instalar/substituir, conferir como preservar o perfil que já contém os agentes cadastrados. |
| Conectar provedor de IA no OpenClaw | Coordenador | Configurado; geração não verificada | `openclaw agents list --json` mostra o modelo `openai/gpt-6-luna` para o agente principal e os especialistas. Nenhuma chamada de geração foi feita nesta etapa. |
| Criar equipe OpenClaw e restringir delegação | Coordenador | Configurado; Gateway indisponível | `main` foi identificado como Coordenador; criados `analista-negocios`, `dba`, `backend`, `frontend`, `seguranca`, `qa` e `auditor`, cada um com workspace e instruções de papel. `main.subagents.allowAgents` lista os sete e `delegationMode` está em `prefer`. O tutor acadêmico ficará para criação manual. O Gateway atual está parado, então a equipe não está disponível na conversa até o Companion concluir a configuração local. |
| Criar documentação de operação e produto | Coordenador | Concluído | Contexto, regras, arquitetura, decisões, pendências, este plano e o guia de operação dos agentes. |
| Verificar carga e delegação no OpenClaw instalado | Coordenador | Pendente | Cadastro dos agentes e configuração de delegação verificados pela CLI. Ainda não foi feita uma chamada de teste ao modelo nem uma delegação real. |
| Conectar o IntelliJ ao PostgreSQL Azure | Coordenador | Aguardando rota privada | Firewall permite somente a VM CHRIS; não há credencial local para o usuário Entra/managed identity. Usar túnel privado autorizado antes de cadastrar a fonte no IntelliJ; não aplicar migrations. |
| Mapear materiais acadêmicos locais | Professor acadêmico | Parcial | `D:\Faculdade` contém materiais de Banco de Dados II; `D:\Unoeste\Projeto B3` contém DWG/PDF/PNG sem curso/tema confirmados. |
| Consultar Unipod | Professor acadêmico | Aguardando endereço | Página de favorito não foi aberta; endereço HTTPS direto ainda não foi informado. |
| Planejar busca semântica/RAG | Coordenador | Planejado | Sem implementação ou escolha de serviço; priorizar processamento local. |

## Fluxo padrão para novas solicitações

1. Coordenador lê contexto, estado Git e documentação relevante.
2. Registra objetivo, critérios e dependências.
3. Delega apenas as partes necessárias, com limites claros de arquivos.
4. Integra entregas e pede revisão/QA conforme o impacto.
5. Corrige achados e atualiza este arquivo, decisões e pendências.
6. Reporta evidências, comandos realmente executados, resultados e limitações.

## Convenção de status

Use `Pendente`, `Em andamento`, `Aguardando revisão`, `Aguardando usuário`, `Bloqueado` ou `Concluído`. Inclua responsável e evidência; não marque progresso especulativo.

## Execucao local — 2026-12-04

- O JAR foi recompilado com JDK 21 pelo Maven embarcado na IntelliJ; `mvn clean package -DskipTests` passou.
- `mvn test` passou: 1 teste confere somente as 17 tabelas da migration V1.
- Foi corrigido localmente um UUID inválido na vinculação fiscal da migration V2. As migrations V1 e V2 foram aplicadas em H2 em memória descartável.
- A aplicação iniciou em `127.0.0.1:18080`; a tela do plantão respondeu HTTP 200 e um relatório sintético foi gravado e exibido no H2 temporário.
- Nenhum acesso, migration ou dado do Azure foi executado. O SSH para `chris@4.221.171.184` continua recusando a chave por `Permission denied (publickey)`.
- O teste local revelou que `/plantao/**` está liberado sem autenticação. Não publicar esse fluxo externamente até definir e verificar autenticação e autorização.
- O checkout permanece na branch `feature/fundacao-multitenant`, com mudanças locais preservadas; nenhuma alteração foi commitada ou enviada.

## Diagnostico OpenClaw — 2026-12-04

- `clawctl status` confirmou o Gateway local ativo na porta 18789; `gateway.mode` está como `local`.
- O Gateway deste computador lista 5 sessões (4 do `main`, 1 do `professor-academico`), sem nodes pareados e sem transcrições Codex/Claude disponíveis para importação em prévia.
- O workspace `workspace-clean` existe, mas o Git o recusava por proprietário diferente (`BUILTIN\Administradores` versus usuário do Gateway `N2-V4`). Foi adicionada uma exceção `safe.directory` somente para esse caminho; `git status` passou a funcionar. Falta o usuário reenviar uma mensagem curta para confirmar a preparação do workspace pela interface.
- Foi criado um arquivo local de backup com checksum verificado. O utilitário avisou que bases SQLite estavam abertas e foram arquivadas sem snapshot/integrity checks; tratar como cópia auxiliar, não como restauração garantida.
- Nenhuma sessão foi importada/restaurada ou removida. O histórico que existe no Gateway do computador do trabalho não está acessível nesta instalação; é necessário usar o Gateway que o possui ou transportar um backup originado nele.

## Diagnostico apos reinicio — 2026-12-04

- Gateway e sessao isolada continuam ativos após reiniciar o PC; a porta local 18789 responde. A exceção Git `safe.directory` permaneceu e `git status` no workspace-clean não acusa mais proprietário duvidoso.
- A resolução DNS e o handshake TLS para `generativelanguage.googleapis.com` e `api.openai.com` funcionaram sem enviar prompts nem usar API.
- A cadeia global segue `google/gemini-3.8-flash` → `google/gemini-3.5-flash-lite` → `openai/gpt-5.6-luna`.
- Nos 100 eventos recentes do Gateway apareceram múltiplos registros HTTP 429 e alguns 503; isso é compatível com limite/indisponibilidade do provedor e não com bloqueio geral da rede local. Nenhuma chamada de geração foi feita nesta verificação.
- Após o reinício, o Gateway ainda lista 5 sessões: 4 do `main` e 1 do `professor-academico`.

## Gateway apos reinicio — 2026-12-05

- A tentativa `openclaw gateway start` foi bloqueada porque o ciclo de vida e controlado externamente pelo `clawctl`.
- `clawctl gateway-service start --json` iniciou o Gateway; depois a verificacao confirmou `running`, porta local 18789 acessivel e 5 sessoes mantidas (4 `main`, 1 `professor-academico`).
- Nenhuma sessao foi restaurada, importada ou removida. A UI precisa apenas atualizar/reconectar.
- A instabilidade 429/503 do provedor e separada do estado do Gateway e pode continuar.
