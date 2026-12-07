/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TelaLeitores.java
 * Autor     : Mayara
 * Descricao : janela para cadastrar, listar e excluir leitores (Aula 48).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaLeitores extends JFrame {
    private final LeitorDAO dao = new LeitorDAO();
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoMatricula = new JTextField(10);
    private final JTextField campoLimite = new JTextField("3", 3);
    private final JLabel status = new JLabel("Pronto.");

    public TelaLeitores() {
        setTitle("BiblioTech ♡ Leitores");
        setSize(900, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Matrícula", "Limite"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoCadastrar = new JButton("♡ Cadastrar leitor");
        JButton botaoExcluir = new JButton("Excluir selecionado");
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Matrícula:"));
        formulario.add(campoMatricula);
        formulario.add(new JLabel("Limite:"));
        formulario.add(campoLimite);
        formulario.add(botaoCadastrar);
        formulario.add(botaoExcluir);
        add(formulario, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoCadastrar.addActionListener(e -> cadastrar());
        botaoExcluir.addActionListener(e -> excluirSelecionado());
        carregarLeitores();
    }

    private void carregarLeitores() {
        try {
            List<Leitor> leitores = dao.listarLeitores();
            modelo.setRowCount(0);
            for (Leitor leitor : leitores) {
                modelo.addRow(new Object[]{
                    leitor.getId(), leitor.getNome(),
                    leitor.getMatricula(), leitor.getLimiteEmprestimos()
                });
            }
            status.setText("Leitores cadastrados: " + leitores.size());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void cadastrar() {
        status.setText("Pronto.");
        try {
            String nome = campoNome.getText().trim();
            String matricula = campoMatricula.getText().trim();
            int limite = Integer.parseInt(campoLimite.getText().trim());

            // A validacao acontece antes de qualquer acesso ao DAO.
            ValidadorLeitor.validar(nome, matricula, limite);
            boolean salvou = dao.adicionarLeitor(nome, matricula, limite);

            if (salvou) {
                campoNome.setText("");
                campoMatricula.setText("");
                campoLimite.setText("3");
                carregarLeitores();
                status.setText("Leitor cadastrado: " + nome);
            } else {
                JOptionPane.showMessageDialog(
                    this, "Já existe um leitor com a matrícula " + matricula + ".",
                    "Matrícula já cadastrada", JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "O limite deve ser um número inteiro.",
                "Valor inválido", JOptionPane.WARNING_MESSAGE
            );
        } catch (LeitorInvalidoException e) {
            JOptionPane.showMessageDialog(
                this, e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE
            );
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    // Nivel A: exclui somente a linha selecionada, depois de confirmar.
    private void excluirSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(
                this, "Selecione um leitor na tabela.",
                "Nenhum leitor selecionado", JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int id = ((Number) modelo.getValueAt(linha, 0)).intValue();
        String nome = String.valueOf(modelo.getValueAt(linha, 1));

        int resposta = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente excluir o leitor " + nome + "?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (resposta != JOptionPane.YES_OPTION) return;

        try {
            if (dao.excluirLeitor(id)) {
                carregarLeitores();
                status.setText("Leitor excluído: " + nome);
            } else {
                status.setText("O leitor selecionado não foi encontrado.");
                JOptionPane.showMessageDialog(
                    this, "O leitor não foi encontrado no banco.",
                    "Exclusão não realizada", JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void avisarBancoFora() {
        status.setText("Erro ao consultar o banco.");
        JOptionPane.showMessageDialog(
            this,
            "Não foi possível falar com o banco. Verifique a conexão com o MariaDB.",
            "Erro de conexão", JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLeitores().setVisible(true));
    }
}
