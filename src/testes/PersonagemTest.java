package testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import excecoes.AcaoInvalidaException;
import excecoes.PersonagemInvalidoException;
import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;

/** Testes das classes de personagem. */
class PersonagemTest {

	@Test
	void danoDescontaDefesa() throws Exception {
		Guerreiro g = new Guerreiro("Ana");
		g.receberDano(40);
		assertEquals(75, g.getVidaAtual());
	}

	@Test
	void defenderReduzDanoPelaMetadeUmaVez() throws Exception {
		Guerreiro g = new Guerreiro("Ana");
		g.defender();
		g.receberDano(35);
		assertEquals(90, g.getVidaAtual());
		assertFalse(g.isDefendendo());
	}

	@Test
	void vidaFicaEntreZeroEMaximo() throws Exception {
		Mago m = new Mago("Bia");
		m.recuperarVida(50);
		assertEquals(100, m.getVidaAtual());
		m.receberDano(999);
		assertEquals(0, m.getVidaAtual());
		assertTrue(m.estaDerrotado());
		assertThrows(AcaoInvalidaException.class, m::defender);
	}

	@Test
	void habilidadeExigeRecurso() throws Exception {
		Arqueiro a = new Arqueiro("Caio");
		assertThrows(AcaoInvalidaException.class, a::habilidadeEspecial);
	}

	@Test
	void danoDasHabilidades() throws Exception {
		Guerreiro g = new Guerreiro("A");
		Mago m = new Mago("B");
		Arqueiro a = new Arqueiro("C");
		g.setEnergiaAtual(10);
		m.setManaAtual(10);
		a.setPrecisaoAtual(10);
		assertEquals(27, g.habilidadeEspecial());
		assertEquals(50, m.habilidadeEspecial());
		assertEquals(39, a.habilidadeEspecial());
		assertEquals(0, g.getEnergiaAtual());
		assertEquals(0, m.getManaAtual());
		assertEquals(0, a.getPrecisaoAtual());
	}

	@Test
	void ataqueAcumulaRecursoAteOMaximo() throws Exception {
		Mago m = new Mago("Bia");
		for (int i = 0; i < 8; i++) {
			m.atacar();
		}
		assertEquals(10, m.getManaAtual());
	}

	@Test
	void nomeInvalidoERecusado() {
		assertThrows(PersonagemInvalidoException.class, () -> new Guerreiro(" "));
		assertThrows(PersonagemInvalidoException.class, () -> new Guerreiro("Ana;B"));
		assertThrows(PersonagemInvalidoException.class, () -> new Guerreiro(null));
	}
}
