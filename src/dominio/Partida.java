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
 * a partida tem jogador, inventário, os três inimigos e a pontuação
 * regras: os inimigos são enfrentados na ordem Gruk, Malakar e O Destruidor,
 * valendo 100, 150 e 200 pontos. Na vitória, soma a vida restante
 * arredondada para baixo em múltiplos de 10.
 */
public class Partida {

	private final Personagem jogador;
	private Inventario inventario;
	private final List<Inimigo> inimigos;

	private int indiceInimigoAtual;
	private int turnos;
	private boolean intervalo;
	private int pontuacao;
	private Combate combate;
	private boolean rankingRegistrado;

	/**
	 * inicia uma partida com três poções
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
	 * Informa o jogador
	 *
	 * @return o personagem
	 */
	public Personagem getJogador() {
		return jogador;
	}

	/**
	 * Informa o inventário
	 *
	 * @return o inventário
	 */
	public Inventario getInventario() {
		return inventario;
	}



	/**
	 * Informa a pontuação
	 *
	 * @return pontos acumulados
	 */
	public int getPontuacao() {
		return pontuacao;
	}

	/**
	 * Conta os inimigos vencidos
	 *
	 * @return de zero a três
	 */
	public int getInimigosDerrotados() {
		return indiceInimigoAtual;
	}

	//Verifica o índice do inimigo


	//Verifica estado da partida


	/**
	 * Verifica se o jogador venceu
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

	// Verifica se o combate terminou

	/**
	 * Informa o inimigo que está sendo enfrentado
	 *
	 * @return o inimigo, ou null no intervalo e após o fim da partida
	 */
	public Inimigo getInimigoAtual() {
		if (combate == null) {
			return null;
		}
		return combate.getInimigo();
	}

	/**
	 * Informa o combate atual
	 *
	 * @return o combate em andamento
	 * @throws AcaoInvalidaException no intervalo entre encontros ou após o fim
	 */
	public Combate getCombate() throws AcaoInvalidaException {
		if (combate == null) {
			if (partidaFinalizada()) {
				throw new AcaoInvalidaException("A partida já terminou.");
			}
			throw new AcaoInvalidaException("Avance para o próximo encontro antes de agir.");
		}
		return combate;
	}
	
	/**
	 * Informa o inimigo do encontro atual, mesmo que já derrotado
	 *
	 * @return inimigo do encontro atual
	 */
	public Inimigo getUltimoInimigo() {
		return inimigos.get(getEncontro() - 1);
	}

	/**
	 * Informa quantos turnos foram concluídos
	 *
	 * @return turnos concluídos
	 */
	public int getTurnos() {
		return turnos;
	}

	/**
	 * Informa o número do encontro atual
	 *
	 * @return de 1 a 3
	 */
	public int getEncontro() {
		int encontro = indiceInimigoAtual + 1;
		if (intervalo) {
			encontro = indiceInimigoAtual;
		}
		return Math.min(encontro, inimigos.size());
	}

	/**
	 * Verifica se o jogador está entre dois encontros
	 *
	 * @return true enquanto o próximo encontro não for iniciado
	 */
	public boolean emIntervalo() {
		return intervalo;
	}
	
	/**
	 * Ataca o inimigo e conclui o turno
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se a ação não for permitida
	 */
	public String atacar() throws AcaoInvalidaException {
		return concluirTurno(getCombate().atacar());
	}

	/**
	 * Defende e conclui o turno
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se a ação não for permitida
	 */
	public String defender() throws AcaoInvalidaException {
		return concluirTurno(getCombate().defender());
	}

	/**
	 * Usa a habilidade especial e conclui o turno
	 *
	 * @return texto do turno
	 * @throws AcaoInvalidaException se faltar recurso ou a ação não for permitida
	 */
	public String usarHabilidade() throws AcaoInvalidaException {
		return concluirTurno(getCombate().usarHabilidade());
	}

