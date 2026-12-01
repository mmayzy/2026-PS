
import java.util.List;

public class TesteCorrecoes {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(
        String correcao,
        boolean condicao
    ) {
        if (condicao) {
            passaram++;
            System.out.println("OK      " + correcao);
        } else {
            falharam++;
            System.out.println("FALHOU  " + correcao);
        }
    }

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        try {
            List<Livro> livros = dao.listarLivros();

            if (livros.isEmpty()) {
                System.out.println(
                    "A tabela livros esta vazia: cadastre um livro e rode de novo."
                );
                return;
            }

            // P1: livros recuperados do banco devem estar disponíveis.
            Livro daLista = livros.get(0);

            Livro daBusca = dao.buscarLivroPorId(
                daLista.getId()
            );

            verificar(
                "P1 livro da listagem nasce disponivel",
                daLista.estaDisponivel()
            );

            verificar(
                "P1 livro da busca por id nasce disponivel",
                daBusca != null && daBusca.estaDisponivel()
            );

            // P3: cadastro válido e busca pelo título.
            String titulo = "Livro de teste da Aula 47";

            boolean salvou = dao.adicionarLivro(
                titulo,
                "Turma de PS",
                2026
            );

            List<Livro> achados =
                dao.buscarLivrosPorTitulo(titulo);

            verificar(
                "P3 cadastro valido e salvo",
                salvou
            );

            verificar(
                "P3 livro cadastrado aparece na busca por titulo",
                achados.size() == 1
            );

            // Limpa o registro criado pelo teste.
            for (Livro achado : achados) {
                dao.excluirLivro(achado.getId());
            }

            verificar(
                "P3 o teste limpou o que criou",
                dao.buscarLivrosPorTitulo(titulo).isEmpty()
            );

            // P5: atualizar livro inexistente deve retornar false.
            boolean atualizou = dao.atualizarLivro(
                -1,
                "Livro inexistente",
                "Autor inexistente",
                2026
            );

            verificar(
                "P5 atualizar livro inexistente retorna false",
                !atualizou
            );

        } catch (PersistenciaException e) {
            System.out.println(
                "Erro ao executar os testes: " + e.getMessage()
            );
        }

        System.out.println();

        System.out.println(
            passaram + " passaram, "
            + falharam + " falharam."
        );
    }
}
