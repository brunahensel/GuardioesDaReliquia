

package persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import dominio.Inventario;
import dominio.Item;
import dominio.Partida;

import excecoes.InimigoInvalidoException;
import excecoes.ItemInvalidoException;
import excecoes.PersistenciaException;
import excecoes.PersonagemInvalidoException;

import inimigos.Gruk;
import inimigos.Inimigo;
import inimigos.Malakar;
import inimigos.ODestruidor;

import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;
import personagens.Personagem;

/**
 * Salva e carrega partidas.
 */
public class GerenciadorPartida {

    private final File arquivo;
    private final GerenciadorArquivos gerenciadorArquivos;

    /**
     * Usa dados/partida.txt como arquivo padrão.
     */
    public GerenciadorPartida() {
        this.arquivo = new File("dados/partida.txt");
        this.gerenciadorArquivos = new GerenciadorArquivos();
    }

    // SALVAR PARTIDA

    /**
     * Salva no arquivo padrão.
     *
     * @param partida partida atual
     * @throws PersistenciaException se não puder salvar
     */
    public void salvarPartida(Partida partida)
            throws PersistenciaException {

        salvarPartida(partida, arquivo);
    }

    /**
     * Salva no arquivo escolhido.
     *
     * @param partida partida atual
     * @param arquivo destino
     * @throws PersistenciaException se não puder salvar
     */
    public void salvarPartida(Partida partida, File arquivo)
            throws PersistenciaException {

        if (partida == null) {
            throw new PersistenciaException(
                    "Não existe uma partida para salvar.");
        }

        validarArquivo(arquivo);

        List<String> linhas = new ArrayList<String>();

        // DADOS DO JOGADOR

        Personagem jogador = partida.getJogador();

        linhas.add(jogador.getClass().getSimpleName());
        linhas.add(jogador.getNome());
        linhas.add(String.valueOf(jogador.getVidaAtual()));
        linhas.add(String.valueOf(jogador.isDefendendo()));

        // RECURSO DO PERSONAGEM

        if (jogador instanceof Guerreiro) {

            linhas.add(String.valueOf(
                    ((Guerreiro) jogador).getEnergiaAtual()));

        } else if (jogador instanceof Mago) {

            linhas.add(String.valueOf(
                    ((Mago) jogador).getManaAtual()));

        } else if (jogador instanceof Arqueiro) {

            linhas.add(String.valueOf(
                    ((Arqueiro) jogador).getPrecisaoAtual()));

        } else {
            throw new PersistenciaException(
                    "Classe de personagem não reconhecida.");
        }

        // DADOS DA PARTIDA

        linhas.add(String.valueOf(partida.getPontuacao()));
        linhas.add(String.valueOf(partida.getInimigosDerrotados()));

        // INVENTÁRIO

        Inventario inventario = partida.getInventario();

        linhas.add(String.valueOf(
                inventario.quantidadeItens()));

        for (int i = 0;
                i < inventario.quantidadeItens(); i++) {

            Item item = inventario.getItem(i);

            linhas.add(item.getNome());
            linhas.add(String.valueOf(item.getCura()));
        }

        // INIMIGO ATUAL

        Inimigo inimigo = partida.getInimigoAtual();

        if (inimigo == null) {

            linhas.add("Nenhum");

        } else {

            linhas.add(inimigo.getClass().getSimpleName());
            linhas.add(String.valueOf(inimigo.getVidaAtual()));

            if (inimigo instanceof Gruk) {

                Gruk gruk = (Gruk) inimigo;

                linhas.add(String.valueOf(
                        gruk.getForcaAtual()));

            } else if (inimigo instanceof Malakar) {

                Malakar malakar = (Malakar) inimigo;

                linhas.add(String.valueOf(
                        malakar.getDefesaAtual()));

                linhas.add(String.valueOf(
                        malakar.isEspecialUsado()));

            } else if (inimigo instanceof ODestruidor) {

                ODestruidor destruidor =
                        (ODestruidor) inimigo;

                linhas.add(String.valueOf(
                        destruidor.getForcaAtual()));

            } else {
                throw new PersistenciaException(
                        "Classe de inimigo não reconhecida.");
            }
        }

        gerenciadorArquivos.gravarArquivo(
                arquivo, linhas, false);
    }

