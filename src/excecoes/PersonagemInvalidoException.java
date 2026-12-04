package excecoes;

/**
 * Exceção lançada quando um personagem recebe dados inválidos.
 */
public class PersonagemInvalidoException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2L;

	/**
	 * Cria a exceção com uma mensagem.
	 *
	 * @param mensagem descrição do erro
	 */
	public PersonagemInvalidoException(String mensagem) {
		super(mensagem);
	}

}
