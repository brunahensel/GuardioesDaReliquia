
package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import dominio.Partida;
import dominio.Item;
import personagens.Personagem;
import inimigos.Inimigo;
import excecoes.PersistenciaException;

public class GerenciadorPartida {

    private File arquivo;
    private GerenciadorArquivos gerenciadorArquivos;

    public GerenciadorPartida() {
        arquivo = new File("dados/partida.txt");
        gerenciadorArquivos = new GerenciadorArquivos();
    }

    public void salvarPartida(Partida partida)
            throws PersistenciaException {

        if (partida == null) {
            throw new PersistenciaException(
                    "Não existe uma partida para salvar.");
        }

        List<String> linhas = new ArrayList<String>();

        // DADOS DO JOGADOR 
        
        Personagem jogador = partida.getJogador();

        linhas.add(jogador.getClass().getSimpleName());
        linhas.add(jogador.getNome());
        linhas.add(String.valueOf(jogador.getVidaAtual()));
        linhas.add(String.valueOf(jogador.getVidaMaxima()));
        linhas.add(String.valueOf(jogador.getAtaqueBase()));
        linhas.add(String.valueOf(jogador.getDefesa()));
        linhas.add(jogador.getEspecialidade());
        linhas.add(String.valueOf(jogador.isDefendendo()));

        // RECURSOS DO PERSONAGEM 
        
        if (jogador instanceof personagens.Guerreiro) {
            personagens.Guerreiro guerreiro =
                    (personagens.Guerreiro) jogador;

            linhas.add(String.valueOf(guerreiro.getEnergiaAtual()));

        } else if (jogador instanceof personagens.Mago) {
            personagens.Mago mago =
                    (personagens.Mago) jogador;

            linhas.add(String.valueOf(mago.getManaAtual()));

        } else if (jogador instanceof personagens.Arqueiro) {
            personagens.Arqueiro arqueiro =
                    (personagens.Arqueiro) jogador;

            linhas.add(String.valueOf(arqueiro.getPrecisaoAtual()));
        }

        // DADOS DA PARTIDA
        
        linhas.add(String.valueOf(partida.getPontuacao()));
        linhas.add(String.valueOf(partida.getInimigosDerrotados()));

        // INVENTARIO
        
        linhas.add(String.valueOf(
                partida.getInventario().quantidadeItens()));

        for (int i = 0;
                i < partida.getInventario().quantidadeItens(); i++) {

            Item item = partida.getInventario().getItem(i);

            linhas.add(item.getNome());
            linhas.add(String.valueOf(item.getCura()));
        }

        // INIMIGO ATUAL
        
        Inimigo inimigo = partida.getInimigoAtual();

        if (inimigo != null) {
            linhas.add(inimigo.getNome());
            linhas.add(String.valueOf(inimigo.getVidaAtual()));
            linhas.add(String.valueOf(inimigo.getVidaMaxima()));
            linhas.add(String.valueOf(inimigo.getAtaqueBase()));
            linhas.add(String.valueOf(inimigo.getDefesa()));
            linhas.add(inimigo.getEspecialidade());

        } else {
            linhas.add("Nenhum");
        }

        gerenciadorArquivos.gravarArquivo(
                arquivo, linhas, false);
    }

    public List<String> lerPartidaSalva()
            throws PersistenciaException {

        if (!gerenciadorArquivos.arquivoExiste(arquivo)) {
            throw new PersistenciaException(
                    "Não existe uma partida salva.");
        }

        return gerenciadorArquivos.lerArquivo(arquivo);
    }
}
