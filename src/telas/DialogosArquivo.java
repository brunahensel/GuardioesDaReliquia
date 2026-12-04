package telas;

import java.awt.Component;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import dominio.Partida;
import excecoes.PersistenciaException;
import persistencia.Configuracao;
import persistencia.GerenciadorPartida;

/**
 * Janelas de escolha de arquivo usadas pelo menu e pelo combate.
 */
class DialogosArquivo {

	private DialogosArquivo() {
	}

	static JFileChooser seletorDePartida(String titulo) {
		File pasta = new Configuracao().getPastaDados();
		pasta.mkdirs();
		JFileChooser seletor = new JFileChooser(pasta);
		seletor.setDialogTitle(titulo);
		seletor.setFileFilter(new FileNameExtensionFilter("Partida salva (*.txt)", "txt"));
		return seletor;
	}

	/** Devolve a partida escolhida, ou null se o jogador cancelar ou houver erro. */
	static Partida carregar(Component pai) {
		JFileChooser seletor = seletorDePartida("Carregar partida");

		if (seletor.showOpenDialog(pai) != JFileChooser.APPROVE_OPTION) {
			return null;
		}

		try {
			return new GerenciadorPartida().carregarPartida(seletor.getSelectedFile());
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(pai, e.getMessage(), "Erro ao carregar",
					JOptionPane.ERROR_MESSAGE);
			return null;
		}
	}
}
