package dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import excecoes.AcaoInvalidaException;
import excecoes.InimigoInvalidoException;
import excecoes.PersistenciaException;
import inimigos.Gruk;
import inimigos.Inimigo;
import inimigos.Malakar;
import inimigos.ODestruidor;
import persistencia.GerenciadorRanking;
import personagens.Personagem;

/**
 * Reúne jogador, inventário, os três inimigos e a pontuação.
 * <p>Regras: os inimigos são enfrentados na ordem Gruk, Malakar e O Destruidor,
 * valendo 100, 150 e 200 pontos. Na vitória, soma-se a vida restante
 * arredondada para baixo em múltiplos de 10.</p>
 */
public class Partida {

	private final Personagem jogador;
	private Inventario inventario;
	private final List<Inimigo> inimigos;

	private int indiceInimigoAtual;
	private int pontuacao;
	private Combate combate;
	private boolean rankingRegistrado;

	/**
	 * Inicia uma partida com três poções.
	 *
	 * @param jogador personagem escolhido
	 * @throws InimigoInvalidoException se um inimigo não puder ser criado
	 * @throws NullPointerException se o jogador for nulo
	 */
	public Partida(Personagem jogador) throws InimigoInvalidoException {

		this.jogador = Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");

		this.inventario = new Inventario();
		this.inimigos = new ArrayList<Inimigo>();

		for (int i = 0; i < 3; i++) {
			inventario.addItem(Item.pocao());
		}

		inimigos.add(new Gruk());
		inimigos.add(new Malakar());
		inimigos.add(new ODestruidor());

		this.indiceInimigoAtual = 0;
		this.pontuacao = 0;

		this.combate = new Combate(jogador, inimigos.get(indiceInimigoAtual), inventario);

		this.rankingRegistrado = false;
	}

	// Gets

	/**
	 * Informa o jogador.
	 *
	 * @return o personagem
	 */
	public Personagem getJogador() {
		return jogador;
	}

	/**
	 * Informa o inventário.
	 *
	 * @return o inventário
	 */
	public Inventario getInventario() {
		return inventario;
	}

	/**
	 * Informa o inimigo atual.
	 *
	 * @return o inimigo, ou null se não houver combate
	 */
	public Inimigo getInimigoAtual() {
		if (combate == null) {
			return null;
		}

		return combate.getInimigo();
	}

	/**
	 * Informa o combate atual.
	 *
	 * @return o combate atual
	 * @throws AcaoInvalidaException se a partida já terminou
	 */
	public Combate getCombate() throws AcaoInvalidaException {
		if (combate == null) {
			throw new AcaoInvalidaException("A partida já terminou.");
		}
		return combate;
	}

	/**
	 * Informa a pontuação.
	 *
	 * @return pontos acumulados
	 */
	public int getPontuacao() {
		return pontuacao;
	}

	/**
	 * Conta os inimigos vencidos.
	 *
	 * @return de zero a três
	 */
	public int getInimigosDerrotados() {
		return indiceInimigoAtual;
	}

	// Verifica o índice do inimigo

	/**
	 * Restaura o progresso de uma partida salva.
	 *
	 * @param indiceInimigo inimigos já derrotados
	 * @param pontuacao pontos acumulados
	 * @throws IllegalArgumentException se o índice ou a pontuação forem inválidos
	 */
	public void restaurarAndamento(int indiceInimigo, int pontuacao) {
		if (indiceInimigo < 0 || indiceInimigo > inimigos.size()) {
			throw new IllegalArgumentException("Índice de inimigo inválido.");
		}
		// impede que a partida seja carregada com pontuação negativa

		if (pontuacao < 0) {
			throw new IllegalArgumentException("A pontuação não pode ser negativa.");
		}

		// atualiza o inimigo atual e a pontuação com os valores que vieram do arquivo
		// salvo
		this.indiceInimigoAtual = indiceInimigo;
		this.pontuacao = pontuacao;

		// recria o combate
		if (indiceInimigoAtual < inimigos.size() && !jogador.estaDerrotado()) {
			combate = new Combate(jogador, inimigos.get(indiceInimigoAtual), inventario);
		} else {
			combate = null;
		}
	}

	// Verifica estado da partida

	/**
	 * Verifica se a partida acabou.
	 *
	 * @return true após vitória ou derrota
	 */
	public boolean partidaFinalizada() {
		return jogador.estaDerrotado() || indiceInimigoAtual >= inimigos.size();
	}

	/**
	 * Verifica se o jogador venceu.
	 *
	 * @return true se derrotou todos os inimigos
	 */
	public boolean partidaVencida() {
		return indiceInimigoAtual >= inimigos.size() && !jogador.estaDerrotado();
	}

	// Calcula pontuação de cada inimigo

	private int calcularPontosInimigo(int indice) {

		if (indice == 0) {
			return 100;
		} else if (indice == 1) {
			return 150;
		} else {
			return 200;
		}
	}

	// Registra o resultado do ranking
	/**
	 * Grava o resultado uma única vez, com a partida encerrada.
	 *
	 * @throws PersistenciaException se a gravação falhar
	 */
	public void registrarRanking() throws PersistenciaException {

		if (!partidaFinalizada() || rankingRegistrado) {
			return;
		}

		GerenciadorRanking gerenciadorRanking = new GerenciadorRanking();

		gerenciadorRanking.registrarPontuacao(jogador.getNome(), jogador.getClass().getSimpleName(), pontuacao);

		rankingRegistrado = true;
	}

	// Verifica se o combate terminou

	/**
	 * Soma os pontos e avança para o próximo inimigo quando o atual cai.
	 *
	 * @return texto do que aconteceu, vazio se o combate continua
	 */
	public String verificarFimCombate() {

		if (jogador.estaDerrotado()) {
			combate = null;
			return "Você foi derrotado! Fim de partida.\n";
		}

		if (combate == null || combate.getInimigo().inimigoVivo()) {
			return "";
		}

		pontuacao += calcularPontosInimigo(indiceInimigoAtual);

		String log = combate.getInimigo().getNome() + " foi derrotado!\n";

		indiceInimigoAtual++;

		if (indiceInimigoAtual < inimigos.size()) {

			combate = new Combate(jogador, inimigos.get(indiceInimigoAtual), inventario);

			log += "Próximo inimigo: " + combate.getInimigo().getNome() + "\n";

		} else {

			pontuacao += (jogador.getVidaAtual() / 10) * 10;

			combate = null;

			log += "Parabéns! Você venceu todos os inimigos!\n";
		}

		return log;

	}

}
