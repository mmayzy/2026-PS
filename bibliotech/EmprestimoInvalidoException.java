/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : EmprestimoInvalidoException.java
 * Autor     : Mayara
 * Descricao : representa uma regra de negocio que impede o emprestimo.
 */
public class EmprestimoInvalidoException extends Exception {
    public EmprestimoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
