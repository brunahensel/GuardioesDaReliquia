package principal;

import telas.MenuPrincipal;

/**
 * Ponto de entrada do jogo.
 */
public class Main {

	/** Classe apenas de inicialização, não é instanciada. */
	private Main() {
	}

	/**
	 * Abre o menu principal.
	 *
	 * @param args não utilizado
	 */
	public static void main(String[] args) {
		MenuPrincipal menu = new MenuPrincipal();
		menu.setVisible(true); //pra janela menu aparecer
		
	}
}
