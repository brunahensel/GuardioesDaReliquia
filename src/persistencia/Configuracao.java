package persistencia;

import java.io.File;
import java.util.List;

import excecoes.PersistenciaException;

/**
 * Guarda a pasta de dados escolhida pelo jogador (ranking e partidas salvas).
 * A escolha fica em um arquivo de configuração e vale após reabrir o jogo.
 */
public class Configuracao {

	private final File arquivo;
	private final GerenciadorArquivos arquivos = new GerenciadorArquivos();

	/**
	 * Usa o arquivo config.txt da pasta onde o jogo foi iniciado.
	 */
	public Configuracao() {
		this(new File("config.txt"));
	}

	/**
	 * Usa o arquivo de configuração informado.
	 *
	 * @param arquivo arquivo de configuração
	 */
	public Configuracao(File arquivo) {
		this.arquivo = arquivo;
	}

	/**
	 * Informa a pasta de dados. Sem escolha válida, usa a pasta "dados".
	 *
	 * @return pasta de dados
	 */
	public File getPastaDados() {
		if (arquivos.arquivoExiste(arquivo)) {
			try {
				List<String> linhas = arquivos.lerArquivo(arquivo);
				if (!linhas.isEmpty() && !linhas.get(0).isBlank()) {
					return new File(linhas.get(0));
				}
			} catch (PersistenciaException e) {
				// configuração ilegível: o jogo continua com a pasta padrão
				return new File("dados");
			}
		}
		return new File("dados");
	}

	/**
	 * Grava a nova pasta de dados.
	 *
	 * @param pasta pasta escolhida
	 * @throws PersistenciaException se a pasta for inválida ou a gravação falhar
	 */
	public void setPastaDados(File pasta) throws PersistenciaException {
		if (pasta == null || pasta.isFile()) {
			throw new PersistenciaException("Escolha uma pasta válida.");
		}
		arquivos.gravarArquivo(arquivo, List.of(pasta.getAbsolutePath()));
	}

	/**
	 * Informa o arquivo do ranking dentro da pasta de dados.
	 *
	 * @return arquivo do ranking
	 */
	public File getArquivoRanking() {
		return new File(getPastaDados(), "ranking.txt");
	}
}
