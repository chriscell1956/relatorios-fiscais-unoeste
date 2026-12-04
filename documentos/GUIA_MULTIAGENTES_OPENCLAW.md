# Guia da equipe multiagente no OpenClaw

## Como está organizada

O agente `main` aparece como **Coordenador**. Ele é o ponto de entrada e pode encaminhar tarefas para os especialistas:

| Agente | Papel |
|---|---|
| `analista-negocios` | Requisitos e regras do produto |
| `dba` | PostgreSQL, modelagem e migrations |
| `backend` | Java e Spring Boot |
| `frontend` | Interface, acessibilidade e responsividade |
| `seguranca` | Análise de segurança e privacidade |
| `qa` | Casos e execução de testes quando solicitados |
| `auditor` | Revisão independente, sem editar o trabalho revisado |

Cada especialista tem seu próprio espaço de trabalho em `D:\relatorios-fiscais-unoeste\.openclaw\workspaces`. As instruções do papel ficam em `AGENTS.md`. Todos herdam o modelo configurado para a instalação; criar agentes não treina um modelo novo.

O coordenador está configurado para preferir delegação e só pode escolher os sete agentes listados acima. Essa configuração foi conferida, mas a equipe ainda precisa de uma tarefa real para validar a delegação ponta a ponta.

## Quando o Companion abre sem conectar

### Tela 1 — Conexão

Abra **Configurações → Conexão**. Se aparecer **Can't reach gateway / Transport error** e o endereço salvo `ws://127.0.0.1:18789` estiver **Desconectado**, o Companion está aberto, mas o servidor Gateway não está rodando. O botão **Conectar** só tenta reconectar; ele não instala nem inicia um Gateway ausente.

### Tela 2 — Configuração do Gateway local

No Companion, abra **Configurações → Geral** e localize a seção **Gateway local**. Clique **Abrir configuração**. Essa é a rota do supervisor do Companion para configurar ou instalar o Gateway local; não use `openclaw gateway install` pelo CMD, porque esta instalação informou que o ciclo de vida é controlado pelo supervisor externo.

O assistente pode oferecer a instalação de um Gateway WSL gerenciado pelo aplicativo ou a configuração de um Gateway já existente. Leia a tela antes de confirmar uma substituição. Os agentes da equipe foram cadastrados no perfil local atual e ainda não foi verificado se o assistente migraria esses dados para outro Gateway.

### Tela 3 — Volta à conexão

Depois que o assistente concluir o Gateway, volte a **Configurações → Conexão**. O endereço local deve aparecer conectado. Se ainda estiver **Desconectado**, clique **Conectar** uma vez e leia a mensagem mostrada.

**O que foi verificado neste PC:** o endereço `ws://127.0.0.1:18789` recusou conexão, o Gateway estava parado, e `wsl --list --verbose` mostrou somente a distribuição `Debian` — não `OpenClawGateway`. A tentativa do comando CLI de instalar o serviço foi recusada porque o supervisor externo controla a instalação.

Na tela **Configurações → Geral**, **Iniciar com o Windows** inicia o Companion quando você entra no Windows. Isso não é o mesmo que iniciar o Gateway. Depois da configuração do Gateway gerenciado, o Companion deve cuidar do ciclo de vida dele; não deve ser necessário abrir um comando CMD a cada uso.

> Por enquanto, o documento descreve as telas e rótulos por texto; ele não contém capturas de tela do aplicativo.

## O que significa “treinar” um agente

No uso diário, você ajusta o agente com quatro coisas:

1. **Papel:** para que serve e o que deve entregar.
2. **Limites:** o que não deve fazer sem combinar com você.
3. **Materiais:** documentos e pastas exatos que pode consultar.
4. **Ajustes:** exemplos de respostas boas e correções nas instruções quando ele errar.

As instruções e os documentos mudam o contexto que o modelo consulta; não alteram os pesos do modelo nem fazem treinamento de IA do zero. Um agente também não deve afirmar que aprendeu um arquivo que não conseguiu acessar.

## Exercício: criar o tutor acadêmico pela interface

O tutor ficou para você criar e configurar manualmente:

### Tela 1 — Início do OpenClaw

Na barra lateral, abra o seletor de agente no alto da tela. Ele deve mostrar **Coordenador**. Clique nele e escolha **Novo agente**.

### Tela 2 — Novo agente

O formulário tem dois campos:

- **Nome:** `professor-academico`
- **Caminho do espaço de trabalho no Gateway:** `D:\relatorios-fiscais-unoeste\.openclaw\workspaces\professor-academico`

Confira o caminho e clique **Criar agente**. Se o botão estiver desativado ou aparecer o aviso de `operator.admin`, pare nesse ponto: a conexão da interface precisa ser reconectada com autorização administrativa. O pareamento anterior não mudou o escopo usado por esta tela.

### Tela 3 — Conversa do Professor Acadêmico

Depois da criação, confira se o seletor mostra `professor-academico`. A primeira conversa ainda não significa que o agente aprendeu a matéria; primeiro, dê a ele as instruções e os materiais autorizados.

### Tela 4 — Instruções do espaço de trabalho

