/*
 * Disciplina: 2026-PS
 * Projeto   : BiblioTech
 * Arquivo   : Main.java
 * Autor     : Mayara
 * Descricao : inicia a tela principal do sistema.
 */
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
