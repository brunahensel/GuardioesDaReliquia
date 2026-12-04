package testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import dominio.Partida;
import excecoes.AcaoInvalidaException;
import personagens.Mago;

/** Testes de avanço da partida e pontuação. */
class PartidaTest {

	private void derrotarInimigoAtual(Partida partida) throws Exception {
		if (partida.emIntervalo()) {
			partida.avancarEncontro();
		}
		partida.getInimigoAtual().receberDano(999);
		partida.verificarFimCombate();
	}

	@Test
	void pontosPorInimigoEBonusDeVida() throws Exception {
		Mago mago = new Mago("Bia");
		Partida partida = new Partida(mago);
		derrotarInimigoAtual(partida);
		assertEquals(100, partida.getPontuacao());
		derrotarInimigoAtual(partida);
		assertEquals(250, partida.getPontuacao());
		mago.setVidaAtual(57);
		derrotarInimigoAtual(partida);
		assertEquals(500, partida.getPontuacao()); // 450 + bônus 50
		assertTrue(partida.partidaVencida());
	}

	@Test
	void derrotaEncerraSemVitoria() throws Exception {
		Mago mago = new Mago("Bia");
		Partida partida = new Partida(mago);
		mago.receberDano(999);
		partida.verificarFimCombate();
		assertTrue(partida.partidaFinalizada());
		assertFalse(partida.partidaVencida());
		assertEquals(0, partida.getPontuacao());
	}

	@Test
	void intervaloPermiteUsarPocaoSemAtaqueNemTurno() throws Exception {
		Mago mago = new Mago("Bia");
		Partida partida = new Partida(mago);
		derrotarInimigoAtual(partida);
		mago.setVidaAtual(10);

		assertTrue(partida.emIntervalo());
		assertThrows(AcaoInvalidaException.class, partida::atacar);
		partida.usarPocao();

		assertEquals(100, mago.getVidaAtual());
		assertEquals(0, partida.getTurnos());
		partida.avancarEncontro();
		assertEquals(2, partida.getEncontro());
	}

	@Test
	void acaoValidaContaUmTurno() throws Exception {
		Partida partida = new Partida(new Mago("Bia"));
		partida.atacar();
		partida.defender();
		assertEquals(2, partida.getTurnos());
	}
}
