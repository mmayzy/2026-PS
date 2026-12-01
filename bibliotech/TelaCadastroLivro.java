import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.*;

public class TelaCadastroLivro extends JDialog {

    private final LivroDAO dao = new LivroDAO();

    private final JTextField campoTitulo = new JTextField();
    private final JTextField campoAutor = new JTextField();
    private final JTextField campoAno = new JTextField();

    public TelaCadastroLivro(Frame dona) {
        super(dona, "BiblioTech - Novo Livro", true);

        setLayout(new GridLayout(4, 2, 8, 8));

        add(new JLabel("Título:"));
        add(campoTitulo);

        add(new JLabel("Autor:"));
        add(campoAutor);

        add(new JLabel("Ano:"));
        add(campoAno);

        JButton botaoSalvar = new JButton("Salvar");
        JButton botaoCancelar = new JButton("Cancelar");

        add(botaoSalvar);
        add(botaoCancelar);

        botaoSalvar.addActionListener(e -> salvar());
        botaoCancelar.addActionListener(e -> dispose());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setSize(420, 230);
        setLocationRelativeTo(dona);
    }

    private void salvar() {
        try {
            String titulo = campoTitulo.getText().trim();
            String autor = campoAutor.getText().trim();

            int ano = Integer.parseInt(
                campoAno.getText().trim()
            );

            ValidadorLivro.validar(titulo, autor, ano);

            boolean salvou = dao.adicionarLivro(
                titulo, autor, ano
            );

            if (salvou) {
                JOptionPane.showMessageDialog(
                    this,
                    "Livro cadastrado."
                );

                dispose();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível salvar o livro.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "O ano deve ser um número inteiro."
            );

        } catch (LivroInvalidoException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );

        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(
                this,
                "Não foi possível salvar o livro:\n"
                    + e.getMessage(),
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
