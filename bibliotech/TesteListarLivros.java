import java.util.List;

public class TesteListarLivros {

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        System.out.println("=== LIVROS CADASTRADOS ===");

        try {
            List<Livro> livros = dao.listarLivros();

            if (livros.isEmpty()) {
                System.out.println("Nenhum livro encontrado.");
            } else {
                for (Livro livro : livros) {
                    System.out.println(
                        livro.getId() + " - " +
                        livro.getTitulo() + " - " +
                        livro.getAutor() + " (" +
                        livro.getAno() + ")"
                    );
                }
            }

        } catch (PersistenciaException e) {
            System.out.println(
                "Não foi possível listar os livros. " +
                "Verifique se o banco de dados está ligado."
            );
        }
    }
}