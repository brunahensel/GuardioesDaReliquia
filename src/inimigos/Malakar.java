package inimigos;

import excecoes.InimigoInvalidoException;

/**
 * Segundo inimigo: usa a Explosão Arcana uma vez, abaixo de metade da vida.
 */
public class Malakar extends Inimigo {
	
	private int defesaMax;
	private int defesaAtual;
	private boolean especialUsado;

	/**
	 * Cria o Malakar.
	 *
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public Malakar() throws InimigoInvalidoException {
		super(140, 20, 14, "Explosão Arcana", 140, "Malakar");
		this.setDefesaMax(18);
		this.setDefesaAtual(0);
		this.especialUsado = false;
	}

	//gets
	/**
	 * Informa o máximo de defesa extra.
	 *
	 * @return defesa máxima
	 */
	public int getDefesaMax() {
		return defesaMax;
	}

	/**
	 * Informa o valor atual de defesa extra.
	 *
	 * @return defesa extra atual
	 */
	public int getDefesaAtual() {
		return defesaAtual;
	}
	
	// Retorna se o Malakar já utilizou sua habilidade especial 
	
	/**
	 * Informa se o especial já foi usado.
	 *
	 * @return true se já usou
	 */
	public boolean isEspecialUsado() {
	    return especialUsado;
	}

	//Atualiza o estado de utilização de habilidade especial 
	// para o especialUsado e fala se a habilidade já foi utilizada 
	
	/**
	 * Restaura o uso do especial.
	 *
	 * @param especialUsado se já usou
	 */
	public void setEspecialUsado(boolean especialUsado) {
	    this.especialUsado = especialUsado;
	}
	
	//sets
	/**
	 * Altera o máximo de defesa extra.
	 *
	 * @param defesaMax novo máximo, maior que zero
	 * @throws InimigoInvalidoException se o valor for inválido
	 */
	public void setDefesaMax(int defesaMax) throws InimigoInvalidoException {
		if (defesaMax <= 0) {
			throw new InimigoInvalidoException("A defesa máxima deve ser maior que zero.");
		}
		this.defesaMax = defesaMax;
		if (defesaAtual > defesaMax) {
			defesaAtual = defesaMax;
		}
	}

	/**
	 * Altera o valor atual de defesa extra.
	 *
	 * @param defesaAtual valor entre zero e o máximo
	 * @throws InimigoInvalidoException se o valor for inválido
	 */
	public void setDefesaAtual(int defesaAtual) throws InimigoInvalidoException {
		if (defesaAtual < 0 || defesaAtual > defesaMax) {
			throw new InimigoInvalidoException("A defesa atual deve estar entre 0 e a defesa máxima.");
		}
		this.defesaAtual = defesaAtual;
	}

	/**
	 * Calcula o dano da Explosão Arcana.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano
	 */
	@Override
	public int habilidadeEspecial(int defesaAdversario) {
		return calcularDanoEspecial(defesaAdversario);
	}

	/**
	 * Descreve o Malakar.
	 *
	 * @return atributos e defesa atual
	 */
	@Override
	public String toString() {
		return super.toString() + " | Defesa atual: " + defesaAtual + "/" + defesaMax;
	}
	
	/**
	 * Autoriza o especial uma vez e já o marca como usado.
	 *
	 * @return true na primeira vez abaixo de metade da vida
	 */
	@Override
	public boolean deveUsarEspecial() {
	    if (vidaAtual < vidaMaxima / 2 && !especialUsado) {
	        especialUsado = true;
	        return true;
	    }
	    return false;
	}
}
