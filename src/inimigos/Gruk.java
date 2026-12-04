package inimigos;

import excecoes.InimigoInvalidoException;


/**
 * Primeiro inimigo: carrega força a cada turno e usa o Golpe Brutal quando ela está cheia.
 */
public class Gruk extends Inimigo {
	
	private int forcaMax;
	private int forcaAtual;


	/**
	 * Cria o Gruk.
	 *
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public Gruk() throws InimigoInvalidoException {
		super(80, 16, 5, "Golpe Brutal", 80, "Gruk");
		this.forcaMax = 10;
		this.forcaAtual = 0; //força inicial, altera conforme os ataques.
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
	public void setForcaAtual (int forcaAtual) throws InimigoInvalidoException {
		if (forcaAtual < 0 || forcaAtual > forcaMax) {
			throw new InimigoInvalidoException("A força atual deve estar entre 0 e a força máxima.");
		}
		this.forcaAtual = forcaAtual;
	}

	/**
	 * Calcula o dano do Golpe Brutal.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano
	 */
	@Override
	public int habilidadeEspecial(int defesaAdversario) {
		return calcularDanoEspecial(defesaAdversario);
	}
	
	/**
	 * Acumula força até o máximo.
	 *
	 * @param quantidade força ganha
	 */
	public void ganharForca(int quantidade) {
		forcaAtual = Math.min(forcaMax, forcaAtual + quantidade); 
	}
	
	/**
	 * Usa o especial com a força cheia.
	 *
	 * @return true se a força estiver no máximo
	 */
	@Override
	public boolean deveUsarEspecial() {
		return forcaAtual == forcaMax;
	}

	
	/**
	 * Zera a força se estiver no máximo.
	 */
	public void zerarForca() {
		if (forcaAtual == forcaMax) {
			forcaAtual = 0; 
		}
	}
	
	/**
	 * Gasta a força, se usada, e ganha 2.
	 *
	 * @param usouEspecial se o especial foi usado
	 */
	public void aposAcao(boolean usouEspecial) {
		if (usouEspecial) {
			zerarForca();
		} 
			ganharForca(2);
	}
	
	/**
	 * Descreve o Gruk.
	 *
	 * @return atributos e força
	 */
	@Override
	public String toString() {
		return super.toString() + " | Força: " + forcaAtual + "/" + forcaMax;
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
