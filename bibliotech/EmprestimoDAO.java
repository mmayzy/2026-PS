/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : EmprestimoDAO.java
 * Autor     : Mayara
 * Descricao : registra emprestimos, devolucoes e consulta o historico.
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {
    public static final int PRAZO_DIAS = 7;

    private static final String LIVRO_NAO_ENCONTRADO = "Livro não encontrado.";
    private static final String LEITOR_NAO_ENCONTRADO = "Leitor não encontrado.";
    private static final String LIVRO_EMPRESTADO = "Este livro já está emprestado.";
    private static final String LIMITE_ATINGIDO = "O leitor já está no limite de empréstimos.";

    public void registrarEmprestimo(int livroId, String matricula)
            throws EmprestimoInvalidoException {
        String sqlLivro = "SELECT id FROM livros WHERE id = ?";
        String sqlLeitor = "SELECT id, limite_emprestimos FROM leitores WHERE matricula = ?";
        String sqlLivroAberto = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";
        String sqlLeitorAberto = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND data_devolucao IS NULL";
        String sqlInsert = "INSERT INTO emprestimos (livro_id, leitor_id, data_retirada, data_prevista) " +
                           "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY))";

        try (Connection conexao = Conexao.conectar()) {
            int leitorId;
            int limite;

            try (PreparedStatement comando = conexao.prepareStatement(sqlLivro)) {
                comando.setInt(1, livroId);
                try (ResultSet resultado = comando.executeQuery()) {
                    if (!resultado.next()) throw new EmprestimoInvalidoException(LIVRO_NAO_ENCONTRADO);
                }
            }

            try (PreparedStatement comando = conexao.prepareStatement(sqlLeitor)) {
                comando.setString(1, matricula);
                try (ResultSet resultado = comando.executeQuery()) {
                    if (!resultado.next()) throw new EmprestimoInvalidoException(LEITOR_NAO_ENCONTRADO);
                    leitorId = resultado.getInt("id");
                    limite = resultado.getInt("limite_emprestimos");
                }
            }

            if (contar(conexao, sqlLivroAberto, livroId) > 0) {
                throw new EmprestimoInvalidoException(LIVRO_EMPRESTADO);
            }
            if (contar(conexao, sqlLeitorAberto, leitorId) >= limite) {
                throw new EmprestimoInvalidoException(LIMITE_ATINGIDO);
            }

            try (PreparedStatement comando = conexao.prepareStatement(sqlInsert)) {
                comando.setInt(1, livroId);
                comando.setInt(2, leitorId);
                comando.setInt(3, PRAZO_DIAS);
                comando.executeUpdate();
            }
        } catch (EmprestimoInvalidoException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean registrarDevolucao(int livroId) {
        String sql = "UPDATE emprestimos SET data_devolucao = CURDATE() " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, livroId);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public boolean estaDisponivel(int livroId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection conexao = Conexao.conectar()) {
            return contar(conexao, sql, livroId) == 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar a disponibilidade.", e);
        }
    }

    public List<Object[]> listarEmAberto() {
        List<Object[]> linhas = new ArrayList<>();
        String sql = "SELECT e.livro_id, l.titulo, r.nome, r.matricula, " +
                     "e.data_retirada, e.data_prevista " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL ORDER BY e.data_prevista, l.titulo";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                linhas.add(new Object[] {
                    resultado.getInt("livro_id"),
                    resultado.getString("titulo"),
                    resultado.getString("nome"),
                    resultado.getString("matricula"),
                    resultado.getDate("data_retirada").toString(),
                    resultado.getDate("data_prevista").toString()
                });
            }
            return linhas;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os empréstimos.", e);
        }
    }

    private int contar(Connection conexao, String sql, int id) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }
}
