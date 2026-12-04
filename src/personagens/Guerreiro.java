package personagens;

import excecoes.AcaoInvalidaException;
import excecoes.PersonagemInvalidoException;

/*Ganha energia a cada ataque basico e gasta
 * energia para usar a habilidade especial (dano 1,5 * ataque base)*/

/**
 * Personagem Guerreiro: acumula energia atacando e a gasta na habilidade especial (1,5x o ataque base).
 */
public class Guerreiro extends Personagem {

	private static final int ENERGIA_HABILIDADE = 10;
	private int energiaMaxima;
	private int energiaAtual;

	
	/**
	 * Cria o personagem Guerreiro.
	 *
	 * @param nome nome do personagem
	 * @throws PersonagemInvalidoException se o nome ou algum atributo for inválido
	 */
	public Guerreiro(String nome) throws PersonagemInvalidoException {
		super(nome, 100, 18, 15, "Combate corpo a corpo, força e resistência! ");

		this.energiaMaxima = 10;
		this.energiaAtual = 0;

	}


	/**
	 * Informa o máximo de energia.
	 *
	 * @return energia máxima
	 */
	public int getEnergiaMaxima() {
		return energiaMaxima;

	}

	/**
	 * Informa o valor atual de energia.
	 *
	 * @return energia atual
	 */
	public int getEnergiaAtual() {
		return energiaAtual;
		
		

	}
	
	/**
	 * Restaura o valor de energia.
	 *
	 * @param energiaAtual valor entre zero e o máximo
	 * @throws PersonagemInvalidoException se o valor for inválido
	 */
	public void setEnergiaAtual(int energiaAtual) throws PersonagemInvalidoException {
	    if (energiaAtual < 0 || energiaAtual > energiaMaxima) {
	        throw new PersonagemInvalidoException(
	                "A energia deve estar entre zero e a energia máxima.");
	    }

	    this.energiaAtual = energiaAtual;
	    
	}

	/**
	 * Faz o ataque básico e acumula 2 de energia.
	 *
	 * @return dano do ataque, antes da defesa do alvo
	 * @throws IllegalStateException se o personagem estiver derrotado
	 */
	@Override
	public int atacar() {
		if (estaDerrotado()) {
			throw new IllegalStateException("Personagem derrotado não pode atacar!");

		}

		energiaAtual = energiaAtual + 2;

		if (energiaAtual > energiaMaxima) {
			energiaAtual = energiaMaxima;

		}

		return super.atacar();

	}

	/**
	 * Verifica se há energia suficiente.
	 *
	 * @return true se a habilidade pode ser usada
	 */
	@Override
	public boolean podeUsarHabilidade() {
		return !estaDerrotado() && energiaAtual >= ENERGIA_HABILIDADE;
	}

	/**
	 * Gasta 10 de energia e calcula o dano especial.
	 *
	 * @return dano de 1,5x o ataque base
	 * @throws AcaoInvalidaException se estiver derrotado ou sem energia
	 */
	@Override
	public int habilidadeEspecial() throws AcaoInvalidaException {
		if (estaDerrotado()) {
			throw new AcaoInvalidaException (
					"Personagem derrotado não pode utilizar habilidades!");
		}

		if (energiaAtual < ENERGIA_HABILIDADE) {
			throw new AcaoInvalidaException("Energia insuficiente!");
		}

		energiaAtual = energiaAtual - ENERGIA_HABILIDADE;

		return (int) (getAtaqueBase() * 1.5);
	}

	@Override
	public String getNomeRecurso() {
		return "Energia";
	}

	@Override
	public int getRecursoAtual() {
		return getEnergiaAtual();
	}

	@Override
	public int getRecursoMaximo() {
		return getEnergiaMaxima();
	}

	@Override
	public void setRecursoAtual(int valor) throws PersonagemInvalidoException {
		setEnergiaAtual(valor);
	}

	@Override
	public String getDescricaoHabilidade() {
		return "gasta " + ENERGIA_HABILIDADE + " de energia e causa 1,5x o ataque base.";
	}
}
