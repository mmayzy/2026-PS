import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class TelaLivros extends JFrame {

    private final LivroDAO dao = new LivroDAO();

    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoId = new JTextField(8);
    private final JTextField campoTitulo = new JTextField(18);

    private final JLabel status =
        new JLabel("♡ Pronto para consultar livros.");

    // Paleta coquette
    private final Color ROSA_CLARO = new Color(255, 240, 246);
    private final Color ROSA_MEDIO = new Color(242, 190, 211);
    private final Color ROSA_ESCURO = new Color(180, 91, 130);
    private final Color ROSA_TEXTO = new Color(120, 65, 88);
    private final Color BRANCO = new Color(255, 255, 255);

    public TelaLivros() {

        setTitle("BiblioTech ♡ Consulta de Livros");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(ROSA_CLARO);
        principal.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 15, 25)
        );

        setContentPane(principal);

        // CABEÇALHO
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(ROSA_MEDIO);
        cabecalho.setBorder(
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        );

        JLabel titulo = new JLabel("♡ BiblioTech ♡");
        titulo.setFont(new Font("Serif", Font.BOLD, 30));
        titulo.setForeground(ROSA_ESCURO);

        JLabel subtitulo = new JLabel(
            "Seu cantinho especial de livros"
        );
        subtitulo.setFont(new Font("Serif", Font.ITALIC, 15));
        subtitulo.setForeground(ROSA_TEXTO);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setBackground(ROSA_MEDIO);
        textos.add(titulo);
        textos.add(subtitulo);

        cabecalho.add(textos, BorderLayout.WEST);
        principal.add(cabecalho, BorderLayout.NORTH);

        // MODELO DA TABELA
        modelo = new DefaultTableModel(
            new Object[]{"ID", "Capa", "Título", "Autor", "Ano"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int coluna) {
                if (coluna == 1) {
                    return ImageIcon.class;
                }
                return Object.class;
            }
        };

        tabela = new JTable(modelo);
        tabela.setFont(new Font("Serif", Font.PLAIN, 15));
        tabela.setForeground(ROSA_TEXTO);
        tabela.setBackground(BRANCO);
        tabela.setRowHeight(85);
        tabela.setGridColor(new Color(248, 218, 230));
        tabela.setSelectionBackground(new Color(250, 215, 230));
        tabela.setSelectionForeground(ROSA_TEXTO);
        tabela.setShowVerticalLines(false);
        tabela.setFillsViewportHeight(true);

        // Cabeçalho da tabela
        JTableHeader cabecalhoTabela = tabela.getTableHeader();
        cabecalhoTabela.setFont(new Font("Serif", Font.BOLD, 16));
        cabecalhoTabela.setBackground(ROSA_MEDIO);
        cabecalhoTabela.setForeground(ROSA_ESCURO);
        cabecalhoTabela.setPreferredSize(new Dimension(0, 40));

        // Centralizar ID e ano
        DefaultTableCellRenderer centralizar =
            new DefaultTableCellRenderer();

        centralizar.setHorizontalAlignment(SwingConstants.CENTER);

        tabela.getColumnModel().getColumn(0)
            .setCellRenderer(centralizar);

        tabela.getColumnModel().getColumn(4)
            .setCellRenderer(centralizar);

        // Renderizador das miniaturas
        tabela.getColumnModel().getColumn(1)
            .setCellRenderer(new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selecionado,
                    boolean foco,
                    int linha,
                    int coluna
                ) {
                    JLabel label = new JLabel();
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setVerticalAlignment(SwingConstants.CENTER);

                    if (value instanceof ImageIcon) {
                        label.setIcon((ImageIcon) value);
                        label.setText("");
                    } else {
                        label.setIcon(null);
                        label.setText("♡");
                    }

                    label.setOpaque(true);

                    if (selecionado) {
                        label.setBackground(new Color(250, 215, 230));
                    } else {
                        label.setBackground(
                            linha % 2 == 0 ? BRANCO : ROSA_CLARO
                        );
                    }

                    return label;
                }
            });

        // Alternar cores das demais células
        tabela.setDefaultRenderer(Object.class,
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selecionado,
                    boolean foco,
                    int linha,
                    int coluna
                ) {
                    Component componente =
                        super.getTableCellRendererComponent(
                            table, value, selecionado,
                            foco, linha, coluna
                        );

                    if (!selecionado) {
                        componente.setBackground(
                            linha % 2 == 0 ? BRANCO : ROSA_CLARO
                        );
                        componente.setForeground(ROSA_TEXTO);
                    }

                    setBorder(
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    );

                    return componente;
                }
            }
        );

        // Largura das colunas
        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        tabela.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(1).setMaxWidth(110);

        tabela.getColumnModel().getColumn(2).setPreferredWidth(300);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(
            BorderFactory.createLineBorder(ROSA_MEDIO, 2)
        );
        scroll.getViewport().setBackground(BRANCO);

        // PAINEL DE CONTROLES
        JPanel controles = new JPanel(new GridLayout(3, 1, 8, 8));
        controles.setBackground(ROSA_CLARO);
        controles.setBorder(
            BorderFactory.createEmptyBorder(5, 0, 5, 0)
        );

        // Busca por ID
        JPanel linhaId = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );
        linhaId.setBackground(ROSA_CLARO);

        JButton buscarId = criarBotao("Buscar por ID");
        JButton atualizar = criarBotao("Atualizar listagem");
        JButton mostrarTodos = criarBotao("Mostrar todos");

        estilizarCampo(campoId);

        linhaId.add(criarLabel("ID do livro:"));
        linhaId.add(campoId);
        linhaId.add(buscarId);
        linhaId.add(atualizar);
        linhaId.add(mostrarTodos);

        // Busca por título
        JPanel linhaTitulo = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );
        linhaTitulo.setBackground(ROSA_CLARO);

        JButton buscarTitulo = criarBotao("Buscar por título");
        JButton limpar = criarBotao("Limpar campos");

        estilizarCampo(campoTitulo);

        linhaTitulo.add(criarLabel("Título:"));
        linhaTitulo.add(campoTitulo);
        linhaTitulo.add(buscarTitulo);
        linhaTitulo.add(limpar);

        // Seleção de capa
        JPanel linhaCapa = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );
        linhaCapa.setBackground(ROSA_CLARO);

        JButton selecionarCapa = criarBotao("♡ Selecionar capa");

        JLabel dicaCapa = criarLabel(
            "Selecione um livro na tabela antes de escolher a imagem."
        );

        linhaCapa.add(selecionarCapa);
        linhaCapa.add(dicaCapa);

        JButton botaoNovo = criarBotao("♡ Novo livro");
        linhaCapa.add(botaoNovo);

        controles.add(linhaId);
        controles.add(linhaTitulo);
        controles.add(linhaCapa);

        // CENTRO
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(ROSA_CLARO);
        centro.add(controles, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);

        principal.add(centro, BorderLayout.CENTER);

        // RODAPÉ
        status.setFont(new Font("Serif", Font.ITALIC, 14));
        status.setForeground(ROSA_ESCURO);
        status.setBorder(
            BorderFactory.createEmptyBorder(8, 5, 5, 5)
        );

        principal.add(status, BorderLayout.SOUTH);

        // AÇÕES DOS BOTÕES
        buscarId.addActionListener(e -> buscarLivro());
        campoId.addActionListener(e -> buscarLivro());

        buscarTitulo.addActionListener(e -> buscarPorTitulo());
        campoTitulo.addActionListener(e -> buscarPorTitulo());

        atualizar.addActionListener(e -> carregarLivros());
        mostrarTodos.addActionListener(e -> carregarLivros());

        selecionarCapa.addActionListener(e -> selecionarCapa());
        botaoNovo.addActionListener(e -> novoLivro());

        limpar.addActionListener(e -> {
            campoId.setText("");
            campoTitulo.setText("");
            campoId.requestFocus();
            status.setText("♡ Campos limpos.");
        });

        carregarLivros();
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
            BorderFactory.createEmptyBorder(9, 14, 9, 14)
        );

        return botao;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Serif", Font.PLAIN, 14));
        campo.setForeground(ROSA_TEXTO);
        campo.setBackground(BRANCO);
        campo.setCaretColor(ROSA_ESCURO);
        campo.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROSA_MEDIO, 1),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)
            )
        );
    }

    // Carregar miniatura da capa
    private ImageIcon carregarMiniatura(String caminho) {
        if (caminho == null || caminho.trim().isEmpty()) {
            return null;
        }

        File arquivo = new File(caminho);

        if (!arquivo.isFile()) {
            return null;
        }

        ImageIcon imagem = new ImageIcon(caminho);

        Image imagemRedimensionada = imagem.getImage()
            .getScaledInstance(55, 75, Image.SCALE_SMOOTH);

        return new ImageIcon(imagemRedimensionada);
    }

    // Adicionar livro à tabela
    private void adicionarLinha(Livro livro) {
        modelo.addRow(new Object[]{
            livro.getId(),
            carregarMiniatura(livro.getCapa()),
            livro.getTitulo(),
            livro.getAutor(),
            livro.getAno()
        });
    }

    // Carregar todos os livros
    private void carregarLivros() {
        try {
            List<Livro> livros = dao.listarLivros();

            modelo.setRowCount(0);

            for (Livro livro : livros) {
                adicionarLinha(livro);
            }

            status.setText(
                "♡ Livros apresentados: " + livros.size()
            );

        } catch (PersistenciaException e) {
            status.setText("♡ Não foi possível carregar os livros.");

            JOptionPane.showMessageDialog(
                this,
                e.getMessage() + "\nVerifique se o MariaDB está ativo.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Buscar livro por ID
    private void buscarLivro() {
        String texto = campoId.getText().trim();

        int id;

        try {
            id = Integer.parseInt(texto);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Informe um ID numérico válido.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (id <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "O ID deve ser um número positivo.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Livro livro = dao.buscarLivroPorId(id);

            modelo.setRowCount(0);

            if (livro == null) {
                status.setText(
                    "♡ Nenhum livro encontrado para o ID " + id
                );

                JOptionPane.showMessageDialog(
                    this,
                    "Livro não encontrado."
                );

            } else {
                adicionarLinha(livro);

                status.setText(
                    "♡ Livro encontrado: " + livro.getTitulo()
                );
            }

        } catch (PersistenciaException e) {
            status.setText("♡ Erro ao consultar o livro.");

            JOptionPane.showMessageDialog(
                this,
                e.getMessage() + "\nVerifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Buscar livros por título
    private void buscarPorTitulo() {
        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Informe o título do livro.",
                "Campo obrigatório",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            List<Livro> livros = dao.buscarLivrosPorTitulo(titulo);

            modelo.setRowCount(0);

            for (Livro livro : livros) {
                adicionarLinha(livro);
            }

            status.setText(
                "♡ Livros encontrados: " + livros.size()
            );

            if (livros.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Nenhum livro encontrado."
                );
            }

        } catch (PersistenciaException e) {
            status.setText("♡ Erro ao pesquisar livros.");

            JOptionPane.showMessageDialog(
                this,
                e.getMessage() + "\nVerifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Selecionar e salvar capa
    private void selecionarCapa() {
        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Selecione um livro na tabela primeiro.",
                "Nenhum livro selecionado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int linhaModelo =
            tabela.convertRowIndexToModel(linhaSelecionada);

        int id = (int) modelo.getValueAt(linhaModelo, 0);
        String titulo = (String) modelo.getValueAt(linhaModelo, 2);

        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher capa para " + titulo);

        FileNameExtensionFilter filtro =
            new FileNameExtensionFilter(
                "Imagens (JPG, JPEG, PNG, GIF)",
                "jpg", "jpeg", "png", "gif"
            );

        seletor.setFileFilter(filtro);

        int resultado = seletor.showOpenDialog(this);

        if (resultado != JFileChooser.APPROVE_OPTION) {
            status.setText("♡ Seleção de capa cancelada.");
            return;
        }

        File arquivoSelecionado = seletor.getSelectedFile();

        try {
            String caminho =
                ImagemLivro.salvarImagem(arquivoSelecionado);

            boolean atualizado = dao.atualizarCapa(id, caminho);

            if (atualizado) {
                carregarLivros();

                status.setText("♡ Capa atualizada: " + titulo);

                JOptionPane.showMessageDialog(
                    this,
                    "A capa de \"" + titulo + "\" foi salva com sucesso!",
                    "Capa adicionada",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível atualizar o livro no banco de dados.",
                    "Erro ao atualizar",
                    JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Não foi possível salvar a imagem:\n" + e.getMessage(),
                "Erro ao salvar capa",
                JOptionPane.ERROR_MESSAGE
            );

            status.setText("♡ Erro ao salvar a capa.");

        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage() + "\nVerifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );

            status.setText("♡ Erro ao atualizar a capa.");
        }
    }

    private void novoLivro() {
        new TelaCadastroLivro(this).setVisible(true);
        carregarLivros();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaLivros().setVisible(true);
        });
    }
}