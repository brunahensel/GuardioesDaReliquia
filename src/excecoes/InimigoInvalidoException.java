package excecoes;

/**
 * Exceção lançada quando um inimigo recebe dados inválidos.
 */
public class InimigoInvalidoException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção com uma mensagem.
	 *
	 * @param mensagem descrição do erro
	 */
	public InimigoInvalidoException(String mensagem) {
		super(mensagem);
	}

}
