package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dominio.Inventario;
import dominio.Item;
import dominio.Partida;
import excecoes.InimigoInvalidoException;
import excecoes.ItemInvalidoException;
import excecoes.PersistenciaException;
import excecoes.PersonagemInvalidoException;
import inimigos.Inimigo;
import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;
import personagens.Personagem;

/**
 * Salva e carrega partidas.
 * <p>
 * Formato: a primeira linha é {@code GUARDIOES_PARTIDA;1}; as demais são pares
 * {@code chave=valor}. O arquivo só é aceito se estiver completo e coerente.
 */
public class GerenciadorPartida {

	/** Identificação e versão do formato do arquivo. */
	public static final String CABECALHO = "GUARDIOES_PARTIDA;1";

	private final GerenciadorArquivos arquivos = new GerenciadorArquivos();

	/**
	 * Cria o gerenciador.
	 */
	public GerenciadorPartida() {
	}

	/**
	 * Salva uma partida em andamento.
	 *
	 * @param partida partida atual
	 * @param arquivo destino
	 * @throws PersistenciaException se a partida terminou ou a gravação falhar
	 */
	public void salvarPartida(Partida partida, File arquivo) throws PersistenciaException {
		if (partida == null || partida.partidaFinalizada()) {
			throw new PersistenciaException("Não há partida em andamento para salvar.");
		}
		validarArquivo(arquivo);

		Personagem jogador = partida.getJogador();
		List<String> linhas = new ArrayList<String>();

		linhas.add(CABECALHO);
		linhas.add("classe=" + jogador.getClass().getSimpleName());
		linhas.add("nome=" + jogador.getNome());
		linhas.add("vidaMaxima=" + jogador.getVidaMaxima());
		linhas.add("ataque=" + jogador.getAtaqueBase());
		linhas.add("defesa=" + jogador.getDefesa());
		linhas.add("vida=" + jogador.getVidaAtual());
		linhas.add("defendendo=" + jogador.isDefendendo());
		linhas.add("recurso=" + jogador.getRecursoAtual());
		linhas.add("derrotados=" + partida.getInimigosDerrotados());
		linhas.add("pontuacao=" + partida.getPontuacao());
		linhas.add("turnos=" + partida.getTurnos());
		linhas.add("intervalo=" + partida.emIntervalo());

		Inventario inventario = partida.getInventario();
		linhas.add("itens=" + inventario.quantidadeItens());

		for (int i = 0; i < inventario.quantidadeItens(); i++) {
			Item item = inventario.getItem(i);
			linhas.add("item" + i + "=" + item.getNome() + ";" + item.getCura());
		}

		Inimigo inimigo = partida.getInimigoAtual();

		if (inimigo != null) {
			linhas.add("inimigo=" + inimigo.getClass().getSimpleName());
			linhas.add("inimigoVida=" + inimigo.getVidaAtual());
			linhas.add("inimigoCarga=" + inimigo.getCarga());
			linhas.add("inimigoEspecialUsado=" + inimigo.isEspecialUsado());
		}

		arquivos.gravarArquivo(arquivo, linhas);
	}

	/**
	 * Carrega uma partida. Cria objetos novos: se algo falhar, nada do que está
	 * em uso é alterado.
	 *
	 * @param arquivo origem
	 * @return partida restaurada
	 * @throws PersistenciaException se o arquivo não existir ou for inválido
	 */
	public Partida carregarPartida(File arquivo) throws PersistenciaException {
		validarArquivo(arquivo);

		if (!arquivos.arquivoExiste(arquivo)) {
			throw new PersistenciaException("Não existe uma partida salva nesse local.");
		}

		Map<String, String> dados = lerDados(arquivos.lerArquivo(arquivo));

		try {
			Personagem jogador = criarPersonagem(texto(dados, "classe"), texto(dados, "nome"));

			if (numero(dados, "vidaMaxima") != jogador.getVidaMaxima()
					|| numero(dados, "ataque") != jogador.getAtaqueBase()
					|| numero(dados, "defesa") != jogador.getDefesa()) {
				throw new PersistenciaException("Os atributos não correspondem à classe.");
			}

			jogador.setVidaAtual(numero(dados, "vida"));

			if (jogador.estaDerrotado()) {
				throw new PersistenciaException("O arquivo tem um jogador sem vida.");
			}

			jogador.setDefendendo(logico(dados, "defendendo"));
			jogador.setRecursoAtual(numero(dados, "recurso"));

			Partida partida = new Partida(jogador);
			partida.restaurarAndamento(numero(dados, "derrotados"), numero(dados, "pontuacao"),
					numero(dados, "turnos"), logico(dados, "intervalo"));

			restaurarInventario(partida.getInventario(), dados);
			restaurarInimigo(partida.getInimigoAtual(), dados);

			if (!dados.isEmpty()) {
				throw new PersistenciaException("O arquivo contém dados inesperados.");
			}

			return partida;

		} catch (PersonagemInvalidoException | InimigoInvalidoException | ItemInvalidoException
				| IllegalArgumentException e) {
			throw new PersistenciaException("Os dados salvos são inválidos: " + e.getMessage());
		}
	}

