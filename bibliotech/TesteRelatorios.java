/*
 * Disciplina: 2026-PS
 * Projeto   : BiblioTech
 * Arquivo   : TesteRelatorios.java
 * Autor     : Mayara
 * Descricao : verifica os quatro relatorios com dados temporarios no MariaDB.
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class TesteRelatorios {
    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("PASSOU: " + descricao);
        } else {
            falharam++;
            System.out.println("FALHOU: " + descricao);
        }
    }

    public static void main(String[] args) {
        int livro1 = -1;
        int livro2 = -1;
        int leitor1 = -1;
        int leitor2 = -1;
        String matricula1 = "R" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String matricula2 = "R" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        EmprestimoDAO emprestimos = new EmprestimoDAO();
        RelatorioDAO relatorios = new RelatorioDAO();

        try {
            try (Connection c = Conexao.conectar()) {
                livro1 = criarLivro(c, "Relatorio emprestado");
                livro2 = criarLivro(c, "Relatorio disponivel");
                leitor1 = criarLeitor(c, "Leitora Relatorio A", matricula1);
                leitor2 = criarLeitor(c, "Leitor Relatorio B", matricula2);
            }

            emprestimos.registrarEmprestimo(livro1, matricula1);
            envelhecerEmprestimo(livro1);

            List<Object[]> abertos = relatorios.listarEmprestimosEmAberto();
            verificar("lista empréstimo em aberto com título e leitor",
                contemTexto(abertos, 0, "Relatorio emprestado") &&
                contemTexto(abertos, 1, "Leitora Relatorio A")); // 1

            List<Object[]> acervo = relatorios.listarSituacaoAcervo();
            verificar("LEFT JOIN mantém livro emprestado no acervo",
                contemSituacao(acervo, "Relatorio emprestado", "emprestado")); // 2
            verificar("LEFT JOIN mantém livro disponível no acervo",
                contemSituacao(acervo, "Relatorio disponivel", "disponível")); // 3

            List<Object[]> atrasados = relatorios.listarAtrasados();
            verificar("lista empréstimo atrasado",
                contemTexto(atrasados, 0, "Relatorio emprestado")); // 4
            verificar("calcula os dias de atraso",
                diasAtraso(atrasados, "Relatorio emprestado") == 5); // 5

            List<Object[]> porLeitor = relatorios.listarPorLeitor();
            Object[] dadosLeitora = linhaComTexto(porLeitor, 0, "Leitora Relatorio A");
            verificar("relatório por leitor inclui quem pegou livro",
                dadosLeitora != null); // 6
            verificar("conta todos os empréstimos do leitor",
                dadosLeitora != null && numero(dadosLeitora[1]) == 1); // 7
            verificar("conta livro ainda em mãos",
                dadosLeitora != null && numero(dadosLeitora[2]) == 1); // 8

            Object[] dadosLeitor = linhaComTexto(porLeitor, 0, "Leitor Relatorio B");
            verificar("LEFT JOIN inclui leitor sem empréstimo com zero",
                dadosLeitor != null && numero(dadosLeitor[1]) == 0 &&
                numero(dadosLeitor[2]) == 0); // 9

            verificar("devolução remove livro da lista de abertos",
                emprestimos.registrarDevolucao(livro1) &&
                !contemTexto(relatorios.listarEmprestimosEmAberto(), 0, "Relatorio emprestado")); // 10

            Object[] depoisDaDevolucao = linhaComTexto(
                relatorios.listarPorLeitor(), 0, "Leitora Relatorio A"
            );
            verificar("histórico permanece e quantidade em mãos vira zero",
                depoisDaDevolucao != null && numero(depoisDaDevolucao[1]) == 1 &&
                numero(depoisDaDevolucao[2]) == 0); // 11

        } catch (Exception e) {
            falharam++;
            System.out.println("FALHOU: erro inesperado: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try (Connection c = Conexao.conectar()) {
                if (livro1 > 0) apagarEmprestimos(c, livro1);
                if (livro2 > 0) apagarEmprestimos(c, livro2);
                if (leitor1 > 0) apagarLeitor(c, leitor1);
                if (leitor2 > 0) apagarLeitor(c, leitor2);
                if (livro1 > 0) apagarLivro(c, livro1);
                if (livro2 > 0) apagarLivro(c, livro2);
            } catch (SQLException e) {
                falharam++;
                System.out.println("FALHOU: limpeza dos registros de teste: " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }

    private static int criarLivro(Connection c, String titulo) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO livros (titulo, autor, ano) VALUES (?, 'Teste de relatório', 2026)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            p.setString(1, titulo + " " + UUID.randomUUID().toString().substring(0, 8));
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        }
    }

    private static int criarLeitor(Connection c, String nome, String matricula) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO leitores (nome, matricula, limite_emprestimos) VALUES (?, ?, 3)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            p.setString(1, nome);
            p.setString(2, matricula);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        }
    }

    private static void envelhecerEmprestimo(int livroId) throws SQLException {
        String sql = "UPDATE emprestimos SET data_retirada = DATE_SUB(CURDATE(), INTERVAL 12 DAY), " +
                     "data_prevista = DATE_SUB(CURDATE(), INTERVAL 5 DAY) " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, livroId);
            p.executeUpdate();
        }
    }

    private static boolean contemTexto(List<Object[]> linhas, int coluna, String trecho) {
        for (Object[] linha : linhas) {
            if (linha[coluna] != null && linha[coluna].toString().contains(trecho)) return true;
        }
        return false;
    }

    private static boolean contemSituacao(List<Object[]> linhas, String titulo, String situacao) {
        for (Object[] linha : linhas) {
            if (linha[0] != null && linha[0].toString().contains(titulo) &&
                situacao.equals(linha[1].toString())) return true;
        }
        return false;
    }

    private static Object[] linhaComTexto(List<Object[]> linhas, int coluna, String trecho) {
        for (Object[] linha : linhas) {
            if (linha[coluna] != null && linha[coluna].toString().contains(trecho)) return linha;
        }
        return null;
    }

    private static int diasAtraso(List<Object[]> linhas, String titulo) {
        for (Object[] linha : linhas) {
            if (linha[0] != null && linha[0].toString().contains(titulo)) {
                return numero(linha[2]);
            }
        }
        return -1;
    }

    private static int numero(Object valor) {
        return valor instanceof Number ? ((Number) valor).intValue() : -1;
    }

    private static void apagarEmprestimos(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("DELETE FROM emprestimos WHERE livro_id = ?")) {
            p.setInt(1, id); p.executeUpdate();
        }
    }
    private static void apagarLeitor(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("DELETE FROM leitores WHERE id = ?")) {
            p.setInt(1, id); p.executeUpdate();
        }
    }
    private static void apagarLivro(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("DELETE FROM livros WHERE id = ?")) {
            p.setInt(1, id); p.executeUpdate();
        }
    }
}
