package persistencia;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import excecoes.PersistenciaException;

/**
 * Lê e grava arquivos de texto em UTF-8.
 */
public class GerenciadorArquivos {

	/**
	 * Cria o gerenciador.
	 */
	public GerenciadorArquivos() {
	}

	/**
	 * Grava as linhas sem arriscar o arquivo anterior: escreve primeiro em um
	 * arquivo temporário na mesma pasta e só substitui o destino se der certo.
	 *
	 * @param arquivo destino
	 * @param linhas conteúdo completo do arquivo
	 * @throws PersistenciaException se a gravação falhar
	 */
	public void gravarArquivo(File arquivo, List<String> linhas) throws PersistenciaException {
		Path destino = arquivo.getAbsoluteFile().toPath();
		Path temporario = null;

		try {
			Files.createDirectories(destino.getParent());
			temporario = Files.createTempFile(destino.getParent(), "gravando", ".tmp");
			Files.write(temporario, linhas, StandardCharsets.UTF_8);

			try {
				Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING,
						StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			throw new PersistenciaException("Erro ao gravar o arquivo " + arquivo.getName() + ".");
		} finally {
			// se a troca não aconteceu, o temporário não deve sobrar na pasta
			if (temporario != null) {
				temporario.toFile().delete();
			}
		}
	}

	/**
	 * Lê todas as linhas.
	 *
	 * @param arquivo origem
	 * @return linhas do arquivo
	 * @throws PersistenciaException se a leitura falhar
	 */
	public List<String> lerArquivo(File arquivo) throws PersistenciaException {
		try {
			return new ArrayList<String>(Files.readAllLines(arquivo.toPath(), StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new PersistenciaException("Erro ao ler o arquivo " + arquivo.getName() + ".");
		}
	}

	/**
	 * Verifica se o arquivo existe.
	 *
	 * @param arquivo caminho
	 * @return true se for um arquivo existente
	 */
	public boolean arquivoExiste(File arquivo) {
		return arquivo.exists() && arquivo.isFile();
	}
}
