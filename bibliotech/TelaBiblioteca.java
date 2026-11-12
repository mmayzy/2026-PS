
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Cursor;
import javax.swing.*;
import java.util.List;

public class TelaBiblioteca extends JFrame {

    private Biblioteca biblioteca;
    private LivroDAO dao = new LivroDAO();

    private JTextField campoTitulo;
    private JTextField campoMatricula;
    private JTextArea areaAcervo;

    // Paleta coquette
    private final Color ROSA_CLARO = new Color(255, 240, 246);
    private final Color ROSA_MEDIO = new Color(242, 190, 211);
    private final Color ROSA_ESCURO = new Color(180, 91, 130);
    private final Color ROSA_TEXTO = new Color(120, 65, 88);
    private final Color BRANCO = new Color(255, 255, 255);

    public TelaBiblioteca(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;

        setTitle("BiblioTech ♡");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(ROSA_CLARO);
        principal.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        setContentPane(principal);

        // CABEÇALHO
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(ROSA_MEDIO);
        cabecalho.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel titulo = new JLabel("♡ BiblioTech ♡");
        titulo.setFont(new Font("Serif", Font.BOLD, 32));
        titulo.setForeground(ROSA_ESCURO);

        JLabel subtitulo = new JLabel(
            "Um mundo de histórias esperando por você"
        );
        subtitulo.setFont(new Font("Serif", Font.ITALIC, 16));
        subtitulo.setForeground(ROSA_TEXTO);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setBackground(ROSA_MEDIO);
        textos.add(titulo);
        textos.add(subtitulo);

        cabecalho.add(textos, BorderLayout.WEST);
        principal.add(cabecalho, BorderLayout.NORTH);

        // CAMPOS
        JPanel campos = new JPanel(new GridLayout(2, 2, 12, 12));
        campos.setBackground(ROSA_CLARO);
        campos.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ROSA_MEDIO, 2),
                "♡ Dados do empréstimo",
                0, 0,
                new Font("Serif", Font.BOLD, 16),
                ROSA_ESCURO
            )
        );

        campoTitulo = new JTextField();
        campoMatricula = new JTextField();

        estilizarCampo(campoTitulo);
        estilizarCampo(campoMatricula);

        campos.add(criarLabel("Título do livro:"));
        campos.add(campoTitulo);
        campos.add(criarLabel("Matrícula do leitor:"));
        campos.add(campoMatricula);

        // ACERVO
        areaAcervo = new JTextArea();
        areaAcervo.setEditable(false);
        areaAcervo.setLineWrap(true);
        areaAcervo.setWrapStyleWord(true);
        areaAcervo.setFont(new Font("Serif", Font.PLAIN, 16));
        areaAcervo.setForeground(ROSA_TEXTO);
        areaAcervo.setBackground(BRANCO);
        areaAcervo.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        JScrollPane scroll = new JScrollPane(areaAcervo);
        scroll.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ROSA_MEDIO, 2),
                "♡ Acervo da biblioteca",
                0, 0,
                new Font("Serif", Font.BOLD, 16),
                ROSA_ESCURO
            )
        );

        // CENTRO
        JPanel centro = new JPanel(new BorderLayout(12, 12));
        centro.setBackground(ROSA_CLARO);
        centro.add(campos, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);

        principal.add(centro, BorderLayout.CENTER);

        // BOTÕES
        JPanel botoes = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 10)
        );
        botoes.setBackground(ROSA_CLARO);

        JButton botaoEmprestar = criarBotao("♡ Emprestar");
        JButton botaoDevolver = criarBotao("♡ Devolver");
        JButton botaoAtualizar = criarBotao("♡ Atualizar acervo");
        JButton botaoConsultar = criarBotao("♡ Consultar livros");

        botoes.add(botaoEmprestar);
        botoes.add(botaoDevolver);
        botoes.add(botaoAtualizar);
        botoes.add(botaoConsultar);

        principal.add(botoes, BorderLayout.SOUTH);

        // AÇÕES
        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());
        botaoAtualizar.addActionListener(e -> atualizarAcervo());

        botaoConsultar.addActionListener(e -> {
            new TelaLivros().setVisible(true);
        });

        atualizarAcervo();
    }

    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Serif", Font.BOLD, 15));
        label.setForeground(ROSA_TEXTO);
        return label;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Serif", Font.BOLD, 13));
        botao.setForeground(BRANCO);
        botao.setBackground(ROSA_ESCURO);
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );
        return botao;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Serif", Font.PLAIN, 15));
        campo.setForeground(ROSA_TEXTO);
        campo.setBackground(BRANCO);
        campo.setCaretColor(ROSA_ESCURO);
        campo.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROSA_MEDIO, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            )
        );
    }

    // ATUALIZA O ACERVO COM OS LIVROS DO BANCO
    private void atualizarAcervo() {

        List<Livro> livros = dao.listarLivros();

        StringBuilder texto = new StringBuilder();

        if (livros.isEmpty()) {
            texto.append("Nenhum livro cadastrado no banco de dados.");
        } else {
            for (Livro livro : livros) {
                texto.append(livro.toString()).append("\n");
            }
        }

        areaAcervo.setText(texto.toString());
        areaAcervo.setCaretPosition(0);
    }

    private void emprestar() {
        String titulo = campoTitulo.getText().trim();
        String matricula = campoMatricula.getText().trim();

        if (titulo.isEmpty() || matricula.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Preencha o título e a matrícula."
            );
            return;
        }

        boolean resultado = biblioteca.emprestar(titulo, matricula);
        atualizarAcervo();

        if (resultado) {
            JOptionPane.showMessageDialog(
                this,
                "♡ Empréstimo realizado com sucesso!"
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Empréstimo recusado. Confira o título, a matrícula, "
                + "a disponibilidade e o limite do leitor."
            );
        }
    }

    private void devolver() {
        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Preencha o título do livro."
            );
            return;
        }

        boolean resultado = biblioteca.devolver(titulo);
        atualizarAcervo();

        if (resultado) {
            JOptionPane.showMessageDialog(
                this,
                "♡ Devolução registrada com sucesso!"
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Nenhum empréstimo ativo encontrado para esse título."
            );
        }
    }

    public static void main(String[] args) {

        Biblioteca biblioteca = new Biblioteca();

        // Carrega todos os livros cadastrados no MariaDB
        LivroDAO dao = new LivroDAO();
        List<Livro> livrosDoBanco = dao.listarLivros();

        for (Livro livro : livrosDoBanco) {
            biblioteca.cadastrarLivro(livro);
        }

        // Leitores disponíveis para empréstimos
        biblioteca.cadastrarLeitor(
            new Leitor("Pedro Alves", "2026010", 1)
        );

        biblioteca.cadastrarLeitor(
            new Leitor("Ana Lima", "2026011", 2)
        );

        SwingUtilities.invokeLater(() -> {
            TelaBiblioteca tela = new TelaBiblioteca(biblioteca);
            tela.setVisible(true);
        });
    }
}
