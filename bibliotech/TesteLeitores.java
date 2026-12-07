/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TesteLeitores.java
 * Autor     : Mayara
 * Descricao : verifica o cadastro, as regras e a limpeza dos testes (Aula 48).
 */
import java.util.List;

public class TesteLeitores {
    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("OK      " + requisito);
        } else {
            falharam++;
            System.out.println("FALHOU  " + requisito);
        }
    }

    // Confere tanto se a excecao foi lancada quanto se a mensagem e a esperada.
    private static void verificarValidacao(
        String requisito, String nome, String matricula, int limite,
        String mensagemEsperada
    ) {
        try {
            ValidadorLeitor.validar(nome, matricula, limite);
            verificar(requisito, false);
        } catch (LeitorInvalidoException e) {
            verificar(requisito, mensagemEsperada.equals(e.getMessage()));
        }
    }

    public static void main(String[] args) {
        // Nivel B: uma verificacao automatizada para cada regra do validador.
        verificarValidacao(
            "ValidadorLeitor recusa nome em branco",
            "   ", "TESTE-NOME", 3, "O nome é obrigatório."
        );
        verificarValidacao(
            "ValidadorLeitor recusa matricula em branco",
            "Leitor de Teste", "  ", 3, "A matrícula é obrigatória."
        );
        verificarValidacao(
            "ValidadorLeitor recusa limite fora de 1 a 5",
            "Leitor de Teste", "TESTE-LIMITE", 0,
            "O limite deve ficar entre 1 e 5 livros."
        );

        // Nivel C: verificacoes integradas com o banco de dados.
        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-48";

        try {
            Leitor sobra = dao.buscarLeitorPorMatricula(matricula);
            if (sobra != null) dao.excluirLeitor(sobra.getId());

            verificar("RF02 cadastro de leitor e salvo",
                dao.adicionarLeitor("Leitor de Teste", matricula, 2));

            Leitor doBanco = dao.buscarLeitorPorMatricula(matricula);
            verificar("RF02 leitor aparece na busca por matricula",
                doBanco != null);
            verificar("RF02 leitor recebe o id gerado pelo banco",
                doBanco != null && doBanco.getId() > 0);
            verificar("RF02 leitor recuperado pode pegar livro",
                doBanco != null && doBanco.podePegarEmprestado());
            verificar("RF02 matricula repetida e recusada",
                !dao.adicionarLeitor("Outra Pessoa", matricula, 3));

            boolean naLista = false;
            List<Leitor> leitores = dao.listarLeitores();
            for (Leitor leitor : leitores) {
                if (matricula.equals(leitor.getMatricula())) naLista = true;
            }
            verificar("RF02 leitor aparece na listagem", naLista);

            if (doBanco != null) dao.excluirLeitor(doBanco.getId());
            verificar("o teste remove o leitor que criou",
                dao.buscarLeitorPorMatricula(matricula) == null);

        } catch (PersistenciaException e) {
            System.out.println("Erro ao executar testes de banco: " + e.getMessage());
            falharam++;
        }

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}
