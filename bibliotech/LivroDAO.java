import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    // Adicionar livro sem capa
    public boolean adicionarLivro(
        String titulo,
        String autor,
        int ano
    ) {
        return adicionarLivro(titulo, autor, ano, null);
    }

    // Adicionar livro com capa
    public boolean adicionarLivro(
        String titulo,
        String autor,
        int ano,
        String capa
    ) {
        String sql =
            "INSERT INTO livros (titulo, autor, ano, capa) VALUES (?, ?, ?, ?)";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {
            stmt.setString(1, titulo);
            stmt.setString(2, autor);
            stmt.setInt(3, ano);
            stmt.setString(4, capa);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao adicionar livro.",
                e
            );
        }
    }

    // Atualizar livro sem modificar a capa
    public boolean atualizarLivro(
        int id,
        String titulo,
        String autor,
        int ano
    ) {
        String sql =
            "UPDATE livros SET titulo = ?, autor = ?, ano = ? WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {
            stmt.setString(1, titulo);
            stmt.setString(2, autor);
            stmt.setInt(3, ano);
            stmt.setInt(4, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao atualizar livro.",
                e
            );
        }
    }

    // Atualizar livro incluindo a capa
    public boolean atualizarLivro(
        int id,
        String titulo,
        String autor,
        int ano,
        String capa
    ) {
        String sql =
            "UPDATE livros SET titulo = ?, autor = ?, ano = ?, capa = ? WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {
            stmt.setString(1, titulo);
            stmt.setString(2, autor);
            stmt.setInt(3, ano);
            stmt.setString(4, capa);
            stmt.setInt(5, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao atualizar livro.",
                e
            );
        }
    }

    // Atualizar somente a capa
    public boolean atualizarCapa(int id, String caminho) {
        String sql = "UPDATE livros SET capa = ? WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {
            stmt.setString(1, caminho);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao atualizar a capa do livro.",
                e
            );
        }
    }

    // Excluir livro
    public boolean excluirLivro(int id) {
        String sql = "DELETE FROM livros WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao excluir livro.",
                e
            );
        }
    }

    // Listar todos os livros
    public List<Livro> listarLivros() {
        List<Livro> livros = new ArrayList<>();

        String sql =
            "SELECT id, titulo, autor, ano, capa FROM livros ORDER BY titulo";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery()
        ) {
            while (resultado.next()) {
                Livro livro = new Livro(
                    resultado.getInt("id"),
                    resultado.getString("titulo"),
                    resultado.getString("autor"),
                    resultado.getInt("ano"),
                    resultado.getString("capa")
                );

                livros.add(livro);
            }

            return livros;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao listar os livros.",
                e
            );
        }
    }

    // Buscar livro pelo ID
    public Livro buscarLivroPorId(int id) {
        String sql =
            "SELECT id, titulo, autor, ano, capa FROM livros WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return new Livro(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("autor"),
                        resultado.getInt("ano"),
                        resultado.getString("capa")
                    );
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao buscar livro pelo ID.",
                e
            );
        }
    }

    // Buscar livros pelo título
    public List<Livro> buscarLivrosPorTitulo(String titulo) {
        List<Livro> livros = new ArrayList<>();

        String sql =
            "SELECT id, titulo, autor, ano, capa " +
            "FROM livros " +
            "WHERE titulo LIKE ? " +
            "ORDER BY titulo";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setString(1, "%" + titulo + "%");

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Livro livro = new Livro(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("autor"),
                        resultado.getInt("ano"),
                        resultado.getString("capa")
                    );

                    livros.add(livro);
                }
            }

            return livros;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Erro ao buscar livros pelo título.",
                e
            );
        }
    }
}