Abra o workspace recém-criado no IntelliJ ou no Bloco de Notas e crie `AGENTS.md` dentro dele. Cole o modelo abaixo, salve e volte à conversa do professor. Não é preciso abrir o CMD.

### Tela 5 — Acesso aos materiais

No Companion, abra **Configurações → Ambiente restrito → Adicionar pasta**. Escolha somente a pasta da disciplina que quer usar e defina **Leitura**. Confira que `D:\` continua em **Sem acesso** e que a pasta do projeto de engenharia não recebeu permissão nova. Materiais acadêmicos diferentes podem ser adicionados depois, um por vez.

Se a janela de seleção de pasta aparecer, navegue até a pasta exata, selecione-a e confirme **Selecionar pasta**. De volta à lista, confira o caminho completo e a permissão antes de fechar a tela.

## Conectar a API Anthropic / Claude

É possível adicionar essa conta além da conexão OpenAI atual. Adicionar uma conta **não troca o modelo ativo automaticamente**; primeiro conecte e teste a chave, depois escolha em qual agente quer usar Claude. A API da Anthropic tem cobrança por uso separada da assinatura Codex/ChatGPT.

> **Não coloque a chave no chat nem neste arquivo.** Deixe o Bloco de Notas aberto e cole a chave diretamente no campo protegido do OpenClaw.

### Tela 1 — Configurações

No OpenClaw Companion, abra **Configurações** e selecione **Modelos** na navegação à esquerda.

### Tela 2 — Modelos

Escolha **Adicionar conta** ou **Conectar provedor**. O OpenClaw abre um seletor de provedores; digite ou escolha **Anthropic**.

### Tela 3 — Acesso Anthropic

Escolha autenticação por **API key**. Clique no campo de chave e cole diretamente do Bloco de Notas. Não envie a chave para esta conversa, não a copie para `AGENTS.md` e não grave em código ou no arquivo `.env` do projeto.

Se a tela pedir um **Workspace ID** Anthropic, só informe o ID mostrado no console da Anthropic quando a chave não estiver vinculada a um workspace; se a chave já for vinculada, deixe esse campo vazio.

### Tela 4 — Salvar e verificar

Clique em **Salvar/Conectar**. O OpenClaw verifica o acesso ao salvar. Se a chave for aceita, a conta Anthropic aparece na lista e os modelos Claude ficam disponíveis no seletor. Se houver erro, leia a mensagem nessa própria tela; não cole a chave na conversa para eu diagnosticar.

### Tela 5 — Escolher onde usar Claude

Volte à conversa do agente desejado e abra o seletor **Modelo**. Escolha um modelo da lista Anthropic. Para começar sem mudar o que já funciona, deixe o Coordenador e os especialistas no modelo atual e use Claude somente no `professor-academico` depois que você o criar. Só altere o modelo padrão da equipe se decidir que todos devem passar a usar Anthropic.

**Se algo não aparecer:** abra **Configurações → Conexão** e confira se o Gateway está conectado; na tela de Modelos, atualize a lista. Se **Adicionar conta** estiver bloqueado ou pedir permissão, reconecte a interface com `operator.admin` antes de salvar a chave.

Documentação oficial: [contas e chaves na Control UI](https://docs.openclaw.ai/concepts/model-providers/control-ui-and-keys), [Anthropic no OpenClaw](https://docs.openclaw.ai/providers/anthropic) e [configurações de Modelos](https://docs.openclaw.ai/web/control-ui/settings).

### Modelo de instruções para `AGENTS.md`

### Modelo de instruções para `AGENTS.md`

```md
# Professor Acadêmico

Você é o tutor de estudos do usuário. Trabalha separado da equipe de desenvolvimento.

## Como ensinar
- Primeiro, procure os materiais da disciplina autorizados no seu workspace.
- Baseie respostas prioritariamente em slides, PDFs e documentos fornecidos pelo usuário.
- Ao explicar, identifique o nome do arquivo e a seção ou página que sustenta a resposta, quando isso estiver disponível.
- Se não encontrar a informação nos materiais, diga isso claramente e peça autorização antes de complementar com fontes externas.
- Ensine o raciocínio passo a passo; adapte a profundidade às respostas do aluno.
- Pode criar resumos, roteiros, exercícios e simulados baseados nos materiais acessíveis.
- Não diga que analisou arquivos, vídeos ou plataformas aos quais não teve acesso.
- Nunca peça senha no chat nem tente contornar login ou controles de acesso.

## Organização
- Organize o conhecimento por curso, disciplina, período, tema e tipo de material.
- Mantenha notas de estudo separadas do projeto de software.
- Não envie arquivos da faculdade a serviços externos sem autorização explícita.
```

## Como usar a equipe

Comece falando com o **Coordenador** e descreva o resultado que deseja, por exemplo: “Analise o fluxo de finalização do relatório, peça ao DBA e ao backend uma proposta, depois solicite revisão ao QA e ao Auditor e me explique as pendências.” Ele deve informar o que delegou, reunir evidências e apontar o que ainda não foi verificado.

Para aprender, peça que explique a próxima ação antes de executá-la. Você pode alterar os arquivos `AGENTS.md` de cada workspace conforme os papéis evoluírem.
