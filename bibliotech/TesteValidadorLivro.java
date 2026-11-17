public class TesteValidadorLivro {

    public static void main(String[] args) {

        System.out.println("=== TESTE DO VALIDADOR ===");

        testarLivro("", "Machado de Assis", 1899);
        testarLivro("Dom Casmurro", "", 1899);
        testarLivro("Dom Casmurro", "Machado de Assis", 1200);
        testarLivro("Dom Casmurro", "Machado de Assis", 1899);
    }

    private static void testarLivro(
        String titulo,
        String autor,
        int ano
    ) {
        try {
            ValidadorLivro.validar(titulo, autor, ano);

            System.out.println(
                "Livro válido: " + titulo
            );

        } catch (LivroInvalidoException e) {
            System.out.println(
                "Livro inválido: " + e.getMessage()
            );
        }
    }
}