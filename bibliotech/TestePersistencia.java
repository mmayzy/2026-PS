import java.util.List;

public class TestePersistencia {

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        System.out.println("=== TESTE DE PERSISTÊNCIA ===");

        try {
            List<Livro> livros = dao.listarLivros();

            System.out.println(
                "Conexão realizada com sucesso!"
            );

            System.out.println(
                "Quantidade de livros: " + livros.size()
            );

            if (livros.isEmpty()) {
                System.out.println(
                    "O banco está conectado, mas não há livros cadastrados."
                );
            }

        } catch (PersistenciaException e) {
            System.out.println(
                "Falha de persistência identificada corretamente."
            );

            System.out.println(
                "Mensagem: " + e.getMessage()
            );
        }
    }
}