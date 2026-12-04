
package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import dominio.Partida;
import excecoes.AcaoInvalidaException;
import excecoes.PersistenciaException;
import inimigos.Inimigo;
import persistencia.GerenciadorPartida;
import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;
import personagens.Personagem;

/**
 * Janela das batalhas, com opção de salvar.
 */
public class TelaCombate extends JFrame {

    private static final long serialVersionUID = 1L;

    private Partida partida;
    private Inimigo inimigoEmTela;

    // Informacoes do topo
    private JLabel lblPontuacao;

    // Jogador
    private JLabel lblNomeJogador;
    private JProgressBar barraJogador;
    private JLabel lblRecurso;

    // Inimigo
    private JLabel lblNomeInimigo;
    private JProgressBar barraInimigo;
    private JLabel lblInfoInimigo;

    // Log do combate
    private JTextArea areaLog;

    // Botoes
    private JButton btnAtacar;
    private JButton btnDefender;
    private JButton btnHabilidade;
    private JButton btnPocao;
    private JButton btnSalvar;
    private JButton btnMenu;

    /**
     * Monta a janela para uma partida em andamento.
     *
     * @param partida partida nova ou carregada
     */
    public TelaCombate(Partida partida) {
        this.partida = partida;
        this.inimigoEmTela = partida.getInimigoAtual();

        // Configuracoes da janela
        setTitle("Combate");
        setSize(650, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        criarTopo();
        criarLog();
        criarBotoes();

        Personagem jogador = partida.getJogador();

        areaLog.append("Combate iniciado!\n");
        areaLog.append(jogador.getNome() + " enfrenta "
                + inimigoEmTela.getNome() + ".\n\n");

        atualizarTela();
    }

    // Parte de cima
    private void criarTopo() {
        lblPontuacao = new JLabel("", JLabel.CENTER);

        lblNomeJogador = new JLabel(
                partida.getJogador().getNome() + " ("
                + partida.getJogador().getClass().getSimpleName() + ")",
                JLabel.CENTER);

        barraJogador = new JProgressBar();
        barraJogador.setStringPainted(true);
        barraJogador.setForeground(new Color(40, 160, 60));

        lblRecurso = new JLabel("", JLabel.CENTER);

        JPanel painelJogador = new JPanel(new GridLayout(3, 1, 5, 5));
        painelJogador.add(lblNomeJogador);
        painelJogador.add(barraJogador);
        painelJogador.add(lblRecurso);

        lblNomeInimigo = new JLabel("", JLabel.CENTER);

        barraInimigo = new JProgressBar();
        barraInimigo.setStringPainted(true);
        barraInimigo.setForeground(new Color(190, 40, 40));

        lblInfoInimigo = new JLabel("", JLabel.CENTER);

        JPanel painelInimigo = new JPanel(new GridLayout(3, 1, 5, 5));
        painelInimigo.add(lblNomeInimigo);
        painelInimigo.add(barraInimigo);
        painelInimigo.add(lblInfoInimigo);

        JPanel painelLutadores = new JPanel(new GridLayout(1, 2, 20, 0));
        painelLutadores.add(painelJogador);
        painelLutadores.add(painelInimigo);

        JPanel painelTopo = new JPanel(new BorderLayout(0, 10));
        painelTopo.add(lblPontuacao, BorderLayout.NORTH);
        painelTopo.add(painelLutadores, BorderLayout.CENTER);

        add(painelTopo, BorderLayout.NORTH);
    }

    // Centro: area de texto
    private void criarLog() {
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(areaLog);
        add(scroll, BorderLayout.CENTER);
    }

    // Parte de baixo: botoes
    private void criarBotoes() {
        btnAtacar = new JButton("Atacar");
        btnDefender = new JButton("Defender");
        btnHabilidade = new JButton("Habilidade");
        btnPocao = new JButton("Poção");
        btnSalvar = new JButton("Salvar");
        btnMenu = new JButton("Menu");

        btnMenu.setEnabled(false);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 6, 5, 5));
        painelBotoes.add(btnAtacar);
        painelBotoes.add(btnDefender);
        painelBotoes.add(btnHabilidade);
        painelBotoes.add(btnPocao);
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnMenu);

        add(painelBotoes, BorderLayout.SOUTH);

        btnAtacar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atacar();
            }
        });

        btnDefender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                defender();
            }
        });

        btnHabilidade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                usarHabilidade();
            }
        });

        btnPocao.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                usarPocao();
            }
        });

        btnSalvar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarPartida();
            }
        });

        btnMenu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                voltarAoMenu();
            }
        });
    }

    // Acoes do jogador
    private void atacar() {
        try {
            String log = partida.getCombate().atacar();
            depoisDaAcao(log);
        } catch (AcaoInvalidaException e) {
            mostrarAviso(e.getMessage());
        }
    }

    private void defender() {
        try {
            String log = partida.getCombate().defender();
            depoisDaAcao(log);
        } catch (AcaoInvalidaException e) {
            mostrarAviso(e.getMessage());
        }
    }

    private void usarHabilidade() {
        try {
            String log = partida.getCombate().usarHabilidade();
            depoisDaAcao(log);
        } catch (AcaoInvalidaException e) {
            mostrarAviso(e.getMessage());
        }
    }

    private void usarPocao() {
        try {
            String log = partida.getCombate().usarPocao();
            depoisDaAcao(log);
        } catch (AcaoInvalidaException e) {
            mostrarAviso(e.getMessage());
        }
    }

    // Salva a partida no arquivo escolhido pelo jogador
    private void salvarPartida() {
        File pasta = new File("dados");
        pasta.mkdirs();

        JFileChooser seletor = new JFileChooser(pasta);
        seletor.setDialogTitle("Salvar partida");
        seletor.setFileFilter(new FileNameExtensionFilter(
                "Partida salva (*.txt)", "txt"));
        seletor.setSelectedFile(new File(pasta, "partida.txt"));

        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletor.getSelectedFile();

        if (!arquivo.getName().toLowerCase().endsWith(".txt")) {
            arquivo = new File(arquivo.getPath() + ".txt");
        }

        // o ranking usa a mesma pasta e nao pode ser sobrescrito
        if (arquivo.getName().equalsIgnoreCase("ranking.txt")) {
            mostrarAviso("Escolha outro nome: ranking.txt guarda o ranking.");
            return;
        }

        if (arquivo.exists() && JOptionPane.showConfirmDialog(this,
                "O arquivo já existe. Deseja substituir?", "Salvar partida",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            new GerenciadorPartida().salvarPartida(partida, arquivo);
            areaLog.append("Partida salva em " + arquivo.getName() + ".\n\n");
        } catch (PersistenciaException e) {
            mostrarAviso(e.getMessage());
        }
    }

    // Mostra avisos
    private void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    // Executa depois de cada acao
    private void depoisDaAcao(String logDoCombate) {
        String logFim = partida.verificarFimCombate();

        areaLog.append(logDoCombate + logFim + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());

        if (partida.getInimigoAtual() != null) {
            inimigoEmTela = partida.getInimigoAtual();
        }

        atualizarTela();

        if (partida.partidaFinalizada()) {
            fimDeJogo();
        }
    }

    // Atualizacao da tela
    private void atualizarTela() {
        Personagem jogador = partida.getJogador();

        lblPontuacao.setText("Pontuação: " + partida.getPontuacao()
                + " | Inimigos derrotados: "
                + partida.getInimigosDerrotados());

        atualizarBarra(barraJogador,
                jogador.getVidaAtual(), jogador.getVidaMaxima());

        lblRecurso.setText(textoRecurso(jogador));

        // Inimigo
        lblNomeInimigo.setText(inimigoEmTela.getNome());

        atualizarBarra(barraInimigo,
                inimigoEmTela.getVidaAtual(), inimigoEmTela.getVidaMaxima());

        lblInfoInimigo.setText("Ataque: " + inimigoEmTela.getAtaqueBase()
                + " | Defesa: " + inimigoEmTela.getDefesa()
                + " | " + inimigoEmTela.getEspecialidade());

        // Botoes
        btnHabilidade.setEnabled(jogador.podeUsarHabilidade());

        int pocoes = partida.getInventario().quantidadeItens();

        btnPocao.setText("Poção (" + pocoes + ")");
        btnPocao.setEnabled(!partida.getInventario().inventarioVazio());
    }

    private void atualizarBarra(JProgressBar barra, int atual, int maximo) {
        barra.setMaximum(maximo);
        barra.setValue(atual);
        barra.setString(atual + " / " + maximo);
    }

    // Identifica o recurso de cada personagem
    private String textoRecurso(Personagem jogador) {
        if (jogador instanceof Guerreiro) {
            Guerreiro g = (Guerreiro) jogador;
            return "Energia: " + g.getEnergiaAtual()
                    + "/" + g.getEnergiaMaxima();

        } else if (jogador instanceof Mago) {
            Mago m = (Mago) jogador;
            return "Mana: " + m.getManaAtual()
                    + "/" + m.getManaMaxima();

        } else if (jogador instanceof Arqueiro) {
            Arqueiro a = (Arqueiro) jogador;
            return "Precisão: " + a.getPrecisaoAtual()
                    + "/" + a.getPrecisaoMaxima();
        }

        return "";
    }

    // Fim de jogo
    private void fimDeJogo() {
        btnAtacar.setEnabled(false);
        btnDefender.setEnabled(false);
        btnHabilidade.setEnabled(false);
        btnPocao.setEnabled(false);
        btnSalvar.setEnabled(false);
        btnMenu.setEnabled(true);

        String mensagem;

        if (partida.partidaVencida()) {
            mensagem = "VITÓRIA! Você derrotou todos os inimigos.";
        } else {
            mensagem = "DERROTA! Você foi derrotado.";
        }

        try {
            partida.registrarRanking();
            mensagem += "\nPontuação registrada no ranking!";
        } catch (PersistenciaException e) {
            mensagem += "\nNão foi possível registrar o ranking: "
                    + e.getMessage();
        }

        mensagem += "\nPontuação final: " + partida.getPontuacao();

        JOptionPane.showMessageDialog(this, mensagem,
                "Fim de jogo", JOptionPane.INFORMATION_MESSAGE);
    }

    // VOLTAR AO MENU
    private void voltarAoMenu() {
        new MenuPrincipal().setVisible(true);
        dispose();
    }
}
