# Batalha RPG POO Java

Trabalho final de Programação Orientada a Objetos. É um jogo de batalha por turnos no terminal, feito em Java. O código todo está no Main.java.

## Como rodar

Dá pra rodar no OneCompiler (https://onecompiler.com/java): é só colar o Main.java e executar. Se ele pedir a entrada antes, coloca uma resposta por linha no STDIN.

No computador:

```
javac -encoding UTF-8 Main.java
java Main
```

## Menu

- 1 - Criar personagem (nome e classe)
- 2 - Listar personagens
- 3 - Buscar personagem pelo nome
- 4 - Remover personagem
- 5 - Batalhar
- 0 - Sair

Na batalha dá pra atacar, usar item ou ver o status. O mago tem também o ataque mágico. Ver o status ou digitar algo errado não gasta o turno.

## Personagens que já vêm cadastrados

Heróis:
- Ulric, guerreiro: vida 120, ataque 15, defesa 10
- Selene, maga: vida 80, ataque 20, defesa 4, mana 50
- Iara, arqueira: vida 100, ataque 17, defesa 6

Inimigos:
- 1 - Goblin: vida 50, ataque 14, defesa 3
- 2 - Orc: vida 90, ataque 19, defesa 6

## Regras

- O dano é o ataque menos a defesa do alvo, e no mínimo 1.
- O guerreiro recebe 20% menos dano.
- O ataque mágico do mago gasta 10 de mana e ignora a defesa. Sem mana, dá ManaInsuficienteException.
- O arqueiro tem 25% de chance de crítico (dano dobrado), usando Random.
- Os turnos vão alternando entre o jogador e o inimigo até a vida de um zerar.
- O inventário guarda até 5 itens e começa com 2 poções. A poção cura 30 de vida (sem passar do máximo) e sai do inventário depois de usada.
- Quem ganha a luta recebe uma poção. Se o inventário estiver cheio, dá InventarioCheioException.
- Herói sem vida não pode batalhar (PersonagemMortoException).
- Depois da luta, o inimigo volta com a vida cheia.

## Requisitos do trabalho

- Classes: Personagem, Guerreiro, Mago, Arqueiro, Inimigo, Item, Pocao e Inventario, todas com atributos privados, construtores, getters e setters.
- Herança: Guerreiro, Mago, Arqueiro e Inimigo herdam de Personagem e sobrescrevem atacar() e getTipo() com @Override.
- Classe abstrata e interface: Personagem e Item são abstratas, e Usavel é a interface.
- Polimorfismo: a lista ArrayList<Personagem> guarda guerreiro, mago e arqueiro, e o atacar() muda de acordo com o objeto.
- Relacionamento: composição, porque o Personagem cria o próprio Inventario no construtor.
- Coleções: ArrayList para os heróis e os itens, e HashMap<Integer, Inimigo> para os inimigos.
- Exceções: ManaInsuficienteException, InventarioCheioException e PersonagemMortoException, tratadas com try/catch.
- Menu com criar, listar, buscar, remover e batalhar.
- Se o usuário digitar texto no lugar de número, o lerInteiro() pergunta de novo em vez de dar erro.

## Testes que eu usei

Cada bloco é pra colar no STDIN com o programa reiniciado.

Ulric ganha do Goblin:

```
5
Ulric
1
1
1
1
1
1
0
```

Selene fica sem mana (na segunda luta aparece o erro e ela termina com ataque normal):

```
5
Selene
1
4
4
4
5
Selene
1
4
4
4
1
0
```

Selene perde pro Orc e depois não consegue batalhar:

```
5
Selene
2
1
1
1
1
1
1
5
Selene
0
```

Entradas erradas:

```
abc
9
3
Fulano
0
```
