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
