/*
 * Disciplina: 2026-PS
 * Projeto   : BiblioTech
 * Arquivo   : RelatorioDAO.java
 * Autor     : Mayara
 * Descricao : consultas que transformam os dados persistidos em relatorios.
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    public List<Object[]> listarEmprestimosEmAberto() {
        String sql = "SELECT l.titulo, r.nome, e.data_retirada, e.data_prevista " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL " +
                     "ORDER BY l.titulo";
        return consultar(sql);
    }

    public List<Object[]> listarSituacaoAcervo() {
        String sql = "SELECT l.titulo, " +
                     "IF(e.id IS NULL, 'disponível', 'emprestado') AS situacao, " +
                     "r.nome AS leitor " +
                     "FROM livros l " +
                     "LEFT JOIN emprestimos e ON e.livro_id = l.id " +
                     "AND e.data_devolucao IS NULL " +
                     "LEFT JOIN leitores r ON r.id = e.leitor_id " +
                     "ORDER BY l.titulo";
        return consultar(sql);
    }

    public List<Object[]> listarAtrasados() {
        String sql = "SELECT l.titulo, r.nome, " +
                     "DATEDIFF(CURDATE(), e.data_prevista) AS dias_de_atraso " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL " +
                     "AND e.data_prevista < CURDATE() " +
                     "ORDER BY dias_de_atraso DESC, l.titulo";
        return consultar(sql);
    }

    public List<Object[]> listarPorLeitor() {
        String sql = "SELECT r.nome, COUNT(e.id) AS emprestimos, " +
                     "COUNT(e.id) - COUNT(e.data_devolucao) AS em_maos " +
                     "FROM leitores r " +
                     "LEFT JOIN emprestimos e ON e.leitor_id = r.id " +
                     "GROUP BY r.id, r.nome " +
                     "ORDER BY r.nome";
        return consultar(sql);
    }

    /*
     * Executa uma consulta e transforma cada linha em um vetor de valores.
     * O método é privado para que a classe exponha apenas os quatro relatórios.
     */
    private List<Object[]> consultar(String sql) {
        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            ResultSetMetaData metadados = resultado.getMetaData();
            int quantidadeColunas = metadados.getColumnCount();

            while (resultado.next()) {
                Object[] linha = new Object[quantidadeColunas];
                for (int coluna = 1; coluna <= quantidadeColunas; coluna++) {
                    linha[coluna - 1] = resultado.getObject(coluna);
                }
                linhas.add(linha);
            }

            return linhas;
        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível consultar os relatórios.", e
            );
        }
    }
}