	private Map<String, String> lerDados(List<String> linhas) throws PersistenciaException {
		if (linhas.isEmpty() || !CABECALHO.equals(linhas.get(0))) {
			throw new PersistenciaException("O arquivo não é uma partida salva desta versão.");
		}

		Map<String, String> dados = new LinkedHashMap<String, String>();

		for (String linha : linhas.subList(1, linhas.size())) {
			int igual = linha.indexOf('=');
			if (igual < 1 || dados.put(linha.substring(0, igual), linha.substring(igual + 1)) != null) {
				throw new PersistenciaException("O arquivo da partida está corrompido.");
			}
		}
		return dados;
	}

	// cada leitura retira a chave; o que sobrar no final é dado inesperado
	private String texto(Map<String, String> dados, String chave) throws PersistenciaException {
		String valor = dados.remove(chave);
		if (valor == null) {
			throw new PersistenciaException("O arquivo está incompleto: falta " + chave + ".");
		}
		return valor;
	}

	private int numero(Map<String, String> dados, String chave) throws PersistenciaException {
		try {
			return Integer.parseInt(texto(dados, chave));
		} catch (NumberFormatException e) {
			throw new PersistenciaException("Número inválido em " + chave + ".");
		}
	}

	private boolean logico(Map<String, String> dados, String chave) throws PersistenciaException {
		String valor = texto(dados, chave);
		if (!valor.equals("true") && !valor.equals("false")) {
			throw new PersistenciaException("Valor inválido em " + chave + ".");
		}
		return valor.equals("true");
	}

	private void restaurarInventario(Inventario inventario, Map<String, String> dados)
			throws PersistenciaException, ItemInvalidoException {
		int quantidade = numero(dados, "itens");

		if (quantidade < 0 || quantidade > 3) {
			throw new PersistenciaException("Quantidade de itens inválida.");
		}

		inventario.limpar();

		for (int i = 0; i < quantidade; i++) {
			String[] partes = texto(dados, "item" + i).split(";");
			if (partes.length != 2 || !partes[0].equals(Item.nomePocao)
					|| !partes[1].equals(String.valueOf(Item.curaPocao))) {
				throw new PersistenciaException("Item inválido no inventário.");
			}
			inventario.addItem(new Item(partes[0], Item.curaPocao));
		}
	}

	private void restaurarInimigo(Inimigo inimigo, Map<String, String> dados)
			throws PersistenciaException, InimigoInvalidoException {
		if (inimigo == null) {
			return; // intervalo entre encontros
		}

		if (!inimigo.getClass().getSimpleName().equals(texto(dados, "inimigo"))) {
			throw new PersistenciaException("O inimigo salvo não corresponde ao progresso.");
		}

		inimigo.setVidaAtual(numero(dados, "inimigoVida"));

		if (!inimigo.inimigoVivo()) {
			throw new PersistenciaException("O arquivo tem um combate com inimigo sem vida.");
		}

		inimigo.restaurarEstado(numero(dados, "inimigoCarga"), logico(dados, "inimigoEspecialUsado"));
	}

	private Personagem criarPersonagem(String classe, String nome)
			throws PersonagemInvalidoException, PersistenciaException {
		switch (classe) {
		case "Guerreiro":
			return new Guerreiro(nome);
		case "Mago":
			return new Mago(nome);
		case "Arqueiro":
			return new Arqueiro(nome);
		default:
			throw new PersistenciaException("Classe de personagem desconhecida: " + classe);
		}
	}

	private void validarArquivo(File arquivo) throws PersistenciaException {
		if (arquivo == null || arquivo.isDirectory()) {
			throw new PersistenciaException("O arquivo informado é inválido.");
		}
	}
}
