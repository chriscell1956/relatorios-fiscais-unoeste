# Estrutura do banco de dados — Central de Relatórios

**Projeto:** Central de Relatórios — Segurança Unoeste  
**Padrão:** português, sem acentos e sem espaços nos identificadores SQL.  
**Banco de desenvolvimento:** H2 em arquivo. **Banco de destino:** PostgreSQL.

## 1. Diretrizes

- Tabelas, colunas, entidades e repositórios devem usar nomes em português.
- Identificadores primários serão UUID gerados pela aplicação.
- A plataforma será multi-organização desde a fundação.
- As tabelas operacionais guardam `organizacao_id`; as chaves estrangeiras compostas também exigem que os registros relacionados pertençam à mesma organização.
- O backend deve identificar a organização a partir do usuário autenticado e validar a autorização em cada operação. Nunca confiar apenas em `organizacao_id` enviado pelo navegador.
- Datas e horários serão armazenados com fuso horário quando aplicável.
- O fiscal registra progressivamente um único relatório por plantão; o relatório é entregue ao finalizar.
- A leitura do supervisor é independente da situação das tratativas.
- Correções após leitura devem ser registradas como aditamentos, preservando o texto anterior.
- A migration inicial deve ser revisada e testada em banco descartável antes de ativar o Flyway no H2 existente.

## 2. Tabelas da fundação

| Tabela | Finalidade |
|---|---|
| `organizacoes` | Empresas/instituições clientes da plataforma. |
| `usuarios` | Contas globais de acesso e autenticação. |
| `vinculos_usuarios` | Associação de um usuário a uma organização e seu perfil. Um usuário pode participar de várias organizações. |
| `unidades` | Campus, cidades, postos ou unidades operacionais. |
| `equipes` | Equipes de trabalho vinculadas à organização/unidade. |
| `codigos_dp` | Cadastro de códigos DP e referências de jornada. |
| `vigilantes` | Cadastro funcional dos profissionais de segurança. |
| `plantoes` | Plantões efetivamente realizados pelos fiscais. |
| `relatorios` | Um relatório principal por plantão. |
| `aditamentos_relatorios` | Complementos/correções posteriores, sem sobrescrever o relatório entregue. |
| `tratativas` | Pendências criadas a partir de trechos do relatório. |
| `mensagens_tratativas` | Respostas e atualizações de cada tratativa. |
| `modulos` | Catálogo de módulos comercializados pela plataforma. |
| `planos` | Planos de contratação. |
| `planos_modulos` | Módulos incluídos em cada plano. |
| `assinaturas` | Licença/contratação de um plano por organização. |
| `registros_auditoria` | Histórico de ações relevantes para rastreabilidade. |

## 3. Regras principais

1. Cada plantão pertence a uma organização e a um fiscal cadastrado nessa mesma organização.
2. Um plantão pode ter no máximo um relatório principal.
3. O relatório e o plantão devem apontar para o mesmo fiscal.
4. O relatório pode permanecer em edição durante o plantão, com salvamento progressivo.
5. A entrega é registrada em `entregue_em`; a leitura do supervisor em `lido_em` e `lido_por_usuario_id`.
6. Depois da leitura, correções devem ser registradas em `aditamentos_relatorios`, mantendo o conteúdo original e identificando autor, data e motivo.
7. Uma tratativa sempre aponta para o relatório original e registra o trecho que a originou.
8. Mensagens não substituem o histórico de auditoria.
9. Unidades, equipes, códigos DP, profissionais, relatórios e tratativas são vinculados à organização por chaves estrangeiras compostas.
10. A quantidade de fiscais por unidade não será fixada no código.
11. Integrações com Escala Pro e Supabase ficam para etapa posterior, após levantamento dos modelos existentes. Não copiar nem alterar esses bancos nesta fase.

## 4. Campos de negócio relevantes

### `relatorios`
- `plantao_id`: plantão ao qual o relatório pertence; único por organização.
- `fiscal_id`: deve ser o mesmo fiscal registrado no plantão.
- `data_relatorio`: data de referência do relatório.
- `texto_relatorio`: texto corrido elaborado pelo fiscal.
- `importancia`: classificação de importância.
- `situacao`: situação do relatório.
- `entregue_em`: data/hora da entrega.
- `lido_em` e `lido_por_usuario_id`: controle de leitura do supervisor.

### `aditamentos_relatorios`
- `relatorio_id`: relatório original complementado.
- `usuario_id`: usuário que realizou o aditamento, vinculado à mesma organização.
- `motivo`: justificativa da correção ou complementação.
- `texto_aditamento`: conteúdo acrescentado, sem apagar o texto anterior.
- `criado_em`: data/hora do registro.

### `tratativas`
- `trecho_selecionado`: texto destacado do relatório.
- `descricao`: contexto complementar.
- `situacao`: pendente, em andamento, resolvida ou não resolvida.
- `responsavel_usuario_id`: usuário responsável pelo acompanhamento.

## 5. Convenções para Java

Exemplos de nomes:
- Entidades: `Organizacao`, `Usuario`, `VinculoUsuario`, `Relatorio`, `AditamentoRelatorio`, `Tratativa`.
- Repositórios: `RelatorioRepositorio`, `UsuarioRepositorio`.
- Serviços: `RelatorioServico`, `TratativaServico`.

O nome físico da tabela deve ser declarado explicitamente com `@Table(name = "relatorios")`, e as colunas com `@Column(name = "texto_relatorio")`, evitando depender da estratégia automática de nomenclatura.

## 6. Implantação segura

A migration `V1__fundacao_portugues.sql` define a estrutura inicial e ainda não deve ser executada no banco H2 existente até:
1. confirmar o estado do Git no computador;
2. realizar cópia de segurança do arquivo do banco H2 com a aplicação parada;
3. conferir a compatibilidade da migration com H2 e PostgreSQL;
4. executar testes em bases descartáveis nos dois bancos;
5. conferir o modelo com as entidades Java antes de migrar dados existentes.

O projeto deve incluir o módulo do Flyway específico para H2 e PostgreSQL. Durante a fase de migrations, o Hibernate deverá usar `spring.jpa.hibernate.ddl-auto=validate`, e não `update`, somente depois de a estrutura SQL e as entidades estarem alinhadas. Até lá, manter a configuração atual do banco local.
