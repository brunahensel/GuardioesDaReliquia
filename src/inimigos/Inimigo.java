package inimigos;

import excecoes.InimigoInvalidoException;

/**
 * Base dos inimigos do jogo.
 */
public abstract class Inimigo {
	
	/** Vida máxima. */
	protected int vidaMaxima;
	/** Dano do ataque comum. */
	protected int ataqueBase;
	/** Defesa. */
	protected int defesa;
	/** Nome da habilidade especial. */
	protected String especialidade;
	private final String nome; //sem setter
	/** Vida atual. */
	protected int vidaAtual;

	/**
	 * Cria um inimigo.
	 *
	 * @param vidaMaxima vida máxima
	 * @param ataqueBase ataque
	 * @param defesa defesa
	 * @param especialidade nome da habilidade
	 * @param vidaAtual vida inicial
	 * @param nome nome
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public Inimigo(int vidaMaxima, int ataqueBase, int defesa, String especialidade, int vidaAtual, String nome) throws InimigoInvalidoException {
		this.nome = nome;
		setVidaMaxima(vidaMaxima);
		setAtaqueBase(ataqueBase);
		setDefesa(defesa);
		setEspecialidade(especialidade);
		setVidaAtual(vidaAtual);
		
	}

	//gets
	/**
	 * Informa o nome.
	 *
	 * @return nome
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Informa a vida máxima.
	 *
	 * @return vida máxima
	 */
	public int getVidaMaxima() {
		return vidaMaxima;
	}

	/**
	 * Informa a vida atual.
	 *
	 * @return vida atual
	 */
	public int getVidaAtual() {
		return vidaAtual;
	}

	/**
	 * Informa o ataque.
	 *
	 * @return ataque base
	 */
	public int getAtaqueBase() {
		return ataqueBase;
	}

	/**
	 * Informa a defesa.
	 *
	 * @return defesa
	 */
	public int getDefesa() {
		return defesa;
	}

	/**
	 * Informa a habilidade.
	 *
	 * @return nome da habilidade especial
	 */
	public String getEspecialidade() {
		return especialidade;
	}

	//sets
	/**
	 * Altera a vida máxima.
	 *
	 * @param vidaMaxima valor maior que zero
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public void setVidaMaxima(int vidaMaxima) throws InimigoInvalidoException {
		if (vidaMaxima <= 0) {
			throw new InimigoInvalidoException("A vida máxima deve ser maior que zero.");
		}
		this.vidaMaxima = vidaMaxima;
		if (vidaAtual > vidaMaxima) {
			vidaAtual = vidaMaxima;
		}
	}

	/**
	 * Altera a vida atual.
	 *
	 * @param vidaAtual entre zero e a máxima
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public void setVidaAtual(int vidaAtual) throws InimigoInvalidoException {
		if (vidaAtual < 0 || vidaAtual > vidaMaxima) {
			throw new InimigoInvalidoException("A vida atual deve estar entre 0 e a vida máxima.");
		}
		this.vidaAtual = vidaAtual;
	}

	/**
	 * Altera o ataque.
	 *
	 * @param ataqueBase valor não negativo
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public void setAtaqueBase(int ataqueBase) throws InimigoInvalidoException {
		if (ataqueBase < 0) {
			throw new InimigoInvalidoException("O ataque base não pode ser negativo.");
		}
		this.ataqueBase = ataqueBase;
	}

	/**
	 * Altera a defesa.
	 *
	 * @param defesa valor não negativo
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public void setDefesa(int defesa) throws InimigoInvalidoException {
		if (defesa < 0) {
			throw new InimigoInvalidoException("A defesa não pode ser negativa.");
		}
		this.defesa = defesa;
	}

	/**
	 * Altera a habilidade.
	 *
	 * @param especialidade texto não vazio
	 * @throws InimigoInvalidoException se algum atributo for inválido
	 */
	public void setEspecialidade(String especialidade) throws InimigoInvalidoException {
		if (especialidade == null || especialidade.trim().isEmpty()) {
			throw new InimigoInvalidoException("A especialidade não pode ser vazia.");
		}
		this.especialidade = especialidade;
	}
	
	//metodos
	//Math.max devolve o maior numero, proibindo de ficar abaixo de zero
	/**
	 * Calcula o dobro do ataque menos a defesa informada.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano, nunca negativo
	 */
	public int calcularDanoEspecial(int defesaAdversario) {
		return Math.max(0, ataqueBase * 2 - defesaAdversario);
	}
	
	/**
	 * Reduz a vida.
	 *
	 * @param dano dano já descontado da defesa
	 */
	public void receberDano(int dano) {
		vidaAtual = Math.max(0, vidaAtual - dano); 
	}
	
	/**
	 * Verifica se está vivo.
	 *
	 * @return true se a vida for maior que zero
	 */
	public boolean inimigoVivo() {
		return vidaAtual > 0;
	}
	
	/**
	 * Calcula o ataque menos a defesa informada.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano, nunca negativo
	 */
	public int calcularDano(int defesaAdversario) {
		return Math.max(0, ataqueBase - defesaAdversario);
	}
	
	/**
	 * Calcula o dano da habilidade especial.
	 *
	 * @param defesaAdversario defesa do alvo
	 * @return dano
	 */
	public abstract int habilidadeEspecial(int defesaAdversario);
	
	/**
	 * Descreve o inimigo.
	 *
	 * @return atributos em texto
	 */
	@Override
	public String toString() {
		return nome + " | Vida: " + vidaAtual + "/" + vidaMaxima
				+ " | Ataque: " + ataqueBase + " | Defesa: " + defesa
				+ " | Habilidade: " + especialidade;
	}
	
	/**
	 * Decide se este turno usa a habilidade especial.
	 *
	 * @return true para usar o especial
	 */
	public abstract boolean deveUsarEspecial();
	/**
	 * Atualiza o estado depois do turno.
	 *
	 * @param usouEspecial se o especial foi usado
	 */
	public void aposAcao(boolean usouEspecial) {
	}

	/**
	 * Informa a carga acumulada para o especial.
	 *
	 * @return carga atual; zero para inimigos que não acumulam
	 */
	public int getCarga() {
		return 0;
	}

	/**
	 * Informa se o especial de uso único já foi gasto.
	 *
	 * @return true se já foi usado
	 */
	public boolean isEspecialUsado() {
		return false;
	}

	/**
	 * Restaura o estado interno de uma partida salva.
	 *
	 * @param carga carga acumulada
	 * @param especialUsado se o especial de uso único já foi gasto
	 * @throws InimigoInvalidoException se o estado não for possível para este inimigo
	 */
	public void restaurarEstado(int carga, boolean especialUsado) throws InimigoInvalidoException {
		if (carga != 0 || especialUsado) {
			throw new InimigoInvalidoException("Estado inválido para " + nome + ".");
		}
	}
}
