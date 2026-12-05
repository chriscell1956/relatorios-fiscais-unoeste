# ESPECIFICAÇÃO DE REQUISITOS DE SOFTWARE (ERS)
## Central de Relatórios e Tratativas — Segurança Unoeste

**Versão:** 1.0 — Dezembro de 2026  
**Instituição:** Universidade Oeste Paulista (Unoeste) — Faculdade de Informática de Presidente Prudente (FIPP)  
**Projeto:** Central de Relatórios Fiscais e Tratativas de Segurança  

---

## 1. INTRODUÇÃO

### 1.1 Objetivo
A finalidade desta Especificação de Requisitos de Software (ERS) é definir de forma clara, rigorosa e estruturada as funcionalidades, regras de negócio e características técnicas da **Central de Relatórios e Tratativas da Segurança Unoeste**. Este documento serve como guia oficial para o desenvolvimento, validação e apresentação acadêmica do sistema, assegurando que o controle de plantões, relatórios de fiscais, leituras de supervisores e gestão de aditamentos e tratativas atendam com precisão às necessidades operacionais da instituição.

### 1.2 Escopo
O sistema é voltado para a gestão operacional, fiscalizatória e administrativa da equipe de segurança patrimonial da Unoeste. Ele abrange:
- **Gestão Multi-tenant:** Suporte a múltiplas organizações com isolamento estrito de dados.
- **Controle de Plantões:** Registro progressivo de plantões (com duração padrão de 12 horas, flexível para ocorrências em andamento, sem tolerância rígida de encerramento automático).
- **Elaboração de Relatórios:** Produção de relatórios diários por fiscais, com níveis de importância e envio para supervisão.
- **Leitura e Bloqueio pelo Supervisor:** Registro de leitura de relatórios pelo supervisor, tornando o documento original **imutável e travado para edições**.
- **Aditamentos Rastreáveis:** Criação de aditamentos para correções e complementações necessárias após o fechamento do relatório.
- **Gestão de Tratativas:** Abertura de tratativas baseadas em trechos selecionados dos relatórios, com histórico de mensagens e acompanhamento de status.
- **Escala Oficial e Substituições:** Suporte ao uso da escala mensal oficial (ex: Escala de Dezembro de 2026, com supervisores como *Fabio Felix de Lima* e fiscais como *João Carlos Galvão* e *Marcos dos Santos Sabino*), permitindo plantões extras e substituições devidamente justificadas por fiscais de outras equipes.

### 1.3 Definições, Siglas e Abreviações

| Sigla / Termo | Definição |
| :--- | :--- |
| **ERS** | Especificação de Requisitos de Software |
| **CRUD** | Create, Read, Update, Delete — operações básicas de persistência |
| **Multi-tenant** | Arquitetura de banco de dados e aplicação que isola os dados de diferentes organizações |
| **Plantão 12h** | Regime operacional de fiscalização com duração padrão de 12 horas |
| **Aditamento** | Registro formal e rastreável de complemento ou retificação a um relatório já lido |
| **Tratativa** | Processo de cobrança, apuração e resolução de pendências originadas a partir de trechos de relatórios |
| **PK** | Primary Key — Chave primária da tabela no banco de dados |
| **FK** | Foreign Key — Chave estrangeira referenciando outra tabela |
| **FIPP** | Faculdade de Informática de Presidente Prudente |
| **UNOESTE** | Universidade do Oeste Paulista |

---

## 2. DESCRIÇÃO GERAL

### 2.1 Perspectiva do Produto
O sistema é uma aplicação corporativa web desenvolvida em **Java 21** e **Spring Boot**, utilizando arquitetura em camadas (MVC), persistência JPA/Hibernate, migrações versionadas via Flyway, interface Thymeleaf com design responsivo (otimizado para dispositivos móveis em uso de campo pelos fiscais) e banco de dados relacional PostgreSQL (com perfil Azure PaaS ou H2 local para desenvolvimento).

