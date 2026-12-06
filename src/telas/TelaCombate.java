package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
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

import dominio.Item;
import dominio.Partida;
import excecoes.AcaoInvalidaException;
import excecoes.PersistenciaException;
import inimigos.Inimigo;
import persistencia.GerenciadorPartida;
import persistencia.GerenciadorRanking;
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
    private JButton btnProximo;
    private JLabel lblInventario;
    private JLabel lblSituacao;

    /**
     * Monta a janela para uma partida em andamento.
     *
     * @param partida partida nova ou carregada
     */
    public TelaCombate(Partida partida) {
        this.partida = partida;
        this.inimigoEmTela = partida.getUltimoInimigo();

        // Configuracoes da janela
        setTitle("Combate");
        setSize(780, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        criarTopo();
        criarLog();
        criarBotoes();

        Personagem jogador = partida.getJogador();

        areaLog.append(jogador.getNome() + " - encontro " + partida.getEncontro()
                + " contra " + inimigoEmTela.getNome() + ".\n\n");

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

    // Parte de baixo: inventario e botoes
    private void criarBotoes() {
        btnAtacar = criarBotao("Atacar", () -> agir(partida::atacar));
        btnDefender = criarBotao("Defender", () -> agir(partida::defender));
        btnHabilidade = criarBotao("Habilidade", () -> agir(partida::usarHabilidade));
        btnPocao = criarBotao("Poção", () -> agir(partida::usarPocao));
        btnProximo = criarBotao("Próximo encontro", () -> agir(partida::avancarEncontro));
        btnSalvar = criarBotao("Salvar", this::salvarPartida);
        JButton btnCarregar = criarBotao("Carregar", this::carregarOutra);
        JButton btnRanking = criarBotao("Ranking", () -> new TelaRanking().setVisible(true));
        btnMenu = criarBotao("Menu / Nova partida", this::voltarAoMenu);

        JPanel painelAcoes = new JPanel(new GridLayout(1, 5, 5, 5));
        painelAcoes.add(btnAtacar);
        painelAcoes.add(btnDefender);
        painelAcoes.add(btnHabilidade);
        painelAcoes.add(btnPocao);
        painelAcoes.add(btnProximo);

        JPanel painelJogo = new JPanel(new GridLayout(1, 4, 5, 5));
        painelJogo.add(btnSalvar);
        painelJogo.add(btnCarregar);
        painelJogo.add(btnRanking);
        painelJogo.add(btnMenu);

        lblInventario = new JLabel("", JLabel.CENTER);
        lblSituacao = new JLabel("", JLabel.CENTER);

        JPanel painelBaixo = new JPanel(new GridLayout(4, 1, 5, 5));
        painelBaixo.add(lblSituacao);
        painelBaixo.add(lblInventario);
        painelBaixo.add(painelAcoes);
        painelBaixo.add(painelJogo);
        add(painelBaixo, BorderLayout.SOUTH);
    }

    private JButton criarBotao(String texto, Runnable aoClicar) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> aoClicar.run());
        return botao;
    }

    // Acoes do jogador: cada botao resolve a acao inteira antes de voltar
    private interface Acao {
        String executar() throws AcaoInvalidaException;
    }

    private void agir(Acao acao) {
        try {
            String log = acao.executar();
            areaLog.append(log + "\n");
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        } catch (AcaoInvalidaException e) {
            mostrarAviso(e.getMessage());
            return;
        }

        if (partida.getInimigoAtual() != null) {
            inimigoEmTela = partida.getInimigoAtual();
        }

        atualizarTela();

        if (partida.partidaFinalizada()) {
            fimDeJogo();
        }
    }

    // Salva a partida no arquivo escolhido pelo jogador
    private void salvarPartida() {
        JFileChooser seletor = DialogosArquivo.seletorDePartida("Salvar partida");
        seletor.setSelectedFile(new File(seletor.getCurrentDirectory(), "partida.txt"));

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

    // A partida atual so e trocada se o arquivo for carregado com sucesso
    private void carregarOutra() {
        Partida carregada = DialogosArquivo.carregar(this);

        if (carregada != null) {
            new TelaCombate(carregada).setVisible(true);
            dispose();
        }
    }

    // Mostra avisos
    private void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    // Atualizacao da tela
    private void atualizarTela() {
        Personagem jogador = partida.getJogador();
        boolean fim = partida.partidaFinalizada();
        boolean intervalo = partida.emIntervalo();
        boolean emCombate = !fim && !intervalo;

        int turno = partida.getTurnos();
        if (emCombate) {
            turno = turno + 1; // turno que esta sendo jogado
        }

        lblPontuacao.setText("Encontro " + partida.getEncontro() + " de 3 | Turno "
                + turno + " | Pontuação: " + partida.getPontuacao());

        if (fim) {
            String resultado = "DERROTA!";
            if (partida.partidaVencida()) {
                resultado = "VITÓRIA!";
            }
            lblSituacao.setText(resultado
                    + " Turnos: " + partida.getTurnos()
                    + " | Pontuação final: " + partida.getPontuacao());
        } else if (intervalo) {
            lblSituacao.setText("Inimigo derrotado! Use poções ou avance.");
        } else {
            lblSituacao.setText("Escolha sua ação.");
        }

        atualizarBarra(barraJogador,
                jogador.getVidaAtual(), jogador.getVidaMaxima());

        lblRecurso.setText(jogador.getNomeRecurso() + ": "
                + jogador.getRecursoAtual() + "/" + jogador.getRecursoMaximo());

        // Inimigo
        lblNomeInimigo.setText(inimigoEmTela.getNome());

        atualizarBarra(barraInimigo,
                inimigoEmTela.getVidaAtual(), inimigoEmTela.getVidaMaxima());

        lblInfoInimigo.setText("Ataque: " + inimigoEmTela.getAtaqueBase()
                + " | Defesa: " + inimigoEmTela.getDefesa()
                + " | " + inimigoEmTela.getEspecialidade());

        // Botoes seguem o estado da partida
        btnAtacar.setEnabled(emCombate);
        btnDefender.setEnabled(emCombate);
        btnHabilidade.setEnabled(emCombate && jogador.podeUsarHabilidade());
        btnPocao.setEnabled(!fim && !partida.getInventario().inventarioVazio());
        btnProximo.setEnabled(intervalo);
        btnSalvar.setEnabled(!fim);

        int pocoes = partida.getInventario().quantidadeItens();
        btnPocao.setText("Poção (" + pocoes + ")");
        lblInventario.setText("Inventário: " + pocoes + " x " + Item.nomePocao
                + " (+" + Item.curaPocao + " de vida)");
    }

    private void atualizarBarra(JProgressBar barra, int atual, int maximo) {
        barra.setMaximum(maximo);
        barra.setValue(atual);
        barra.setString(atual + " / " + maximo);
    }

    // Fim de jogo
    private void fimDeJogo() {
        String mensagem = lblSituacao.getText();

        try {
            partida.registrarRanking(new GerenciadorRanking());
            mensagem += "\nResultado registrado no ranking.";
        } catch (PersistenciaException e) {
            mensagem += "\nNão foi possível registrar o ranking: " + e.getMessage();
        }

        areaLog.append(mensagem + "\n");

        JOptionPane.showMessageDialog(this, mensagem,
                "Fim de jogo", JOptionPane.INFORMATION_MESSAGE);
    }

    // VOLTAR AO MENU
    private void voltarAoMenu() {
        if (!partida.partidaFinalizada() && JOptionPane.showConfirmDialog(this,
                "Sair da partida? O que não foi salvo será perdido.", "Menu",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        new MenuPrincipal().setVisible(true);
        dispose();
    }
}