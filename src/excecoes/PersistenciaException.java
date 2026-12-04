package excecoes;

/**
 * Exceção lançada quando falha a leitura ou gravação de dados.
 */
public class PersistenciaException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção com uma mensagem.
	 *
	 * @param mensagem descrição do erro
	 */
	public PersistenciaException(String mensagem) {
		super(mensagem);
	}

}