	/**
	 * Usa uma poção. Em combate, consome o turno; no intervalo, não há ataque
	 * do inimigo nem contagem de turno
	 *
	 * @return texto do que aconteceu
	 * @throws AcaoInvalidaException se não houver poção ou a partida terminou
	 */
	public String usarPocao() throws AcaoInvalidaException {
		if (intervalo) {
			int vidaAntes = jogador.getVidaAtual();
			Item pocao = inventario.usarPocao(jogador);
			return jogador.getNome() + " usou " + pocao.getNome() + " e recuperou "
					+ (jogador.getVidaAtual() - vidaAntes) + " de vida.\n";
		}
		return concluirTurno(getCombate().usarPocao());
	}

	private String concluirTurno(String log) {
		turnos++;
		return log + verificarFimCombate();
	}

	/**
	 * Inicia o próximo encontro, encerrando o intervalo
	 *
	 * @return texto com o nome do próximo inimigo
	 * @throws AcaoInvalidaException se não estiver no intervalo
	 */
	public String avancarEncontro() throws AcaoInvalidaException {
		if (!intervalo) {
			throw new AcaoInvalidaException("Não há encontro para avançar agora.");
		}
		intervalo = false;
		combate = new Combate(jogador, inimigos.get(indiceInimigoAtual), inventario);
		return "Encontro " + getEncontro() + ": " + combate.getInimigo().getNome() + "\n";
	}

	/**
	 * Verifica se o combate terminou. Se o inimigo caiu, soma os pontos e abre o
	 * intervalo; no último encontro, soma o bônus de vida.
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
		combate = null;

		if (indiceInimigoAtual < inimigos.size()) {
			intervalo = true;
			log += "Use poções se quiser e avance para o próximo encontro.\n";
		} else {
			pontuacao += (jogador.getVidaAtual() / 10) * 10;
			log += "Parabéns! Você venceu todos os inimigos!\n";
		}
		return log;
	}

	/**
	 * Restaura o progresso de uma partida salva.
	 *
	 * @param derrotados inimigos já derrotados, de zero a dois
	 * @param pontuacao pontos acumulados
	 * @param turnos turnos concluídos
	 * @param intervalo se o jogador estava entre dois encontros
	 * @throws IllegalArgumentException se os valores forem incompatíveis
	 */
	public void restaurarAndamento(int derrotados, int pontuacao, int turnos, boolean intervalo) {
		if (derrotados < 0 || derrotados >= inimigos.size()) {
			throw new IllegalArgumentException("Quantidade de inimigos derrotados inválida.");
		}
		int esperado = 0;
		for (int i = 0; i < derrotados; i++) {
			esperado += calcularPontosInimigo(i);
		}
		if (pontuacao != esperado) {
			throw new IllegalArgumentException("A pontuação não corresponde ao progresso.");
		}
		if (turnos < 0 || (intervalo && derrotados == 0)) {
			throw new IllegalArgumentException("Turno ou intervalo inválido.");
		}

		this.indiceInimigoAtual = derrotados;
		this.pontuacao = pontuacao;
		this.turnos = turnos;
		this.intervalo = intervalo;
		if (intervalo) {
			this.combate = null;
		} else {
			this.combate = new Combate(jogador, inimigos.get(derrotados), inventario);
		}
	}

	/**
	 * Verifica se a partida acabou.
	 *
	 * @return true após vitória ou derrota
	 */
	public boolean partidaFinalizada() {
		return jogador.estaDerrotado() || indiceInimigoAtual >= inimigos.size();
	}

	/**
	 * Grava o resultado no ranking uma única vez, com a partida encerrada.
	 *
	 * @param ranking onde gravar
	 * @throws PersistenciaException se a gravação falhar
	 */
	public void registrarRanking(GerenciadorRanking ranking) throws PersistenciaException {
		if (!partidaFinalizada() || rankingRegistrado) {
			return;
		}
		String resultado = "Derrota";
		if (partidaVencida()) {
			resultado = "Vitória";
		}
		ranking.registrarPontuacao(jogador.getNome(), jogador.getClass().getSimpleName(),
				pontuacao, resultado, turnos);
		rankingRegistrado = true;
	}
}