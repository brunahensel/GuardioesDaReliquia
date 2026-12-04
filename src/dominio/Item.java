package dominio;

import excecoes.ItemInvalidoException;

/**
 * Item de cura.
 */
public class Item {
	
	//nomes padroes
	/**
	 * Nome da poção padrão.
	 */
	public static final String nomePocao = "Poção de Cura";
	/**
	 * Cura da poção padrão.
	 */
	public static final int curaPocao = 100;
	
	private final String nome;
	private final int cura;
	
	/**
	 * Cria um item.
	 *
	 * @param nome nome não vazio
	 * @param cura vida recuperada, não negativa
	 * @throws ItemInvalidoException se algum valor for inválido
	 */
	public Item(String nome, int cura) throws ItemInvalidoException {
				if (nome == null || nome.isEmpty()) {
					throw new ItemInvalidoException("O nome do item não pode ser vazio.");
				}
				if (cura < 0) {
					throw new ItemInvalidoException("A cura não pode ser negativa.");
				}
				this.nome = nome;
				this.cura = cura;
	}
	
	//pra nao precisar instanciar uma poção nova toda vez:
	/**
	 * Cria uma poção padrão.
	 *
	 * @return nova poção
	 * @throws IllegalStateException se a poção padrão for inválida
	 */
	public static Item pocao() {
		try {
			return new Item(nomePocao, curaPocao);
		} catch (ItemInvalidoException e) {
			throw new IllegalStateException("Poções inválidas.", e);
		}
	}

	//gets 
	/**
	 * Informa o nome.
	 *
	 * @return nome do item
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Informa a cura.
	 *
	 * @return vida recuperada
	 */
	public int getCura() {
		return cura;
	}

	/**
	 * Descreve o item.
	 *
	 * @return nome e cura
	 */
	@Override
	public String toString() {
		return nome + " (+" + cura + " de vida)";
	}
}


