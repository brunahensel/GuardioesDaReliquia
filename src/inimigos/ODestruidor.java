package inimigos;

import excecoes.InimigoInvalidoException;

/**
 * Último inimigo: carrega força e usa o Escudo das Trevas quando ela está cheia.
 */
public class ODestruidor extends Inimigo {
	
	private int forcaMax;
	private int forcaAtual;

	/**
	 * Cria O Destruidor.
	 *
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public ODestruidor() throws InimigoInvalidoException {
		super(140, 20, 11, "Escudo das Trevas", 140, "O Destruidor");
		this.forcaMax = 10;
		this.forcaAtual = 0;
	}

	//gets
	/**
	 * Informa o máximo de força.
	 *
	 * @return força máxima
	 */
	public int getForcaMax() {
		return forcaMax;
	}

	/**
	 * Informa o valor atual de força.
	 *
	 * @return força atual
	 */
	public int getForcaAtual() {
		return forcaAtual;
	}
	
	//sets
	/**
	 * Altera o máximo de força.
	 *
	 * @param forcaMax novo máximo, maior que zero
	 * @throws InimigoInvalidoException se o valor for inválido
	 */
	public void setForcaMax(int forcaMax) throws InimigoInvalidoException {
		if (forcaMax <= 0) {
			throw new InimigoInvalidoException("A força máxima deve ser maior que zero.");
		}
		this.forcaMax = forcaMax;
		if (forcaAtual > forcaMax) {
			forcaAtual = forcaMax;
		}
	}

	/**
	 * Altera o valor atual de força.
	 *
	 * @param forcaAtual valor entre zero e o máximo
	 * @throws InimigoInvalidoException se o valor for inválido
	 */
	public void setForcaAtual(int forcaAtual) throws InimigoInvalidoException {
		if (forcaAtual < 0 || forcaAtual > forcaMax) {
			throw new InimigoInvalidoException("A força atual deve estar entre 0 e a força máxima.");
		}
		this.forcaAtual = forcaAtual;
	}
	
	/**
	 * Verifica se a força está cheia.
	 *
	 * @return true se estiver no máximo
	 */
	public boolean podeUsarHabilidade() {
		return forcaAtual == forcaMax;
	}

	/**
	 * Calcula o dano especial e zera a força.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano
	 */
	@Override
	public int habilidadeEspecial(int defesaAdversario) {
		int dano = calcularDanoEspecial(defesaAdversario);
		forcaAtual = 0; // gasta a força ao usar o especial
		return dano;
	}

	//Math.min usado para impedir de passar da força máxima
	/**
	 * Acumula força até o máximo.
	 *
	 * @param quantidade força ganha
	 */
	public void ganharForca(int quantidade) {
		forcaAtual = Math.min(forcaMax, forcaAtual + quantidade);
	}
	
	
	/**
	 * Descreve O Destruidor.
	 *
	 * @return atributos e força
	 */
	@Override
	public String toString() {
		return super.toString() + " | Força: " + forcaAtual + "/" + forcaMax;
	}
	
	/**
	 * Usa o especial com a força cheia.
	 *
	 * @return true se a força estiver no máximo
	 */
	@Override
	public boolean deveUsarEspecial() {
		return podeUsarHabilidade();
	}
	
	/**
	 * Ganha 3 de força.
	 *
	 * @param usouEspecial se o especial foi usado
	 */
	@Override
	public void aposAcao(boolean usouEspecial) {
	    ganharForca(3);
	}

	@Override
	public int getCarga() {
		return forcaAtual;
	}

	@Override
	public void restaurarEstado(int carga, boolean especialUsado) throws InimigoInvalidoException {
		if (especialUsado) {
			throw new InimigoInvalidoException("Este inimigo não tem especial de uso único.");
		}
		setForcaAtual(carga);
	}
}
