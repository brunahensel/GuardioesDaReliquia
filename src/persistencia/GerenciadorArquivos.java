
package persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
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
     * Grava as linhas, criando a pasta se preciso.
     *
     * @param arquivo destino
     * @param linhas conteúdo
     * @param acrescentar true para manter o que já existe
     * @throws PersistenciaException se a gravação falhar
     */
    public void gravarArquivo(File arquivo, List<String> linhas,
            boolean acrescentar) throws PersistenciaException {

        StandardOpenOption modo = acrescentar
                ? StandardOpenOption.APPEND
                : StandardOpenOption.TRUNCATE_EXISTING;

        try {
            File pasta = arquivo.getParentFile();

            if (pasta != null && !pasta.exists()) {
                pasta.mkdirs();
            }

            // UTF-8 fixo para o arquivo abrir igual em qualquer computador
            try (PrintWriter escritor = new PrintWriter(
                    Files.newBufferedWriter(arquivo.toPath(),
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE, modo))) {

                for (String linha : linhas) {
                    escritor.println(linha);
                }

                if (escritor.checkError()) {
                    throw new IOException("falha durante a escrita.");
                }
            }

        } catch (IOException e) {
            throw new PersistenciaException(
                    "Erro ao gravar arquivo: " + e.getMessage());
        }
    }

    /**
     * Lê todas as linhas.
     *
     * @param arquivo origem
     * @return linhas do arquivo
     * @throws PersistenciaException se a leitura falhar
     */
    public List<String> lerArquivo(File arquivo)
            throws PersistenciaException {

        try {
            return new ArrayList<String>(Files.readAllLines(
                    arquivo.toPath(), StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new PersistenciaException(
                    "Erro ao ler arquivo: " + e.getMessage());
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
