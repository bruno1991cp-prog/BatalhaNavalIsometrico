# Batalha Naval - VS Code

## Estrutura
- `src/Principal.java`: ponto de entrada; execute esta classe no VS Code.
- `src/jogo.java`: contém toda a implementação do jogo em um único arquivo.

## Executar
Abra a pasta `BatalhaNaval_Isometrico` no VS Code com a extensão **Extension Pack for Java**.
Abra `src/Principal.java` e clique em **Run** acima do método `main`.

Também é possível compilar pelo terminal:
```bash
javac -encoding UTF-8 -d bin src/Principal.java src/jogo.java
java -cp bin Principal
```

## Alterações incluídas
- Três níveis: Fácil 6x6, Intermediário 7x7 e Difícil 8x8.
- Frota distribuída aleatoriamente, na horizontal e na vertical.
- Tabuleiro desenhado em losangos, com perspectiva 2D isométrica.
- Clique nas casas isométricas para disparar.
- A matriz de jogo continua sendo uma matriz comum; a inclinação é somente visual.
- Cada acerto revela apenas a casa atingida; a frota é revelada ao terminar a partida.

## Personalização visual
No arquivo `jogo.java`, dentro da classe `TabuleiroIsometrico`:
- `larguraCasa` controla a largura visual dos losangos.
- `alturaCasa` controla a inclinação/profundidade dos losangos.
- `new Color(...)` define as cores da água, bordas e navios.
- `desenharAgua()` personaliza o marcador de tiro na água.
- `desenharParteNavio()` personaliza o marcador de acerto.
