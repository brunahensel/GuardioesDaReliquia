
package persistencia;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import excecoes.PersistenciaException;

public class GerenciadorArquivos {

    public void gravarArquivo(File arquivo, List<String> linhas,
            boolean acrescentar) throws PersistenciaException {

        try {
            File pasta = arquivo.getParentFile();

            if (pasta != null && !pasta.exists()) {
                pasta.mkdirs();
            }

            PrintWriter escritor = new PrintWriter(
                    new FileWriter(arquivo, acrescentar));

            for (String linha : linhas) {
                escritor.println(linha);
            }

            escritor.close();

        } catch (IOException e) {
            throw new PersistenciaException(
                    "Erro ao gravar arquivo: " + e.getMessage());
        }
    }

    public List<String> lerArquivo(File arquivo)
            throws PersistenciaException {

        List<String> linhas = new ArrayList<String>();

        try {
            Scanner leitor = new Scanner(arquivo);

            while (leitor.hasNextLine()) {
                linhas.add(leitor.nextLine());
            }

            leitor.close();

        } catch (IOException e) {
            throw new PersistenciaException(
                    "Erro ao ler arquivo: " + e.getMessage());
        }

        return linhas;
    }

    public boolean arquivoExiste(File arquivo) {
        return arquivo.exists() && arquivo.isFile();
    }
}
