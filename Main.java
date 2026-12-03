import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/*
 * TRABALHO FINAL DE POO - Batalha RPG por turnos
 *
 * Herança e @Override: Personagem -> Guerreiro, Mago, Arqueiro, Inimigo
 * Classe abstrata:     Personagem e Item
 * Interface:           Usavel (implementada por Item)
 * Polimorfismo:        ArrayList<Personagem> com Guerreiro, Mago e Arqueiro
 * Composição:          o Personagem cria o próprio Inventario
 * Collections:         ArrayList (heróis e itens) e HashMap (inimigos por código)
 * Exceções:            ManaInsuficiente, InventarioCheio e PersonagemMorto
 */
public class Main {
    static Scanner scanner = new Scanner(System.in);
    static ArrayList<Personagem> herois = new ArrayList<>();
    static HashMap<Integer, Inimigo> inimigos = new HashMap<>();

    public static void main(String[] args) {
        // Dados pré-carregados para a demonstração
        herois.add(new Guerreiro("Ulric"));
        herois.add(new Mago("Selene"));
        herois.add(new Arqueiro("Iara"));
        inimigos.put(1, new Inimigo("Goblin", 50, 14, 3));
        inimigos.put(2, new Inimigo("Orc", 90, 19, 6));

        try {
            menu();
        } catch (NoSuchElementException e) {
            // Acontece quando as linhas do STDIN do OneCompiler acabam
            System.out.println("\nA entrada acabou. Programa encerrado.");
        }
    }

