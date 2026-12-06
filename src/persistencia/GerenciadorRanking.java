package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import excecoes.PersistenciaException;

/**
 * Grava e consulta o ranking.
 * <p>
 * Formato: a primeira linha é {@code GUARDIOES_RANKING;1}; cada linha seguinte é
 * {@code nome;classe;pontos;resultado;turnos}.
 * <p>
 * Ordem: maior pontuação; no empate, menos turnos; persistindo, ordem alfabética
 * do nome.
 */
public class GerenciadorRanking {

	/** Identificação e versão do formato do arquivo. */
	public static final String CABECALHO = "GUARDIOES_RANKING;1";

	private final File arquivo;
	private final GerenciadorArquivos arquivos = new GerenciadorArquivos();

	//SOBRECARGA: é mesmo nome com parâmetros diferentes
	//como esses dois construtores.
	
	/**
	 * Usa o ranking da pasta de dados configurada
	 */
	public GerenciadorRanking() {
		this(new Configuracao().getArquivoRanking());
	}

	/**
	 * Usa o arquivo informado
	 *
	 * @param arquivo arquivo do ranking
	 */
	
	public GerenciadorRanking(File arquivo) {
		this.arquivo = arquivo;
	}

	/**
	 * Acrescenta um resultado
	 *
	 * @param nome nome do jogador
	 * @param classe classe do personagem
	 * @param pontuacao pontos
	 * @param resultado "Vitória" ou "Derrota"
	 * @param turnos turnos concluídos
	 * @throws PersistenciaException se os dados forem inválidos ou a gravação falhar
	 */
	
	public void registrarPontuacao(String nome, String classe, int pontuacao,
			String resultado, int turnos) throws PersistenciaException {

		String linha = nome + ";" + classe + ";" + pontuacao + ";" + resultado + ";" + turnos;

		if (nome == null || nome.isBlank() || !linhaValida(linha)) {
			throw new PersistenciaException("Dados inválidos para o ranking.");
		}

		List<String> linhas = new ArrayList<String>();
		linhas.add(CABECALHO);
		linhas.addAll(consultarRanking());
		linhas.add(linha);
		arquivos.gravarArquivo(arquivo, linhas);
	}

	/**
	 * Lista os resultados já ordenados.
	 *
	 * @return linhas válidas, sem o cabeçalho
	 * @throws PersistenciaException se a leitura falhar ou o formato for desconhecido
	 */
	public List<String> consultarRanking() throws PersistenciaException {
		if (!arquivos.arquivoExiste(arquivo)) {
			return new ArrayList<String>();
		}

		List<String> linhas = arquivos.lerArquivo(arquivo);

		if (linhas.isEmpty() || !CABECALHO.equals(linhas.get(0))) {
			throw new PersistenciaException("O arquivo de ranking tem formato desconhecido.");
		}

		linhas.remove(0);
		linhas.removeIf(linha -> !linhaValida(linha));

		Comparator<String> porPontos = Comparator.comparingInt(l -> Integer.parseInt(l.split(";")[2]));
		linhas.sort(porPontos.reversed()
				.thenComparingInt(l -> Integer.parseInt(l.split(";")[4]))
				.thenComparing(l -> l.split(";")[0], String.CASE_INSENSITIVE_ORDER));

		return linhas;
	}

	private boolean linhaValida(String linha) {
		return linha.matches("[^;\\r\\n]+;[^;]+;\\d{1,9};(Vitória|Derrota);\\d{1,9}");
	}
}
