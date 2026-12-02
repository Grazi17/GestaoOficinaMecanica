# Sistema de Gestão de Oficina Mecânica

Sistema desktop em Java para gerenciamento de uma oficina mecânica, desenvolvido pelas alunas Fernanda Michelis Mantuani e Grazieli Geovana Haas para a disciplina de **Orientação a Objetos 2** do curso de Tecnologia em Análise e Desenvolvimento de Sistemas (UTFPR – Campus Ponta Grossa).

## Tecnologias Utilizadas
- **Java 17** e **Java Swing** (Interface Gráfica)
- **Maven** (Gerenciamento de dependências)
- **PostgreSQL 17** integrado via **JDBC**
- **Apache POI** (Exportação de relatórios em `.xls`)
- **Programação Concorrente (Threads)** e **Manipulação de Arquivos (Logs)**

## Arquitetura do Projeto
O sistema segue a arquitetura em camadas:
- `dto/` — Objetos de transferência de dados (`ClienteDTO`, `VeiculoDTO`, `MecanicoDTO`, `ServicoDTO`, `PecaDTO`, `OrdemServicoDTO`, `PagamentoDTO`)
- `dao/` — Persistência e consultas SQL via JDBC (`BancoDados`, interface `DAO<T, K>` e DAOs específicos)
- `service/` — Regras de negócio, validações, transações, geração de relatórios `.xls` e registro de logs (`LogService`)
- `enums/` — Conjuntos fixos de valores (`SituacaoMecanico`, `SituacaoOS`, `FormaPagamento`)
- `thread/` — Threads de atualização do relógio (`RelogioThread`) e monitoramento de atrasos (`MonitoramentoOrdemServicoThread`)
- `gui/` — Interfaces gráficas Swing (`MenuPrincipalWindow` e telas dos módulos)
- `database/` — Script SQL completo para criação das 11 tabelas (`oficina_mecanica.sql`)

## Funcionalidades Implementadas
- **Clientes:** cadastro, busca por código ou CPF, atualização e exclusão (com bloqueio se houver vínculos)
- **Veículos:** cadastro vinculado a cliente, buscas por código/placa/CPF, listagem por proprietário, edição e exclusão
- **Mecânicos:** cadastro, filtros por código/CPF/nome/especialidade, edição e ativação/desativação
- **Serviços e Peças:** cadastro, atualização, desativação de serviços e controle de estoque comprometido em OS abertas
- **Ordens de Serviço:** abertura, inclusão de serviços/peças/mecânicos com cálculo automático, controle de transições de situação com histórico e cancelamento com devolução de peças ao estoque
- **Pagamentos:** registro total ou parcial para OS concluídas com cálculo de saldo pendente
- **Relatórios:** consulta de OS por período/situação, faturamento, serviços mais realizados, peças mais utilizadas e exportação para `.xls`
- **Concorrência e Logs:** relógio em tempo real, monitoramento automático de OS atrasadas no banco de dados e log persistente em `logs/sistema_oficina.log`

## Como Configurar e Executar

### 1. Banco de Dados (PostgreSQL)
1. Abra o **pgAdmin 4** e crie um banco de dados chamado `gestao_oficina_mecanica`.
2. Abra o **Query Tool** sobre esse banco e execute o script localizado em `database/oficina_mecanica.sql`.

### 2. Configuração da Conexão
1. Na pasta `resources/`, copie o arquivo `database.properties.example` e renomeie a cópia para `database.properties`.
2. Preencha o usuário e a senha do seu PostgreSQL:
   ```properties
   user=postgres
   password=SUA_SENHA
   dburl=jdbc:postgresql://localhost:5432/gestao_oficina_mecanica