### 2.2 Classes e Perfis de Usuários
1. **Fiscal / Vigilante:** Responsável por abrir plantões, registrar ocorrências progressivamente durante o serviço e entregar o relatório final ao supervisor. Pode realizar plantões extras ou substituições.
2. **Supervisor de Segurança:** Responsável por acompanhar os relatórios entregues, registrar a leitura oficial (travando o original) e abrir tratativas operacionais.
3. **Administrador do Sistema:** Responsável pela configuração de organizações, unidades, equipes, códigos DP e gestão de usuários e vínculos.

### 2.3 Ambiente de Operação
- **Servidor:** Nuvem Azure (PostgreSQL Flexible Server com identidade gerenciada) ou ambiente local de homologação/desenvolvimento.
- **Cliente:** Navegadores web modernos (Chrome, Edge, Firefox, Safari) em computadores, tablets e smartphones (responsividade móvel para os fiscais em ronda).

---

## 3. REQUISITOS DE SOFTWARE

### 3.1 Requisitos Funcionais (Histórias de Usuário)

| ID | Descrição da Funcionalidade / Estória de Usuário | Prioridade | Módulo |
| :--- | :--- | :--- | :--- |
| **RF01** | Como **Administrador**, quero gerenciar o cadastro de Organizações, Unidades e Equipes, garantindo o isolamento multi-tenant. | Essencial | Organização |
| **RF02** | Como **Fiscal**, quero iniciar, registrar progressivamente e finalizar meu plantão a partir de dispositivos móveis, sem restrição rígida de 12h para ocorrências em andamento. | Essencial | Plantão |
| **RF03** | Como **Fiscal**, quero elaborar e enviar o relatório diário de ocorrências associado ao meu plantão. | Essencial | Relatório |
| **RF04** | Como **Supervisor**, quero registrar a leitura oficial de um relatório entregue, tornando o original imutável (travado permanentemente para edições). | Essencial | Supervisão |
| **RF05** | Como **Fiscal ou Supervisor**, quero emitir aditamentos rastreáveis caso seja necessário complementar ou corrigir um relatório já lido. | Importante | Relatório |
| **RF06** | Como **Supervisor**, quero selecionar trechos de um relatório e abrir tratativas com responsáveis, acompanhando prazos e histórico de mensagens. | Essencial | Tratativas |
| **RF07** | Como **Gestor**, quero consultar a escala oficial (ex: Dezembro de 2026) e validar substituições e plantões extras (fiscais cobrindo outras equipes ou turnos). | Importante | Escala |

### 3.2 Requisitos Não Funcionais (RNF)
- **RNF01 (Desempenho):** O salvamento progressivo de ocorrências pelo fiscal em dispositivos móveis deve responder em menos de 2 segundos.
- **RNF02 (Segurança):** O sistema deve garantir isolamento multi-tenant rigoroso em todas as consultas SQL via `organizacao_id`, impedindo cruzamento de dados entre organizações.
- **RNF03 (Confiabilidade):** Relatórios lidos por supervisores devem manter imutabilidade estrita no banco de dados.
- **RNF04 (Portabilidade):** A interface web deve ser responsiva, adaptando-se perfeitamente a smartphones e tablets utilizados nas rondas de segurança.
- **RNF05 (Idioma):** Todo o código-fonte, classes, atributos, Javadocs e documentação devem ser integralmente em **Português do Brasil**.

---

## 4. MODELAGEM DE DADOS (17 TABELAS DA FUNDAÇÃO)

O modelo relacional suporta integralmente as regras descritas através de 17 tabelas versionadas na migration inicial (`V1__fundacao_portugues.sql`):
1. `organizacoes`
2. `usuarios`
3. `vinculos_usuarios`
4. `unidades`
5. `equipes`
6. `codigos_dp`
7. `vigilantes`
8. `plantoes`
9. `relatorios`
10. `aditamentos_relatorios`
11. `tratativas`
12. `mensagens_tratativas`
13. `modulos`
14. `planos`
15. `planos_modulos`
16. `assinaturas`
17. `registros_auditoria`
