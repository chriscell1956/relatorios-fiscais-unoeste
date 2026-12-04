# Regras de negócio

As regras a seguir foram fornecidas pelo usuário e complementam `documentos/estrutura-banco-dados.md`. Não as altere sem apresentar a necessidade e obter autorização.

## Relatórios e plantões

- O fiscal trabalha em plantão de 12 horas.
- Cada plantão gera um único relatório.
- O fiscal registra o conteúdo progressivamente durante o plantão; o sistema deve salvar progressivamente e funcionar bem em celular.
- Ao encerrar o serviço, o fiscal finaliza e entrega o relatório.
- O supervisor recebe o relatório completo.
- A leitura do supervisor é registrada. Após a leitura, alterações comuns ao relatório original ficam bloqueadas.
- Correções posteriores são registradas como aditamentos rastreáveis, preservando o original.
- Trechos dos relatórios podem gerar tratativas com responsáveis, mensagens, status e histórico.
- Leitura do relatório e resolução de tratativas são processos distintos.

## Organizações e segurança

- O sistema suporta múltiplas organizações.
- Dados de uma organização não podem ser vistos ou alterados por outra.
- O servidor deve derivar organização e permissões da identidade autenticada, e validar acesso em cada operação.
- Não confiar somente em identificadores enviados pelo navegador.

## Resolução de ambiguidades

- A regra de 12 horas descreve a duração esperada do plantão, mas validações de tolerância e exceções ainda não foram definidas.
- Não inventar regras de atraso, reabertura, edição após entrega, alertas ou escalonamento de tratativas; registrar as dúvidas em `PENDENCIAS.md`.
