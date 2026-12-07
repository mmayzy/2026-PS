/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : Leitor.java
 * Autor     : Mayara
 * Descricao : Leitor e um tipo de Usuario, com limite de emprestimos.
 */
public class Leitor extends Usuario {
    private int limiteEmprestimos;
    private int livrosEmMaos;
    private int id;

    public Leitor(String nome, String matricula, int limiteEmprestimos) {
        super(nome, matricula);
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    // Construtor usado quando o leitor vem do banco de dados.
    public Leitor(int id, String nome, String matricula, int limiteEmprestimos) {
        this(nome, matricula, limiteEmprestimos);
        this.id = id;
    }

    public int getId() { return id; }
    public int getLimiteEmprestimos() { return limiteEmprestimos; }
    public int getLivrosEmMaos() { return livrosEmMaos; }
    public boolean podePegarEmprestado() { return livrosEmMaos < limiteEmprestimos; }
    public void pegouLivro() { this.livrosEmMaos = this.livrosEmMaos + 1; }
    public void devolveuLivro() { this.livrosEmMaos = this.livrosEmMaos - 1; }

    @Override
    public String toString() {
        return "Leitor " + getNome() + " (" + getMatricula() + ") - "
             + livrosEmMaos + " de " + limiteEmprestimos + " livros";
    }
}
