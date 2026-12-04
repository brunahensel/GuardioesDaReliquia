package testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import dominio.Combate;
import dominio.Inventario;
import dominio.Item;
import excecoes.AcaoInvalidaException;
import inimigos.Gruk;
import inimigos.Malakar;
import inimigos.ODestruidor;
import personagens.Mago;

/** Testes do combate, do inventário e dos três inimigos. */
class CombateTest {

	@Test
	void ataqueDescontaDefesaDosDoisLados() throws Exception {
		Mago mago = new Mago("Bia");
		Gruk gruk = new Gruk();
		new Combate(mago, gruk, new Inventario()).atacar();
		assertEquals(60, gruk.getVidaAtual());   // 25 - 5
		assertEquals(92, mago.getVidaAtual());   // 16 - 8
	}

	@Test
	void habilidadeSemRecursoNaoGastaTurno() throws Exception {
		Mago mago = new Mago("Bia");
		Combate combate = new Combate(mago, new Gruk(), new Inventario());
		assertThrows(AcaoInvalidaException.class, combate::usarHabilidade);
		assertEquals(100, mago.getVidaAtual());
	}

	@Test
	void grukUsaEspecialComForcaCheia() throws Exception {
		Gruk gruk = new Gruk();
		for (int turno = 0; turno < 5; turno++) {
			assertFalse(gruk.deveUsarEspecial());
			gruk.aposAcao(false);
		}
		assertTrue(gruk.deveUsarEspecial());
		gruk.aposAcao(true);
		assertEquals(2, gruk.getForcaAtual());
	}

	@Test
	void malakarUsaEspecialUmaVezAbaixoDaMetade() throws Exception {
		Malakar malakar = new Malakar();
		malakar.receberDano(60);
		assertFalse(malakar.deveUsarEspecial()); // exatamente na metade
		malakar.receberDano(1);
		assertTrue(malakar.deveUsarEspecial());
		assertFalse(malakar.deveUsarEspecial());
	}

	@Test
	void destruidorCarregaEGastaForca() throws Exception {
		ODestruidor chefe = new ODestruidor();
		for (int turno = 0; turno < 4; turno++) {
			assertFalse(chefe.deveUsarEspecial());
			chefe.aposAcao(false);
		}
		assertTrue(chefe.deveUsarEspecial());
		assertEquals(40, chefe.habilidadeEspecial(0));
		assertEquals(0, chefe.getForcaAtual());
	}

	@Test
	void pocaoCuraESaiDoInventario() throws Exception {
		Mago mago = new Mago("Bia");
		mago.setVidaAtual(10);
		Inventario inventario = new Inventario();
		inventario.addItem(Item.pocao());
		new Combate(mago, new Gruk(), inventario).usarPocao();
		assertEquals(92, mago.getVidaAtual()); // cura até 100 e leva 8
		assertTrue(inventario.inventarioVazio());
		assertThrows(AcaoInvalidaException.class, () -> inventario.usarPocao(mago));
	}
}
