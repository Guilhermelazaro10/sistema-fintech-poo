# Sistema Fintech – Banco Digital

Trabalho final da disciplina de Programação Orientada a Objetos (2026.1).

**Integrantes:**
- Guilherme Lazaro Gomes – 574233
- Renê Carlos – 580300
- Gabriel Rodrigues – 579875

## Como executar

Requisitos: JDK 21 ou superior.

**Pela IDE (IntelliJ/Eclipse):** abrir o projeto e executar a classe
`br.ufc.fintech.system.Main`, que abre a interface gráfica do banco.

**Pelo terminal (com Maven):**

```
mvn compile
java -cp target/classes br.ufc.fintech.system.Main
```

## Persistência dos dados

O sistema usa o arquivo `dados_banco.csv`, criado automaticamente na pasta
do projeto quando a primeira conta é aberta. Nas execuções seguintes os
dados (contas e histórico de operações) são carregados desse arquivo, e
toda operação de inserção, alteração ou remoção o regrava.

## Testes unitários

O projeto tem 41 testes com JUnit 5, no pacote `br.ufc.fintech.tests`.
Para rodar:

```
mvn test
```

## Diagrama de classes

O diagrama está em `diagrama-classes.png` (fonte PlantUML em
`diagrama-classes.puml`).
