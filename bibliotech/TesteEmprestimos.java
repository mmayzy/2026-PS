/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TesteEmprestimos.java
 * Autor     : Mayara
 * Descricao : verifica as regras e a persistencia de emprestimos no MariaDB.
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class TesteEmprestimos {
    private static int passou = 0;
    private static int falhou = 0;

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            passou++;
            System.out.println("PASSOU: " + descricao);
        } else {
            falhou++;
            System.out.println("FALHOU: " + descricao);
        }
    }

    private static boolean recusa(EmprestimoDAO dao, int livroId, String matricula, String mensagem) {
        try {
            dao.registrarEmprestimo(livroId, matricula);
            return false;
        } catch (EmprestimoInvalidoException e) {
            return mensagem.equals(e.getMessage());
        }
    }

    public static void main(String[] args) {
        int livro1 = -1, livro2 = -1, leitor1 = -1, leitor2 = -1;
        String matricula1 = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String matricula2 = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        EmprestimoDAO dao = new EmprestimoDAO();

        try {
            try (Connection c = Conexao.conectar()) {
                livro1 = criarLivro(c, "Teste empréstimo A");
                livro2 = criarLivro(c, "Teste empréstimo B");
                leitor1 = criarLeitor(c, "Leitor teste A", matricula1, 1);
                leitor2 = criarLeitor(c, "Leitor teste B", matricula2, 2);
            }

            dao.registrarEmprestimo(livro1, matricula1);
            verificar("registra empréstimo válido", true);                                      // 1
            verificar("lista o empréstimo em aberto", contemLivro(dao.listarEmAberto(), livro1)); // 2
            verificar("livro emprestado fica indisponível", !dao.estaDisponivel(livro1));          // 3
            verificar("recusa livro já emprestado", recusa(dao, livro1, matricula2,
                "Este livro já está emprestado."));                                               // 4
            verificar("recusa livro inexistente", recusa(dao, 999999, matricula2,
                "Livro não encontrado."));                                                         // 5
            verificar("recusa leitor inexistente", recusa(dao, livro2, "MATRICULA-INEXISTENTE",
                "Leitor não encontrado."));                                                        // 6
            verificar("recusa leitor no limite", recusa(dao, livro2, matricula1,
                "O leitor já está no limite de empréstimos."));                                    // 7

            dao.registrarEmprestimo(livro2, matricula2);
            verificar("permite empréstimo para outro leitor", contemLivro(dao.listarEmAberto(), livro2)); // 8
            verificar("grava prazo de sete dias", prazoCorreto(livro1));                            // 9
            verificar("registra devolução", dao.registrarDevolucao(livro1));                         // 10
            verificar("livro devolvido fica disponível", dao.estaDisponivel(livro1));                // 11
            verificar("recusa segunda devolução", !dao.registrarDevolucao(livro1));                  // 12
            verificar("mantém o registro no histórico", existeHistorico(livro1));                    // 13
            verificar("remove devolvido da lista de abertos", !contemLivro(dao.listarEmAberto(), livro1)); // 14
            verificar("novo DAO recupera empréstimo ainda aberto", contemLivro(new EmprestimoDAO().listarEmAberto(), livro2)); // 15
        } catch (Exception e) {
            falhou++;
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
                falhou++;
                System.out.println("FALHOU: limpeza dos registros de teste: " + e.getMessage());
            }
        }
        System.out.println(passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) System.exit(1);
    }

    private static int criarLivro(Connection c, String titulo) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO livros (titulo, autor, ano) VALUES (?, 'Teste automático', 2026)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            p.setString(1, titulo + " " + UUID.randomUUID().toString().substring(0, 8));
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        }
    }

    private static int criarLeitor(Connection c, String nome, String matricula, int limite) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO leitores (nome, matricula, limite_emprestimos) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            p.setString(1, nome);
            p.setString(2, matricula);
            p.setInt(3, limite);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        }
    }

    private static boolean contemLivro(List<Object[]> linhas, int id) {
        for (Object[] linha : linhas) if (((Number) linha[0]).intValue() == id) return true;
        return false;
    }

    private static boolean prazoCorreto(int livroId) throws SQLException {
        String sql = "SELECT DATEDIFF(data_prevista, data_retirada) FROM emprestimos " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection c = Conexao.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, livroId);
            try (ResultSet r = p.executeQuery()) { return r.next() && r.getInt(1) == EmprestimoDAO.PRAZO_DIAS; }
        }
    }

    private static boolean existeHistorico(int livroId) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement p =
                c.prepareStatement("SELECT COUNT(*) FROM emprestimos WHERE livro_id = ?")) {
            p.setInt(1, livroId);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1) == 1; }
        }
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
