package telas;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import excecoes.PersistenciaException;
import persistencia.GerenciadorRanking;

/**
 * Janela que mostra o ranking em uma tabela.
 */
public class TelaRanking extends JFrame {

	private static final long serialVersionUID = 1L;

	/**
	 * Monta a janela com o ranking da pasta de dados atual.
	 */
	public TelaRanking() {
		setTitle("Ranking");
		setSize(520, 320);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		DefaultTableModel modelo = new DefaultTableModel(
				new String[] { "Posição", "Nome", "Classe", "Pontos", "Resultado", "Turnos" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int linha, int coluna) {
				return false;
			}
		};

		JLabel lblAviso = new JLabel(
				"Ordem: mais pontos; empate: menos turnos, depois nome.", JLabel.CENTER);

		try {
			int posicao = 1;
			for (String linha : new GerenciadorRanking().consultarRanking()) {
				String[] d = linha.split(";");
				modelo.addRow(new Object[] { posicao++, d[0], d[1], d[2], d[3], d[4] });
			}
		} catch (PersistenciaException e) {
			lblAviso.setText(e.getMessage());
		}

		JButton btnFechar = new JButton("Fechar");
		btnFechar.addActionListener(e -> dispose());

		add(lblAviso, BorderLayout.NORTH);
		add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
		add(btnFechar, BorderLayout.SOUTH);
	}
}
