package telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import dominio.Partida;
import excecoes.PersistenciaException;
import persistencia.Configuracao;

/**
 * Janela inicial, com novo jogo, carregar e sair.
 */
public class MenuPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	//componentes da tela
	private JLabel lblTitulo;
	private JButton btnNovoJogo;
	private JButton btnCarregar;
	private JButton btnSair;
	private JLabel lblPasta;

	/**
	 * Monta a janela.
	 */
	public MenuPrincipal() {
		//configurações da janela
		setTitle("RPG de Combate");
		setSize(620, 250);
		setLocationRelativeTo(null); //abre no centro da tela
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //fecha a janela encerra o programa
		setLayout(new BorderLayout());

		//título fica na parte de cima da janela
		lblTitulo = new JLabel("GUARDIÕES DA RELÍQUIA", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));
		lblTitulo.setForeground(Color.BLUE);
		add(lblTitulo, BorderLayout.NORTH);

		//botoes ficam em um painel no centro da janela
		btnNovoJogo = new JButton("Novo Jogo");
		btnCarregar = new JButton("Carregar Partida");
		btnSair = new JButton("Sair");

		JPanel painelBotoes = new JPanel(new FlowLayout());
		painelBotoes.add(btnNovoJogo);
		painelBotoes.add(btnCarregar);
		JButton btnRanking = new JButton("Ranking");
		btnRanking.addActionListener(e -> new TelaRanking().setVisible(true));
		JButton btnPasta = new JButton("Pasta de dados");
		btnPasta.addActionListener(e -> escolherPasta());
		painelBotoes.add(btnRanking);
		painelBotoes.add(btnPasta);
		painelBotoes.add(btnSair);
		lblPasta = new JLabel("Pasta de dados: "
				+ new Configuracao().getPastaDados().getAbsolutePath(), SwingConstants.CENTER);
		add(lblPasta, BorderLayout.SOUTH);
		add(painelBotoes, BorderLayout.CENTER);

		//o que acontece quando clicar em cada botao
		btnNovoJogo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				novoJogo();
			}
		});

		btnCarregar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				carregarJogo();
			}
		});

		btnSair.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				System.exit(0);
			}
		});
	}

	private void novoJogo() {
		new TelaPersonagem().setVisible(true);
		dispose();
	}

	//deixa o jogador escolher o arquivo e continua a partida salva
	private void carregarJogo() {
		Partida partida = DialogosArquivo.carregar(this);

		if (partida != null) {
			new TelaCombate(partida).setVisible(true);
			dispose();
		}
	}

	private void escolherPasta() {
		Configuracao configuracao = new Configuracao();
		JFileChooser seletor = new JFileChooser(configuracao.getPastaDados().getAbsoluteFile());
		seletor.setDialogTitle("Pasta de dados");
		seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

		if (seletor.showDialog(this, "Usar esta pasta") != JFileChooser.APPROVE_OPTION) {
			return;
		}

		try {
			configuracao.setPastaDados(seletor.getSelectedFile());
			lblPasta.setText("Pasta de dados: " + configuracao.getPastaDados().getAbsolutePath());
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}
