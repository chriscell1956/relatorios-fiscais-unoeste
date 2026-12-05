# Pendências

## Para validar a implantação OpenClaw

- [x] Usuário concluiu o login Codex por código de dispositivo; OAuth está utilizável e o plugin `@openclaw/codex` está carregado.
- [ ] Recuperar o assistente de IA: Gateway ainda mostra ativação pendente, modelo padrão não encontrado e o painel local solicita pareamento com escopo administrativo; avaliar escopo antes de aprovar.
- [ ] Selecionar modelo existente no catálogo após recuperação do Gateway (`openai/gpt-6-luna` ou `openai/gpt-5.6-luna`).
- [ ] Criar o coordenador e especialistas no Gateway local, restringindo delegação a uma allowlist e configurando Guardian/workspace-write antes de ativar execuções.
- [ ] Configurar permissões mínimas de leitura para o projeto e materiais acadêmicos identificados, sem indexar diretórios de backup em massa.
- [ ] Fazer uma delegação controlada e reversível e confirmar o retorno ao coordenador.
- [ ] Executar QA do projeto com Java 21 e Maven disponível.

## Produto

- [ ] Revisar estados, exceções e duração real de plantões junto ao usuário sem presumir regras não documentadas.
- [ ] Confirmar o alinhamento entre migration, entidades e configuração local antes de habilitar ou executar migrations em banco persistente.
- [ ] Definir estratégia de autenticação, implantação e conexão Azure sem expor segredos.
- [ ] Preparar acesso local do IntelliJ à base Azure por rota privada/túnel; o firewall permanece restrito à VM e a identidade `CHRIS` não é uma senha para uso local.

## Estudos

- [ ] Receber endereço HTTPS do Unipod para consultar via sessão autorizada.
- [ ] Identificar a pasta de backup acadêmico de engenharia indicada pelo usuário. `D:\Backup\backup BSI` parece conter backups de sistemas e não deve ser indexada sem confirmação.
- [ ] Confirmar disciplina/tema de `D:\Unoeste\Projeto B3` a partir do conteúdo antes de classificá-lo como engenharia.
- [ ] Decidir, com base em formatos e privacidade, se haverá catálogo/RAG local e como atualizar índices.

## Pendências abertas após validação local em 2026-12-04

- [ ] Implementar e validar autenticação e autorização por organização para `/plantao/**` antes de qualquer exposição externa.
- [ ] Revisar a migration V2 e seus dados iniciais; há dados pessoais e hashes de senha de demonstração. Validar V2 também em PostgreSQL descartável antes de propor aplicação no Azure.
- [ ] Autorizar a chave pública correta para o usuário `chris` na VM (ou localizar a chave privada correspondente). A chave privada local não deve ser enviada pelo chat.
- [ ] Confirmar a branch/repositório oficial de implantação: o checkout usado na compilação está em `feature/fundacao-multitenant`, não em `main`.

## Histórico OpenClaw entre computadores

- [ ] Confirmar na interface se o workspace abre após a exceção Git `safe.directory` para `workspace-clean`.
- [ ] Recuperar as conversas do Gateway do computador do trabalho: conectar ambos os clientes ao mesmo Gateway ou gerar backup verificado no Gateway de origem e importar após preservar o estado do destino.
- [ ] Antes de confiar no backup atual como restauração, gerar nova cópia com o Gateway parado para evitar arquivos SQLite abertos sem snapshot.
