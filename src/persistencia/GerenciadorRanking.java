
package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import excecoes.PersistenciaException;

/**
 * Grava e consulta o ranking no formato nome;classe;pontos.
 */
public class GerenciadorRanking {

    private File arquivo;
    private GerenciadorArquivos gerenciadorArquivos;

    /**
     * Usa dados/ranking.txt.
     */
    public GerenciadorRanking() {
        this(new File("dados/ranking.txt"));
    }

    /**
     * Usa o arquivo informado.
     *
     * @param arquivo arquivo do ranking
     */
    public GerenciadorRanking(File arquivo) {
        this.arquivo = arquivo;
        gerenciadorArquivos = new GerenciadorArquivos();
    }

    // REGISTRAR PONTUACAO
    /**
     * Acrescenta um resultado.
     *
     * @param nome nome do jogador
     * @param classe classe do personagem
     * @param pontuacao pontos
     * @throws PersistenciaException se os dados forem inválidos ou a gravação falhar
     */
    public void registrarPontuacao(String nome, String classe,
            int pontuacao) throws PersistenciaException {

        if (nome == null || nome.trim().isEmpty()) {
            throw new PersistenciaException("Nome inválido.");
        }

        if (nome.contains(";") || nome.contains("\n") || nome.contains("\r")) {
            throw new PersistenciaException(
                    "O nome não pode conter ';' nem quebra de linha.");
        }

        if (classe == null || classe.trim().isEmpty()) {
            throw new PersistenciaException("Classe inválida.");
        }

        if (pontuacao < 0) {
            throw new PersistenciaException("Pontuação inválida.");
        }

        List<String> linhas = new ArrayList<String>();

        linhas.add(nome + ";" + classe + ";" + pontuacao);

        gerenciadorArquivos.gravarArquivo(arquivo, linhas, true);
    }

    // CONSULTA AO RANKING
    /**
     * Lista os resultados da maior para a menor pontuação.
     *
     * @return linhas válidas ordenadas
     * @throws PersistenciaException se a leitura falhar
     */
    public List<String> consultarRanking()
            throws PersistenciaException {

        if (!gerenciadorArquivos.arquivoExiste(arquivo)) {
            return new ArrayList<String>();
        }

        List<String> linhas = gerenciadorArquivos.lerArquivo(arquivo);

        // ignora linhas em branco ou fora do formato nome;classe;pontos
        linhas.removeIf(linha -> !linha.matches("[^;]+;[^;]+;\\d{1,9}"));

        linhas.sort((linha1, linha2) -> {
            String[] dados1 = linha1.split(";");
            String[] dados2 = linha2.split(";");

            int pontuacao1 = Integer.parseInt(dados1[2]);
            int pontuacao2 = Integer.parseInt(dados2[2]);

            return Integer.compare(pontuacao2, pontuacao1);
        });

        return linhas;
    }
}
