package excecoes;

/**
 * Exceção lançada quando um item recebe dados inválidos.
 */
public class ItemInvalidoException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3L;

	/**
	 * Cria a exceção com uma mensagem.
	 *
	 * @param mensagem descrição do erro
	 */
	public ItemInvalidoException(String mensagem) {
		super(mensagem);
	}

}
