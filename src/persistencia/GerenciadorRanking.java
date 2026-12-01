
package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import excecoes.PersistenciaException;

public class GerenciadorRanking {

    private File arquivo;
    private GerenciadorArquivos gerenciadorArquivos;

    public GerenciadorRanking() {
        arquivo = new File("dados/ranking.txt");
        gerenciadorArquivos = new GerenciadorArquivos();
    }

    // REGISTRAR PONTUACAO
    public void registrarPontuacao(String nome, String classe,
            int pontuacao) throws PersistenciaException {

        if (nome == null || nome.trim().isEmpty()) {
            throw new PersistenciaException("Nome inválido.");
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
    public List<String> consultarRanking()
            throws PersistenciaException {

        if (!gerenciadorArquivos.arquivoExiste(arquivo)) {
            return new ArrayList<String>();
        }

        List<String> linhas = gerenciadorArquivos.lerArquivo(arquivo);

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