    // CARREGAR PARTIDA

    /**
     * Carrega do arquivo padrão.
     *
     * @return partida restaurada
     * @throws PersistenciaException se o arquivo for inválido
     */
    public Partida carregarPartida()
            throws PersistenciaException {

        return carregarPartida(arquivo);
    }

    /**
     * Carrega do arquivo escolhido.
     *
     * @param arquivo origem
     * @return partida restaurada
     * @throws PersistenciaException se o arquivo for inválido
     */
    public Partida carregarPartida(File arquivo)
            throws PersistenciaException {

        validarArquivo(arquivo);

        if (!gerenciadorArquivos.arquivoExiste(arquivo)) {
            throw new PersistenciaException(
                    "Não existe uma partida salva nesse local.");
        }

        List<String> linhas =
                gerenciadorArquivos.lerArquivo(arquivo);

        int[] posicao = { 0 };

        try {

            // RECUPERA O JOGADOR

            String classePersonagem =
                    lerLinha(linhas, posicao);

            String nome =
                    lerLinha(linhas, posicao);

            int vidaAtual = Integer.parseInt(
                    lerLinha(linhas, posicao));

            boolean defendendo = Boolean.parseBoolean(
                    lerLinha(linhas, posicao));

            int recursoPersonagem = Integer.parseInt(
                    lerLinha(linhas, posicao));

            Personagem jogador =
                    criarPersonagem(classePersonagem, nome);

            jogador.setVidaAtual(vidaAtual);
            jogador.setDefendendo(defendendo);

            if (jogador instanceof Guerreiro) {

                ((Guerreiro) jogador)
                        .setEnergiaAtual(recursoPersonagem);

            } else if (jogador instanceof Mago) {

                ((Mago) jogador)
                        .setManaAtual(recursoPersonagem);

            } else if (jogador instanceof Arqueiro) {

                ((Arqueiro) jogador)
                        .setPrecisaoAtual(recursoPersonagem);
            }

            // RECUPERA O PROGRESSO

            int pontuacao = Integer.parseInt(
                    lerLinha(linhas, posicao));

            int indiceInimigo = Integer.parseInt(
                    lerLinha(linhas, posicao));

            // RECUPERA O INVENTÁRIO

            int quantidadeItens = Integer.parseInt(
                    lerLinha(linhas, posicao));

            if (quantidadeItens < 0) {
                throw new PersistenciaException(
                        "Quantidade de itens inválida.");
            }

            List<Item> itensSalvos =
                    new ArrayList<Item>();

            for (int i = 0; i < quantidadeItens; i++) {

                String nomeItem =
                        lerLinha(linhas, posicao);

                int cura = Integer.parseInt(
                        lerLinha(linhas, posicao));

                itensSalvos.add(
                        new Item(nomeItem, cura));
            }

            // RECUPERA O INIMIGO

            String classeInimigo =
                    lerLinha(linhas, posicao);

            int vidaInimigo = 0;
            int recursoInimigo = 0;
            boolean especialUsado = false;

            if (!"Nenhum".equals(classeInimigo)) {

                vidaInimigo = Integer.parseInt(
                        lerLinha(linhas, posicao));

                if ("Malakar".equals(classeInimigo)) {

                    recursoInimigo = Integer.parseInt(
                            lerLinha(linhas, posicao));

                    especialUsado = Boolean.parseBoolean(
                            lerLinha(linhas, posicao));

                } else {

                    recursoInimigo = Integer.parseInt(
                            lerLinha(linhas, posicao));
                }
            }

            if (posicao[0] != linhas.size()) {
                throw new PersistenciaException(
                        "O arquivo contém dados inesperados.");
            }

            // em andamento, os dois lados precisam estar vivos e deve haver inimigo
            boolean semInimigo = "Nenhum".equals(classeInimigo);

            if (!semInimigo && (vidaAtual == 0 || vidaInimigo == 0)) {
                throw new PersistenciaException(
                        "O arquivo tem um combate com lutador sem vida.");
            }

            // RECONSTRÓI A PARTIDA

            Partida partida = new Partida(jogador);

            // Remove as poções iniciais
            partida.getInventario().limpar();

            // Adiciona os itens salvos
            for (Item item : itensSalvos) {
                partida.getInventario().addItem(item);
            }

            // Restaura o progresso
            partida.restaurarAndamento(
                    indiceInimigo, pontuacao);

            if (semInimigo && !partida.partidaFinalizada()) {
                throw new PersistenciaException(
                        "Falta o inimigo atual no arquivo salvo.");
            }

            // RESTAURA O INIMIGO ATUAL

            if (!"Nenhum".equals(classeInimigo)) {

                Inimigo inimigo =
                        partida.getInimigoAtual();

                if (inimigo == null ||
                        !inimigo.getClass().getSimpleName()
                                .equals(classeInimigo)) {

                    throw new PersistenciaException(
                            "O inimigo salvo não corresponde "
                            + "ao progresso da partida.");
                }

                inimigo.setVidaAtual(vidaInimigo);

                if (inimigo instanceof Gruk) {

                    ((Gruk) inimigo)
                            .setForcaAtual(recursoInimigo);

                } else if (inimigo instanceof Malakar) {

                    Malakar malakar = (Malakar) inimigo;

                    malakar.setDefesaAtual(recursoInimigo);
                    malakar.setEspecialUsado(especialUsado);

                } else if (inimigo instanceof ODestruidor) {

                    ((ODestruidor) inimigo)
                            .setForcaAtual(recursoInimigo);
                }
            }

            return partida;

        } catch (IndexOutOfBoundsException |
                 NumberFormatException e) {

            throw new PersistenciaException(
                    "O arquivo está incompleto ou contém dados inválidos.");

        } catch (PersonagemInvalidoException |
                 InimigoInvalidoException |
                 ItemInvalidoException e) {

            throw new PersistenciaException(
                    "Não foi possível restaurar a partida: "
                    + e.getMessage());

        } catch (IllegalArgumentException e) {

            throw new PersistenciaException(
                    "Os dados salvos são inválidos: "
                    + e.getMessage());
        }
    }

