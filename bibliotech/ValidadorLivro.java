import java.time.Year;

public class ValidadorLivro {

    public static void validar(
        String titulo,
        String autor,
        int ano
    ) throws LivroInvalidoException {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new LivroInvalidoException(
                "O título do livro é obrigatório."
            );
        }

        if (autor == null || autor.trim().isEmpty()) {
            throw new LivroInvalidoException(
                "O autor do livro é obrigatório."
            );
        }

        int anoAtual = Year.now().getValue();

        if (ano < 1450 || ano > anoAtual + 1) {
            throw new LivroInvalidoException(
                "O ano deve estar entre 1450 e " + (anoAtual + 1) + "."
            );
        }
    }
}