
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : Livro.java
 * Autor     : Mayara
 * Descricao : representa um livro do acervo, sua disponibilidade e sua capa.
 */

public class Livro {

    private int id;
    private String titulo;
    private String autor;
    private int ano;
    private boolean disponivel;
    private String capa;

    // Construtor sem ID e sem capa
    public Livro(String titulo, String autor, int ano) {
        this(titulo, autor, ano, null);
    }

    // Construtor sem ID, com capa
    public Livro(String titulo, String autor, int ano, String capa) {
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.capa = capa;
        this.disponivel = true;
    }

    // Construtor com ID e sem capa
    public Livro(int id, String titulo, String autor, int ano) {
        this(id, titulo, autor, ano, null);
    }

    // Construtor com ID e com capa
    public Livro(int id, String titulo, String autor, int ano, String capa) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.capa = capa;
        this.disponivel = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAno() {
        return ano;
    }

    public String getCapa() {
        return capa;
    }

    public void setCapa(String capa) {
        this.capa = capa;
    }

    public boolean estaDisponivel() {
        return disponivel;
    }

    public void emprestar() {
        this.disponivel = false;
    }

    public void devolver() {
        this.disponivel = true;
    }

    @Override
    public String toString() {
        String situacao = disponivel ? "disponivel" : "emprestado";

        return titulo + " (" + autor + ", " + ano + ") - " + situacao;
    }
}