    // LER ARQUIVO SALVO

    /**
     * Lê o conteúdo do arquivo padrão.
     *
     * @return linhas salvas
     * @throws PersistenciaException se não houver partida salva
     */
    public List<String> lerPartidaSalva()
            throws PersistenciaException {

        if (!gerenciadorArquivos.arquivoExiste(arquivo)) {
            throw new PersistenciaException(
                    "Não existe uma partida salva.");
        }

        return gerenciadorArquivos.lerArquivo(arquivo);
    }

    // CRIAR PERSONAGEM

    private Personagem criarPersonagem(
            String classe, String nome)
            throws PersonagemInvalidoException,
                   PersistenciaException {

        if ("Guerreiro".equals(classe)) {
            return new Guerreiro(nome);

        } else if ("Mago".equals(classe)) {
            return new Mago(nome);

        } else if ("Arqueiro".equals(classe)) {
            return new Arqueiro(nome);
        }

        throw new PersistenciaException(
                "Classe de personagem desconhecida: " + classe);
    }

    // LER PRÓXIMA LINHA

    private String lerLinha(
            List<String> linhas, int[] posicao)
            throws PersistenciaException {

        if (posicao[0] >= linhas.size()) {
            throw new PersistenciaException(
                    "O arquivo da partida está incompleto.");
        }

        return linhas.get(posicao[0]++);
    }

    // VALIDAR ARQUIVO

    private void validarArquivo(File arquivo)
            throws PersistenciaException {

        if (arquivo == null || arquivo.isDirectory()) {
            throw new PersistenciaException(
                    "O arquivo informado é inválido.");
        }
    }
}
