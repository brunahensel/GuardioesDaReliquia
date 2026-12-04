package personagens;

import excecoes.AcaoInvalidaException;
import excecoes.PersonagemInvalidoException;

/*
  Mago o maior ataque, pouca vida e defesa, gaanha mana a cada ataque
  básico e gasta mana para usar a habilidade especial (dano 2 * ataque base).
 */ 

/**
 * Personagem Mago: acumula mana atacando e a gasta na habilidade especial (2x o ataque base).
 */
public class Mago extends Personagem {

	private static final int MANA_HABILIDADE = 10;

	private int manaMaxima;
	private int manaAtual;

	/**
	 * Cria o personagem Mago.
	 *
	 * @param nome nome do personagem
	 * @throws PersonagemInvalidoException se o nome ou algum atributo for inválido
	 */
	public Mago(String nome) throws PersonagemInvalidoException {
		super(nome, 100, 25, 8, "Magia, inteligência e ataques elementais! ");

		this.manaMaxima = 10;
		this.manaAtual = 0;

	}

	//Getters

	/**
	 * Informa o máximo de mana.
	 *
	 * @return mana máxima
	 */
	public int getManaMaxima() {
		return manaMaxima;

	}

	/**
	 * Informa o valor atual de mana.
	 *
	 * @return mana atual
	 */
	public int getManaAtual() {
		return manaAtual;

	}
	
	/**
	 * Restaura o valor de mana.
	 *
	 * @param manaAtual valor entre zero e o máximo
	 * @throws PersonagemInvalidoException se o valor for inválido
	 */
	public void setManaAtual(int manaAtual) throws PersonagemInvalidoException {
	    if (manaAtual < 0 || manaAtual > manaMaxima) {
	        throw new PersonagemInvalidoException(
	                "A mana deve estar entre zero e a mana máxima.");
	    }

	    this.manaAtual = manaAtual;
	}
	

	// Ataque normal(ataque base):

	/**
	 * Faz o ataque básico e acumula 2 de mana.
	 *
	 * @return dano do ataque, antes da defesa do alvo
	 * @throws IllegalStateException se o personagem estiver derrotado
	 */
	@Override
	public int atacar() {
		if (estaDerrotado()) {
			throw new IllegalStateException("Personagem derrotado não pode atacar! ");

		}

		manaAtual = manaAtual + 2;

		if (manaAtual > manaMaxima) {
			manaAtual = manaMaxima;

		}

		return super.atacar();

	}

	//habilidade especial

	/**
	 * Verifica se há mana suficiente.
	 *
	 * @return true se a habilidade pode ser usada
	 */
	@Override
	public boolean podeUsarHabilidade() {
		return !estaDerrotado() && manaAtual >= MANA_HABILIDADE;
	}


	/**
	 * Gasta 10 de mana e calcula o dano especial.
	 *
	 * @return dano de 2x o ataque base
	 * @throws AcaoInvalidaException se estiver derrotado ou sem mana
	 */
	@Override
	public int habilidadeEspecial() throws AcaoInvalidaException {
		if (estaDerrotado()) {
			throw new AcaoInvalidaException ("Personagem derrotado não pode utilizar habilidades! ");

		}

		if (manaAtual < MANA_HABILIDADE) {
			throw new AcaoInvalidaException ("Mana insuficiente! ");

		}

		manaAtual = manaAtual - MANA_HABILIDADE;

		return (int) (getAtaqueBase() * 2.0);

	}

	@Override
	public String getNomeRecurso() {
		return "Mana";
	}

	@Override
	public int getRecursoAtual() {
		return getManaAtual();
	}

	@Override
	public int getRecursoMaximo() {
		return getManaMaxima();
	}

	@Override
	public void setRecursoAtual(int valor) throws PersonagemInvalidoException {
		setManaAtual(valor);
	}

	@Override
	public String getDescricaoHabilidade() {
		return "gasta " + MANA_HABILIDADE + " de mana e causa 2x o ataque base.";
	}
}
