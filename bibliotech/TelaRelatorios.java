/*
 * Disciplina: 2026-PS
 * Projeto   : BiblioTech
 * Arquivo   : TelaRelatorios.java
 * Autor     : Mayara
 * Descricao : apresenta os quatro relatorios do acervo e dos emprestimos.
 */
import javax.swing.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaRelatorios extends JFrame {
    private final RelatorioDAO dao = new RelatorioDAO();
    private final DefaultTableModel modelo = new DefaultTableModel();
    private final JTable tabela = new JTable(modelo);
    private final JLabel status = new JLabel("♡ Escolha um relatório para consultar.");

    private final Color ROSA_CLARO = new Color(255, 240, 246);
    private final Color ROSA_MEDIO = new Color(242, 190, 211);
    private final Color ROSA_ESCURO = new Color(180, 91, 130);
    private final Color ROSA_TEXTO = new Color(120, 65, 88);
    private final Color BRANCO = Color.WHITE;

    public TelaRelatorios() {
        setTitle("BiblioTech ♡ Relatórios");
        setSize(950, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBackground(ROSA_CLARO);
        principal.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        setContentPane(principal);

        JLabel titulo = new JLabel("♡ Relatórios da biblioteca");
        titulo.setFont(new Font("Serif", Font.BOLD, 27));
        titulo.setForeground(ROSA_ESCURO);
        principal.add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 8));
        botoes.setBackground(ROSA_CLARO);
        adicionarBotao(botoes, "Empréstimos em aberto", this::mostrarAbertos);
        adicionarBotao(botoes, "Situação do acervo", this::mostrarAcervo);
        adicionarBotao(botoes, "Empréstimos atrasados", this::mostrarAtrasados);
        adicionarBotao(botoes, "Por leitor", this::mostrarPorLeitor);
        adicionarBotao(botoes, "Exportar CSV", this::exportarRelatorio);

        tabela.setFont(new Font("Serif", Font.PLAIN, 15));
        tabela.setForeground(ROSA_TEXTO);
        tabela.setBackground(BRANCO);
        tabela.setRowHeight(28);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setFont(new Font("Serif", Font.BOLD, 15));
        tabela.getTableHeader().setBackground(ROSA_MEDIO);
        tabela.getTableHeader().setForeground(ROSA_ESCURO);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(ROSA_MEDIO, 2));
        scroll.getViewport().setBackground(BRANCO);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(ROSA_CLARO);
        centro.add(botoes, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        principal.add(centro, BorderLayout.CENTER);

        status.setFont(new Font("Serif", Font.ITALIC, 14));
        status.setForeground(ROSA_ESCURO);
        principal.add(status, BorderLayout.SOUTH);
    }

    private void adicionarBotao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Serif", Font.BOLD, 13));
        botao.setForeground(BRANCO);
        botao.setBackground(ROSA_ESCURO);
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.addActionListener(e -> acao.run());
        painel.add(botao);
    }

    private void exibir(String titulo, String[] colunas, List<Object[]> linhas) {
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        for (String coluna : colunas) modelo.addColumn(coluna);
        for (Object[] linha : linhas) modelo.addRow(linha);
        status.setText("♡ " + titulo + ": " + linhas.size() + " registro(s).");
    }

    private void mostrarAbertos() {
        consultar(() -> exibir(
            "Empréstimos em aberto",
            new String[]{"Livro", "Leitor", "Retirada", "Devolver até"},
            dao.listarEmprestimosEmAberto()
        ));
    }

    private void mostrarAcervo() {
        consultar(() -> exibir(
            "Situação do acervo",
            new String[]{"Livro", "Situação", "Leitor com o livro"},
            dao.listarSituacaoAcervo()
        ));
    }

    private void mostrarAtrasados() {
        consultar(() -> exibir(
            "Empréstimos atrasados",
            new String[]{"Livro", "Leitor", "Dias de atraso"},
            dao.listarAtrasados()
        ));
    }

    private void mostrarPorLeitor() {
        consultar(() -> exibir(
            "Empréstimos por leitor",
            new String[]{"Leitor", "Empréstimos", "Em mãos"},
            dao.listarPorLeitor()
        ));
    }


    /*
     * Exporta exatamente o relatório que está visível na tabela.
     * O arquivo fica na pasta pessoal do usuário, fora do repositório.
     */
    private void exportarRelatorio() {
        if (modelo.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Escolha um relatório antes de exportar.",
                "Nenhum relatório selecionado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Path arquivo = Paths.get(
            System.getProperty("user.home"),
            "relatorio-bibliotech.csv"
        );

        try (BufferedWriter escritor = Files.newBufferedWriter(
                arquivo, StandardCharsets.UTF_8)) {

            for (int coluna = 0; coluna < modelo.getColumnCount(); coluna++) {
                if (coluna > 0) escritor.write(";");
                escritor.write(escaparCSV(modelo.getColumnName(coluna)));
            }
            escritor.newLine();

            for (int linha = 0; linha < modelo.getRowCount(); linha++) {
                for (int coluna = 0; coluna < modelo.getColumnCount(); coluna++) {
                    if (coluna > 0) escritor.write(";");
                    Object valor = modelo.getValueAt(linha, coluna);
                    escritor.write(escaparCSV(valor == null ? "" : valor.toString()));
                }
                escritor.newLine();
            }

            status.setText("♡ Arquivo salvo em: " + arquivo);
            JOptionPane.showMessageDialog(
                this,
                "Relatório exportado com sucesso para:\n" + arquivo,
                "Exportação concluída",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Não foi possível salvar o relatório:\n" + e.getMessage(),
                "Erro ao exportar",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escaparCSV(String valor) {
        String texto = valor.replace("\\"", "\\"\\"");
        if (texto.contains(";") || texto.contains("\\"") ||
            texto.contains("\\n") || texto.contains("\\r")) {
            return "\\"" + texto + "\\"";
        }
        return texto;
    }

    private void consultar(Runnable consulta) {
        try {
            consulta.run();
        } catch (PersistenciaException e) {
            status.setText("♡ Não foi possível consultar o banco.");
            JOptionPane.showMessageDialog(
                this,
                e.getMessage() + "\nVerifique se o MariaDB está ativo.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaRelatorios().setVisible(true));
    }
}
