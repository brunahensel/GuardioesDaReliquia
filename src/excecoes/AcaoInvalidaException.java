package excecoes;

/**
 * Exceção lançada quando uma ação não é permitida.
 */
public class AcaoInvalidaException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4L;

	/**
	 * Cria a exceção com uma mensagem.
	 *
	 * @param mensagem descrição do erro
	 */
	public AcaoInvalidaException(String mensagem) {
		super(mensagem);
	}

}
