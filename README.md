# Sistema de Caixa Eletrônico

Projeto acadêmico em Java que simula as principais operações de um caixa eletrônico pelo terminal.

## Funcionalidades

- Autenticação por agência, conta e senha
- Consulta de saldo
- Depósito
- Saque com validação de saldo
- Transferência entre contas
- Consulta de extrato
- Persistência das contas em arquivo CSV
- Registro das transações em arquivo CSV
- Tratamento de exceções personalizadas
- Diagrama de classes em PlantUML

## Requisitos

- Java Development Kit (JDK) 17 ou superior

## Como compilar

Na pasta raiz do projeto, execute:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
```

## Como executar

```bash
java -cp out Main
```

O programa usa os arquivos `contas.csv` e `transacoes.csv` na pasta em que for executado.

## Contas de demonstração

| Agência | Conta | Senha |
|---|---|---|
| 0001 | 12345-6 | 1234 |
| 0001 | 98765-4 | 4321 |

## Estrutura

```text
src/                         Código-fonte Java
contas.csv                   Dados persistidos das contas
transacoes.csv               Histórico geral de transações
diagrama_de_classes.plantuml Diagrama de classes
.project / .classpath        Configuração do Eclipse
```

## Observação

Este projeto tem finalidade educacional. Os dados das contas são fictícios e as senhas são armazenadas em texto simples, portanto a implementação não deve ser utilizada em ambiente bancário real.
