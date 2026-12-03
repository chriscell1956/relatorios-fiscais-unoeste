# Estrutura do banco de dados — Central de Relatórios

**Projeto:** Central de Relatórios — Segurança Unoeste  
**Padrão:** português, sem acentos e sem espaços nos identificadores SQL.  
**Banco de desenvolvimento:** H2 em arquivo. **Banco de destino:** PostgreSQL.

## 1. Diretrizes

- Tabelas, colunas, entidades e repositórios devem usar nomes em português.
- Identificadores primários serão UUID gerados pela aplicação.
- O sistema será multi-organização desde a fundação: os dados operacionais pertencem a uma organização.
- O backend deve validar a organização do usuário autenticado; não confiar em `organizacao_id` enviado pelo navegador.
- Datas e horários serão armazenados com fuso horário quando aplicável.
- O fiscal registra progressivamente um único relatório por plantão; o relatório é entregue ao finalizar.
- A leitura do supervisor é independente da situação das tratativas.
- Correções após leitura devem preservar o histórico, sem apagar o conteúdo anterior.
- A migration inicial será preparada e revisada antes de ativar o Flyway no banco H2 que já existe.

## 2. Tabelas da fundação

| Tabela | Finalidade |
|---|---|
| `organizacoes` | Empresas/instituições clientes da plataforma. |
| `usuarios` | Contas de acesso e autenticação. |
| `vinculos_usuarios` | Relação do usuário com a organização e seu perfil. |
| `unidades` | Campus, cidades, postos ou unidades operacionais. |
| `equipes` | Equipes de trabalho vinculadas à organização/unidade. |
| `codigos_dp` | Cadastro de códigos DP e referências de jornada. |
| `vigilantes` | Cadastro funcional dos profissionais de segurança. |
| `plantoes` | Plantões efetivamente realizados pelos fiscais. |
| `relatorios` | Um relatório principal por plantão. |
| `tratativas` | Pendências criadas a partir de trechos do relatório. |
| `mensagens_tratativas` | Respostas e atualizações de cada tratativa. |
| `modulos` | Catálogo de módulos comercializados pela plataforma. |
| `planos` | Planos de contratação. |
| `planos_modulos` | Módulos incluídos em cada plano. |
| `assinaturas` | Licença/contratação de um plano por organização. |
| `registros_auditoria` | Histórico de ações relevantes para rastreabilidade. |

## 3. Regras principais

1. Cada plantão pertence a uma organização e a um fiscal.
2. Um plantão pode ter no máximo um relatório principal (`relatorios.plantao_id` é único).
3. O relatório pode permanecer em edição durante o plantão, com salvamento progressivo.
4. A entrega é registrada em `entregue_em`; a leitura do supervisor em `lido_em` e `lido_por_usuario_id`.
5. Uma tratativa sempre aponta para o relatório original e registra o trecho que a originou.
6. Mensagens não substituem o histórico de auditoria.
7. Unidades, equipes, códigos DP e profissionais são cadastrados por organização.
8. A quantidade de fiscais por unidade não será fixada no código.
9. Integrações com Escala Pro e Supabase ficam para etapa posterior, após levantamento dos modelos existentes. Não copiar nem alterar esses bancos nesta fase.

## 4. Campos de negócio relevantes

### `relatorios`
- `plantao_id`: plantão ao qual o relatório pertence (único).
- `data_relatorio`: data de referência do relatório.
- `texto_relatorio`: texto corrido elaborado pelo fiscal.
- `importancia`: classificação de importância.
- `situacao`: situação do relatório.
- `entregue_em`: data/hora da entrega.
- `lido_em` e `lido_por_usuario_id`: controle de leitura do supervisor.

### `tratativas`
- `trecho_selecionado`: texto destacado do relatório.
- `descricao`: contexto complementar.
- `situacao`: pendente, em andamento, resolvida ou não resolvida.
- `responsavel_usuario_id`: usuário responsável pelo acompanhamento.

## 5. Convenções para Java

Exemplos de nomes:
- Entidades: `Organizacao`, `Usuario`, `VinculoUsuario`, `Relatorio`, `Tratativa`.
- Repositórios: `RelatorioRepositorio`, `UsuarioRepositorio`.
- Serviços: `RelatorioServico`, `TratativaServico`.

O nome físico da tabela deve ser declarado explicitamente com `@Table(name = "relatorios")`, e as colunas com `@Column(name = "texto_relatorio")`, evitando depender da estratégia automática de nomenclatura.

## 6. Implantação segura

A migration `V1__fundacao_portugues.sql` contém a estrutura inicial. Ela ainda não deve ser executada no banco H2 existente até:
1. confirmar o estado do Git no computador;
2. realizar cópia de segurança do arquivo do banco H2;
3. conferir a compatibilidade da migration com H2 e PostgreSQL;
4. habilitar o Flyway e testar em uma base descartável.

Durante a fase de migrations, o Hibernate deverá usar `spring.jpa.hibernate.ddl-auto=validate`, e não `update`, para que o esquema seja controlado pelos arquivos SQL.
