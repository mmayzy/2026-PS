/*
 * Disciplina: 2026-PS
 * Projeto   : BiblioTech
 * Arquivo   : TelaPrincipal.java
 * Autor     : Mayara
 * Descricao : porta de entrada para as quatro janelas do sistema.
 */
import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {
    private final Color ROSA_CLARO = new Color(255, 240, 246);
    private final Color ROSA_MEDIO = new Color(242, 190, 211);
    private final Color ROSA_ESCURO = new Color(180, 91, 130);
    private final Color ROSA_TEXTO = new Color(120, 65, 88);
    private final Color BRANCO = Color.WHITE;

    public TelaPrincipal() {
        setTitle("BiblioTech ♡ Biblioteca");
        setSize(560, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(ROSA_CLARO);
        principal.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        setContentPane(principal);

        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 7));
        cabecalho.setBackground(ROSA_MEDIO);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

        JLabel titulo = new JLabel("♡ BiblioTech ♡", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 34));
        titulo.setForeground(ROSA_ESCURO);

        JLabel subtitulo = new JLabel(
            "Sua biblioteca, organizada em um só lugar.",
            SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("Serif", Font.ITALIC, 16));
        subtitulo.setForeground(ROSA_TEXTO);
        cabecalho.add(titulo);
        cabecalho.add(subtitulo);
        principal.add(cabecalho, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(4, 1, 0, 13));
        menu.setBackground(ROSA_CLARO);
        adicionarBotao(menu, "♡ Livros", () -> new TelaLivros().setVisible(true));
        adicionarBotao(menu, "♡ Leitores", () -> new TelaLeitores().setVisible(true));
        adicionarBotao(menu, "♡ Empréstimos e devoluções", () -> new TelaEmprestimos().setVisible(true));
        adicionarBotao(menu, "♡ Relatórios", () -> new TelaRelatorios().setVisible(true));
        principal.add(menu, BorderLayout.CENTER);

        JLabel rodape = new JLabel("BiblioTech · cuidar dos livros também é contar histórias.", SwingConstants.CENTER);
        rodape.setFont(new Font("Serif", Font.ITALIC, 13));
        rodape.setForeground(ROSA_TEXTO);
        principal.add(rodape, BorderLayout.SOUTH);
    }

    private void adicionarBotao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Serif", Font.BOLD, 18));
        botao.setForeground(BRANCO);
        botao.setBackground(ROSA_ESCURO);
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createEmptyBorder(13, 18, 13, 18));
        botao.addActionListener(e -> acao.run());
        painel.add(botao);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