    static void menu() {
        int opcao;
        do {
            System.out.println("\n=== BATALHA RPG ===");
            System.out.println("1 - Criar personagem");
            System.out.println("2 - Listar personagens");
            System.out.println("3 - Buscar personagem");
            System.out.println("4 - Remover personagem");
            System.out.println("5 - Batalhar");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha: ");

            try {
                switch (opcao) {
                    case 1: criar(); break;
                    case 2: listar(); break;
                    case 3: buscar(); break;
                    case 4: remover(); break;
                    case 5: batalhar(); break;
                    case 0: System.out.println("Fim do jogo."); break;
                    default: System.out.println("Opção inexistente.");
                }
            } catch (InventarioCheioException | PersonagemMortoException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    static void criar() {
        String nome = lerTexto("Nome: ");
        int classe = lerInteiro("Classe (1 - Guerreiro, 2 - Mago, 3 - Arqueiro): ");

        Personagem novo;
        if (classe == 1) {
            novo = new Guerreiro(nome);
        } else if (classe == 2) {
            novo = new Mago(nome);
        } else if (classe == 3) {
            novo = new Arqueiro(nome);
        } else {
            System.out.println("Classe inexistente.");
            return;
        }
        herois.add(novo);
        System.out.println("Personagem criado: " + novo.getStatus());
    }

    static void listar() {
        for (Personagem heroi : herois) {
            System.out.println(heroi.getStatus()); // polimorfismo: o Mago mostra a mana
        }
    }

    static void buscar() {
        Personagem heroi = buscarPorNome(lerTexto("Nome: "));
        if (heroi == null) {
            System.out.println("Personagem não encontrado.");
        } else {
            System.out.println(heroi.getStatus());
        }
    }

    static void remover() {
        Personagem heroi = buscarPorNome(lerTexto("Nome: "));
        if (heroi == null) {
            System.out.println("Personagem não encontrado.");
        } else {
            herois.remove(heroi);
            System.out.println("Personagem removido.");
        }
    }

    static void batalhar() throws PersonagemMortoException, InventarioCheioException {
        Personagem heroi = buscarPorNome(lerTexto("Nome do herói: "));
        if (heroi == null) {
            System.out.println("Personagem não encontrado.");
            return;
        }
        heroi.verificarVivo();

        for (int codigo : inimigos.keySet()) {
            System.out.println(codigo + " - " + inimigos.get(codigo).getStatus());
        }
        Inimigo inimigo = inimigos.get(lerInteiro("Escolha o inimigo: "));
        if (inimigo == null) {
            System.out.println("Inimigo inexistente.");
            return;
        }

        // Os turnos alternam até a vida de alguém chegar a 0
        while (heroi.estaVivo() && inimigo.estaVivo()) {
            turnoDoJogador(heroi, inimigo);
            if (inimigo.estaVivo()) {
                inimigo.atacar(heroi);
            }
        }
        inimigo.setVida(inimigo.getVidaMaxima()); // o inimigo volta inteiro para a próxima luta

        if (heroi.estaVivo()) {
            System.out.println("VENCEDOR: " + heroi.getNome() + "! Ganhou uma poção.");
            heroi.getInventario().adicionar(new Pocao());
        } else {
            System.out.println("VENCEDOR: " + inimigo.getNome() + "!");
        }
    }

    // Ver status ou receber um erro não gasta o turno
    static void turnoDoJogador(Personagem heroi, Inimigo inimigo) throws PersonagemMortoException {
        while (true) {
            System.out.print("\n1 - Atacar | 2 - Usar item (" + heroi.getInventario().getQuantidade()
                    + ") | 3 - Ver status");
            if (heroi instanceof Mago) {
                System.out.print(" | 4 - Ataque mágico");
            }
            int opcao = lerInteiro("\nEscolha: ");

            if (opcao == 1) {
                heroi.atacar(inimigo);
                return;
            } else if (opcao == 2) {
                if (heroi.getInventario().getQuantidade() == 0) {
                    System.out.println("Inventário vazio.");
                } else {
                    heroi.usarItem(0);
                    return;
                }
            } else if (opcao == 3) {
                System.out.println(heroi.getStatus());
                System.out.println(inimigo.getStatus());
            } else if (opcao == 4 && heroi instanceof Mago) {
                try {
                    ((Mago) heroi).atacarComMagia(inimigo);
                    return;
                } catch (ManaInsuficienteException e) {
                    System.out.println("ERRO: " + e.getMessage());
                }
            } else {
                System.out.println("Opção inexistente.");
            }
        }
    }

    static Personagem buscarPorNome(String nome) {
        for (Personagem heroi : herois) {
            if (heroi.getNome().equalsIgnoreCase(nome)) {
                return heroi;
            }
        }
        return null;
    }

    static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    // Repete a pergunta até receber um número, para o programa não cair
    static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }
}

// ===================== EXCEÇÕES =====================

class ManaInsuficienteException extends Exception {
    public ManaInsuficienteException(String mensagem) {
        super(mensagem);
    }
}

class InventarioCheioException extends Exception {
    public InventarioCheioException(String mensagem) {
        super(mensagem);
    }
}

class PersonagemMortoException extends Exception {
    public PersonagemMortoException(String mensagem) {
        super(mensagem);
    }
}

// ===================== ITENS =====================

interface Usavel {
    void usar(Personagem alvo);
}

abstract class Item implements Usavel {
    private String nome;

    public Item(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}

class Pocao extends Item {
    public Pocao() {
        super("Poção");
    }

    @Override
    public void usar(Personagem alvo) {
        alvo.setVida(alvo.getVida() + 30); // setVida não deixa passar da vida máxima
        System.out.println(alvo.getNome() + " usou uma poção. Vida: "
                + alvo.getVida() + "/" + alvo.getVidaMaxima());
    }
}

class Inventario {
    private static final int MAXIMO = 5;
    private ArrayList<Item> itens = new ArrayList<>();

    public Inventario() {
        itens.add(new Pocao()); // todo personagem começa com 2 poções
        itens.add(new Pocao());
    }

    public void adicionar(Item item) throws InventarioCheioException {
        if (itens.size() >= MAXIMO) {
            throw new InventarioCheioException("Inventário cheio (máximo de " + MAXIMO + " itens).");
        }
        itens.add(item);
    }

    // Tira o item do inventário e o devolve
    public Item remover(int posicao) {
        return itens.remove(posicao);
    }

    public int getQuantidade() {
        return itens.size();
    }
}

// ===================== PERSONAGENS =====================

abstract class Personagem {
    private String nome;
    private int vida;
    private int vidaMaxima;
    private int ataque;
    private int defesa;
    private Inventario inventario;

    public Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
        this.nome = nome;
        this.vida = vidaMaxima;
        this.vidaMaxima = vidaMaxima;
        this.ataque = ataque;
        this.defesa = defesa;
        this.inventario = new Inventario(); // composição: o inventário nasce com o personagem
    }

    // Cada classe filha define o próprio ataque
    public abstract void atacar(Personagem alvo) throws PersonagemMortoException;

    // Cada classe filha diz qual é o seu tipo
    public abstract String getTipo();

    // Dano = ataque - defesa do alvo, com mínimo de 1
    protected int calcularDano(Personagem alvo) {
        return Math.max(1, ataque - alvo.getDefesa());
    }

    public void receberDano(int dano) {
        setVida(vida - dano);
        System.out.println(nome + " recebeu " + dano + " de dano. Vida: " + vida + "/" + vidaMaxima);
    }

    public void usarItem(int posicao) throws PersonagemMortoException {
        verificarVivo();
        Item item = inventario.remover(posicao); // a poção sai do inventário...
        item.usar(this);                          // ...e o efeito é aplicado
    }

    public void verificarVivo() throws PersonagemMortoException {
        if (!estaVivo()) {
            throw new PersonagemMortoException(nome + " está morto e não pode agir.");
        }
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public String getStatus() {
        return nome + " (" + getTipo() + ") Vida: " + vida + "/" + vidaMaxima
                + " | Ataque: " + ataque + " | Defesa: " + defesa;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getVida() {
        return vida;
    }

    // A vida fica sempre entre 0 e a vida máxima
    public void setVida(int vida) {
        this.vida = Math.max(0, Math.min(vida, vidaMaxima));
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public int getAtaque() {
        return ataque;
    }

    public void setAtaque(int ataque) {
        this.ataque = ataque;
    }

    public int getDefesa() {
        return defesa;
    }

    public void setDefesa(int defesa) {
        this.defesa = defesa;
    }

    public Inventario getInventario() {
        return inventario;
    }
}

class Guerreiro extends Personagem {
    public Guerreiro(String nome) {
        super(nome, 120, 15, 10);
    }

    @Override
    public void atacar(Personagem alvo) throws PersonagemMortoException {
        verificarVivo();
        System.out.println(getNome() + " golpeia " + alvo.getNome() + " com a espada.");
        alvo.receberDano(calcularDano(alvo));
    }

    // Reduz em 20% o dano recebido
    @Override
    public void receberDano(int dano) {
        super.receberDano(Math.max(1, (int) (dano * 0.8)));
    }

    @Override
    public String getTipo() {
        return "Guerreiro";
    }
}

class Mago extends Personagem {
    private int mana = 50;

    public Mago(String nome) {
        super(nome, 80, 20, 4);
    }

    @Override
    public void atacar(Personagem alvo) throws PersonagemMortoException {
        verificarVivo();
        System.out.println(getNome() + " ataca " + alvo.getNome() + " com o cajado.");
        alvo.receberDano(calcularDano(alvo));
    }

    // Custa 10 de mana e ignora a defesa do alvo
    public void atacarComMagia(Personagem alvo)
            throws ManaInsuficienteException, PersonagemMortoException {
        verificarVivo();
        if (mana < 10) {
            throw new ManaInsuficienteException("Mana insuficiente (" + mana + "/50).");
        }
        mana -= 10;
        System.out.println(getNome() + " lança uma magia em " + alvo.getNome() + ".");
        alvo.receberDano(getAtaque());
    }

    @Override
    public String getStatus() {
        return super.getStatus() + " | Mana: " + mana + "/50";
    }

    @Override
    public String getTipo() {
        return "Mago";
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = mana;
    }
}

class Arqueiro extends Personagem {
    private Random random = new Random();

    public Arqueiro(String nome) {
        super(nome, 100, 17, 6);
    }

    // 25% de chance de acerto crítico, que dobra o dano
    @Override
    public void atacar(Personagem alvo) throws PersonagemMortoException {
        verificarVivo();
        int dano = calcularDano(alvo);
        if (random.nextInt(100) < 25) {
            dano = dano * 2;
            System.out.print("ACERTO CRÍTICO! ");
        }
        System.out.println(getNome() + " atira uma flecha em " + alvo.getNome() + ".");
        alvo.receberDano(dano);
    }

    @Override
    public String getTipo() {
        return "Arqueiro";
    }
}

class Inimigo extends Personagem {
    public Inimigo(String nome, int vida, int ataque, int defesa) {
        super(nome, vida, ataque, defesa);
    }

    @Override
    public void atacar(Personagem alvo) throws PersonagemMortoException {
        verificarVivo();
        System.out.println(getNome() + " ataca " + alvo.getNome() + ".");
        alvo.receberDano(calcularDano(alvo));
    }

    @Override
    public String getTipo() {
        return "Inimigo";
    }
}
