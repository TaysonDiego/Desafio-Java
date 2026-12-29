# Padrões de Projeto em Java Puro — Processamento de Pedidos

Projeto simples e didático criado para consolidar os conceitos de **Design Patterns (GoF)** em **Java puro**, sem dependências externas, pronto para compilar e executar direto pelo terminal ou importar na IDE.

## Padrões Aplicados

| Padrão | Categoria | Implementação no Projeto | Problema que Resolve |
| --- | --- | --- | --- |
| **Singleton** | Criacional | `ConfiguracaoLoja` (idiom *Bill Pugh Holder*) | Garante uma única instância *lazy* e *thread-safe* para configurações globais da loja (nome, alíquota de imposto e valor mínimo). |
| **Strategy** | Comportamental | `CalculoFreteStrategy`, `FretePadrao`, `FreteExpresso`, `FreteRetiradaLoja`, `CalculadoraFrete` | Permite trocar o algoritmo de cálculo de frete em tempo de execução sem encadear `if/else`. |
| **Chain of Responsibility** | Comportamental | `ValidacaoPedidoHandler`, `ValidacaoValorMinimoHandler`, `ValidacaoEstoqueHandler`, `ValidacaoPagamentoHandler` | Encadeia validações independentes do pedido; a execução para no primeiro erro encontrado. |
| **Facade** | Estrutural | `PedidoFacade` | Expõe um único método (`finalizarPedido`) que orquestra validações, configurações, cálculo de frete e notificações. |

## Fluxo Arquitetural

```mermaid
flowchart LR
    Main["Main"] --> Facade["PedidoFacade (Facade)"]
    Facade --> Chain["ValidacaoPedidoHandler (Chain of Responsibility)"]
    Chain --> V1["ValidacaoValorMinimoHandler"]
    V1 --> V2["ValidacaoEstoqueHandler"]
    V2 --> V3["ValidacaoPagamentoHandler"]
    Facade --> Singleton["ConfiguracaoLoja (Singleton)"]
    Facade --> Strategy["CalculadoraFrete (Strategy)"]
    Strategy --> F1["FretePadrao"]
    Strategy --> F2["FreteExpresso"]
    Strategy --> F3["FreteRetiradaLoja"]
    V2 --> Estoque["EstoqueService"]
    Facade --> Notif["NotificacaoService"]
```

## Estrutura de Pastas

```text
src/
└── br/com/desafio/
    ├── Main.java
    ├── model/
    │   ├── ItemPedido.java
    │   ├── Pedido.java
    │   └── ResumoPedido.java
    ├── singleton/
    │   └── ConfiguracaoLoja.java
    ├── strategy/
    │   ├── CalculoFreteStrategy.java
    │   ├── CalculadoraFrete.java
    │   ├── FretePadrao.java
    │   ├── FreteExpresso.java
    │   └── FreteRetiradaLoja.java
    ├── chain/
    │   ├── ResultadoValidacao.java
    │   ├── ValidacaoPedidoHandler.java
    │   ├── ValidacaoValorMinimoHandler.java
    │   ├── ValidacaoEstoqueHandler.java
    │   └── ValidacaoPagamentoHandler.java
    ├── subsistema/
    │   ├── EstoqueService.java
    │   └── NotificacaoService.java
    └── facade/
        └── PedidoFacade.java
test/
└── br/com/desafio/
    └── TestesFuncionais.java
```

## Como Executar

Pré-requisito: **Java 16+** (usa `record`; testado com Java 25).

### PowerShell (Windows)

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out -encoding UTF-8 $sources
java -cp out br.com.desafio.Main
```

### Bash (Linux / macOS)

```bash
javac -d out -encoding UTF-8 $(find src -name "*.java")
java -cp out br.com.desafio.Main
```

## Como Executar os Testes Funcionais

### PowerShell (Windows)

```powershell
$src = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$tst = Get-ChildItem -Path test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out -encoding UTF-8 $src $tst
java -cp out br.com.desafio.TestesFuncionais
```

### Bash (Linux / macOS)

```bash
javac -d out -encoding UTF-8 $(find src test -name "*.java")
java -cp out br.com.desafio.TestesFuncionais
```

Resultado esperado: `Total: 13 | Aprovados: 13 | Falhas: 0`.

## Cenários Demonstrados no `Main`

1. Confirmação de instância única do **Singleton** (`ConfiguracaoLoja`).
2. Pedido válido com **Frete Padrão** (**Facade** + **Chain** + **Strategy**).
3. Mesmo pedido recalculado com **Frete Expresso**.
4. Troca dinâmica de estratégia na mesma instância de `CalculadoraFrete`.
5. Bloqueio por valor mínimo (**Chain of Responsibility**).
6. Bloqueio por estoque insuficiente (**Chain of Responsibility**).
7. Bloqueio por pagamento recusado (**Chain of Responsibility**).
