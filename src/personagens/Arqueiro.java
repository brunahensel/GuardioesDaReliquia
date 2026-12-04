package personagens;

import excecoes.AcaoInvalidaException;
import excecoes.PersonagemInvalidoException;

/*Arqueiro ataque alto e defesa média, ganha precisão a cada ataque básico e
 gasta precisão para usar a habilidade especial (dano 1,8 * ataque base).
 */

/**
 * Personagem Arqueiro: acumula precisão atacando e a gasta na habilidade especial (1,8x o ataque base).
 */
public class Arqueiro extends Personagem {

	private static final int ENERGIA_HABILIDADE = 10;

	private int precisaoMaxima;
	private int precisaoAtual;


	/**
	 * Cria o personagem Arqueiro.
	 *
	 * @param nome nome do personagem
	 * @throws PersonagemInvalidoException se o nome ou algum atributo for inválido
	 */
	public Arqueiro(String nome) throws PersonagemInvalidoException {
		super(nome, 100, 22, 10, "Combate à distância, agilidade e precisão! ");

		this.precisaoMaxima = 10;
		this.precisaoAtual = 0;

	}

	// Getters

	/**
	 * Informa o máximo de precisão.
	 *
	 * @return precisão máxima
	 */
	public int getPrecisaoMaxima() {
		return precisaoMaxima;

	}

	/**
	 * Informa o valor atual de precisão.
	 *
	 * @return precisão atual
	 */
	public int getPrecisaoAtual() {
		return precisaoAtual;

	}
	
	/**
	 * Restaura o valor de precisão.
	 *
	 * @param precisaoAtual valor entre zero e o máximo
	 * @throws PersonagemInvalidoException se o valor for inválido
	 */
	public void setPrecisaoAtual(int precisaoAtual) throws PersonagemInvalidoException {
	    if (precisaoAtual < 0 || precisaoAtual > precisaoMaxima) {
	        throw new PersonagemInvalidoException(
	                "A precisão deve estar entre zero e a precisão máxima.");
	    /*Metodo que permite a restauracao da precisao*/
	    
	    }

	    this.precisaoAtual = precisaoAtual;
	}
	

	//Ataque normal (ataque base)

	
	/**
	 * Faz o ataque básico e acumula 2 de precisão.
	 *
	 * @return dano do ataque, antes da defesa do alvo
	 * @throws IllegalStateException se o personagem estiver derrotado
	 */
	@Override
	public int atacar() {
		if (estaDerrotado()) {
			throw new IllegalStateException("Personagem derrotado não pode atacar! ");

		}

		precisaoAtual = precisaoAtual + 2;
		if (precisaoAtual > precisaoMaxima) {
			precisaoAtual = precisaoMaxima;

		}

		return super.atacar();

	}

	//Habilidade especial

	/**
	 * Verifica se há precisão suficiente.
	 *
	 * @return true se a habilidade pode ser usada
	 */
	@Override
	public boolean podeUsarHabilidade() {
		return !estaDerrotado() && precisaoAtual >= ENERGIA_HABILIDADE;
	}

	
	/**
	 * Gasta 10 de precisão e calcula o dano especial.
	 *
	 * @return dano de 1,8x o ataque base
	 * @throws AcaoInvalidaException se estiver derrotado ou sem precisão
	 */
	@Override
	public int habilidadeEspecial() throws AcaoInvalidaException {
		if (estaDerrotado()) {
			throw new AcaoInvalidaException ("Personagem derrotado não pode utilizar habilidades! ");

		}

		if (precisaoAtual < ENERGIA_HABILIDADE) {
			throw new AcaoInvalidaException ("Precisão insuficiente! ");

		}

		precisaoAtual = precisaoAtual - ENERGIA_HABILIDADE;

		return (int) (getAtaqueBase() * 1.8);
	}

	@Override
	public String getNomeRecurso() {
		return "Precisão";
	}

	@Override
	public int getRecursoAtual() {
		return getPrecisaoAtual();
	}

	@Override
	public int getRecursoMaximo() {
		return getPrecisaoMaxima();
	}

	@Override
	public void setRecursoAtual(int valor) throws PersonagemInvalidoException {
		setPrecisaoAtual(valor);
	}

	@Override
	public String getDescricaoHabilidade() {
		return "gasta " + ENERGIA_HABILIDADE + " de precisão e causa 1,8x o ataque base.";
	}
}
