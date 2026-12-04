package dominio;

import java.util.Objects;

import excecoes.AcaoInvalidaException;
import inimigos.Inimigo;
import personagens.Personagem;

/**
 * Controla os turnos entre o jogador e um inimigo.
 * <p>Regras: o dano é o ataque menos a defesa do alvo, nunca negativo. Cada ação
 * válida do jogador é seguida pela ação do inimigo, se ele ainda estiver vivo.</p>
 */
public class Combate {

	private final Personagem jogador;
	private final Inimigo inimigo;
	private final Inventario inventario;
	
	/**
	 * Cria o combate.
	 *
	 * @param jogador personagem do jogador
	 * @param inimigo adversário
	 * @param inventario poções disponíveis
	 * @throws NullPointerException se algum argumento for nulo
	 */
	public Combate(Personagem jogador, Inimigo inimigo, Inventario inventario) {
		this.jogador = Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
		this.inimigo = Objects.requireNonNull(inimigo, "O inimigo não pode ser nulo.");
		this.inventario = Objects.requireNonNull(inventario, "O inventário não pode ser nulo.");
	}
	
	//inimigo desse encontro
	/**
	 * Informa o adversário deste combate.
	 *
	 * @return o inimigo
	 */
	public Inimigo getInimigo() {
		return inimigo;
	}

	/**
	 * Ataque básico do jogador seguido do turno do inimigo.
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se o combate já terminou
	 */
	public String atacar() throws AcaoInvalidaException {
		validarCombate();
		int dano = Math.max(0, jogador.atacar() - inimigo.getDefesa());
		inimigo.receberDano(dano);
		String log = jogador.getNome() + " atacou " + inimigo.getNome() + " e causou " + dano + " de dano.\n";
		log += executarTurnoInimigo();
		return log;
	}
	
	/**
	 * Coloca o jogador em defesa e executa o turno do inimigo.
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se o combate já terminou
	 */
	public String defender() throws AcaoInvalidaException {
		validarCombate();
		jogador.defender();
		String log = jogador.getNome() + " assumiu postura de defesa.\n";
		log += executarTurnoInimigo();
		return log;
	}
	
	/**
	 * Usa a habilidade especial e executa o turno do inimigo.
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se faltar recurso ou o combate já terminou
	 */
	public String usarHabilidade() throws AcaoInvalidaException {
		validarCombate();
		if (!jogador.podeUsarHabilidade()) {
			throw new AcaoInvalidaException("Recurso insuficiente para usar a habilidade especial.");
		}
		int dano = Math.max(0, jogador.habilidadeEspecial() - inimigo.getDefesa());
		inimigo.receberDano(dano);
		String log = jogador.getNome() + " usou a habilidade especial em "
				+ inimigo.getNome() + " e causou " + dano + " de dano.\n";
		log += executarTurnoInimigo();
		return log;
	}
	
	/**
	 * Usa uma poção e executa o turno do inimigo.
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se não houver poção ou o combate já terminou
	 */
	public String usarPocao() throws AcaoInvalidaException {
		validarCombate();
		int vidaAntes = jogador.getVidaAtual();
		Item pocao = inventario.usarPocao(jogador);
		int curado = jogador.getVidaAtual() - vidaAntes;
		String log = jogador.getNome() + " usou " + pocao.getNome() + " e recuperou " + curado + " de vida.\n";
		log += executarTurnoInimigo();
		return log;
	}

	private void validarCombate() throws AcaoInvalidaException {
		if(jogador.estaDerrotado()) {
			throw new AcaoInvalidaException("Você foi derrotado! Não pode agir.");
		}
		if(!inimigo.inimigoVivo()) {
			throw new AcaoInvalidaException("O inimigo já foi derrotado.");
		}
	}

	private String executarTurnoInimigo() {
		    if (!inimigo.inimigoVivo()) {
		        return "";
		    }   
		boolean especial = inimigo.deveUsarEspecial();
		int dano;
		if (especial) {
			dano = inimigo.habilidadeEspecial(0);
		} else {
			dano = inimigo.getAtaqueBase();
		}
		int vidaAntes = jogador.getVidaAtual();
		jogador.receberDano(dano);
		int danoSofrido = vidaAntes - jogador.getVidaAtual();
		String log;
		if(especial) {
			log = inimigo.getNome() + " usou " + inimigo.getEspecialidade() + " e causou " + danoSofrido
					+ " de dano em " + jogador.getNome() + ".\n";
		} else {
			log = inimigo.getNome() + " atacou e causou " + danoSofrido + " de dano em " 
					+ jogador.getNome() + ".\n";
	}
		inimigo.aposAcao(especial);
		return log;
	}
}
