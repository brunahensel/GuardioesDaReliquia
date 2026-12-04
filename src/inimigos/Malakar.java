package inimigos;

import excecoes.InimigoInvalidoException;

/**
 * Segundo inimigo: usa a Explosão Arcana uma vez, abaixo de metade da vida.
 */
public class Malakar extends Inimigo {
	
	private boolean especialUsado;

	/**
	 * Cria o Malakar.
	 *
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public Malakar() throws InimigoInvalidoException {
		super(120, 18, 10, "Explosão Arcana", 120, "Malakar");
		this.especialUsado = false;
	}

	//gets

	
	// Retorna se o Malakar já utilizou sua habilidade especial 
	
	/**
	 * Informa se o especial já foi usado.
	 *
	 * @return true se já usou
	 */
	@Override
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

	@Override
	public void restaurarEstado(int carga, boolean especialUsado) throws InimigoInvalidoException {
		if (carga != 0) {
			throw new InimigoInvalidoException("O Malakar não acumula carga.");
		}
		setEspecialUsado(especialUsado);
	}
}
