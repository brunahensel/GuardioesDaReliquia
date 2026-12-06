package testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dominio.Combate;
import dominio.Inventario;
import dominio.Partida;
import excecoes.AcaoInvalidaException;
import excecoes.PersistenciaException;
import excecoes.PersonagemInvalidoException;
import inimigos.Gruk;
import inimigos.Inimigo;
import persistencia.GerenciadorPartida;
import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;
import personagens.Personagem;

/** Os dez casos de teste pedidos no enunciado, na mesma ordem. */
class CasosObrigatoriosTest {

	@TempDir
	Path pasta;

	private final GerenciadorPartida gerenciador = new GerenciadorPartida();

	/** Salva a partida e devolve o conteúdo, para comparar o estado completo. */
	private List<String> estado(Partida partida) throws Exception {
		File arquivo = pasta.resolve("estado.txt").toFile();
		gerenciador.salvarPartida(partida, arquivo);
		return Files.readAllLines(arquivo.toPath());
	}

	@Test
	void caso01ConstrucaoValidaInicializaAtributosEInventario() throws Exception {
		Guerreiro guerreiro = new Guerreiro("Ana");
		Partida partida = new Partida(guerreiro);

		assertEquals("Ana", guerreiro.getNome());
		assertEquals(100, guerreiro.getVidaMaxima());
		assertEquals(100, guerreiro.getVidaAtual());
		assertEquals(18, guerreiro.getAtaqueBase());
		assertEquals(15, guerreiro.getDefesa());
		assertEquals(0, guerreiro.getEnergiaAtual());
		assertEquals(3, partida.getInventario().quantidadeItens());
		assertEquals(0, partida.getPontuacao());
		assertEquals("Gruk", partida.getInimigoAtual().getNome());
	}

	@Test
	void caso02AtaqueCalculaDanoEAtualizaVida() throws Exception {
		Partida partida = new Partida(new Mago("Bia"));
		partida.getCombate().atacar();

		assertEquals(60, partida.getInimigoAtual().getVidaAtual()); // 80 - (25 - 5)
		assertEquals(92, partida.getJogador().getVidaAtual());      // 100 - (16 - 8)
	}

	@Test
	void caso03DefesaReduzProximoDanoEExpira() throws Exception {
		Mago mago = new Mago("Bia");
		Combate combate = new Combate(mago, new Gruk(), new Inventario());

		combate.defender();
		assertEquals(96, mago.getVidaAtual()); // (16 - 8) / 2
		assertFalse(mago.isDefendendo());

		combate.atacar();
		assertEquals(88, mago.getVidaAtual()); // dano cheio outra vez
	}

	@Test
	void caso04HabilidadePelaReferenciaAbstrata() throws Exception {
		Guerreiro guerreiro = new Guerreiro("A");
		Mago mago = new Mago("B");
		Arqueiro arqueiro = new Arqueiro("C");
		guerreiro.setEnergiaAtual(10);
		mago.setManaAtual(10);
		arqueiro.setPrecisaoAtual(10);

		Personagem[] personagens = { guerreiro, mago, arqueiro };
		int[] danos = { 27, 50, 39 };
		for (int i = 0; i < personagens.length; i++) {
			assertEquals(danos[i], personagens[i].habilidadeEspecial());
			assertFalse(personagens[i].podeUsarHabilidade());
		}
		assertEquals(0, guerreiro.getEnergiaAtual());
		assertEquals(0, mago.getManaAtual());
		assertEquals(0, arqueiro.getPrecisaoAtual());
	}

	@Test
	void caso05SalvarECarregarPreservaEstadoCompleto() throws Exception {
		Partida partida = new Partida(new Mago("João"));
		for (int i = 0; i < 4; i++) {
			partida.atacar();
		}
		partida.avancarEncontro();
		partida.usarPocao();
		partida.atacar();

		File arquivo = pasta.resolve("partida.txt").toFile();
		gerenciador.salvarPartida(partida, arquivo);
		Partida lida = gerenciador.carregarPartida(arquivo);

		assertEquals(estado(partida), estado(lida));
	}

	@Test
	void caso06ConstrutorRejeitaAtributoInvalido() {
		assertThrows(PersonagemInvalidoException.class, () -> new Guerreiro(""));
		assertThrows(PersonagemInvalidoException.class, () -> new Mago(null));
	}

	@Test
	void caso07HabilidadeSemRecursoNaoMudaEstado() throws Exception {
		Partida partida = new Partida(new Arqueiro("Caio"));
		List<String> antes = estado(partida);

		assertThrows(AcaoInvalidaException.class,
				() -> partida.usarHabilidade());

		assertEquals(antes, estado(partida));
		assertEquals(0, partida.getTurnos());
	}

	@Test
	void caso08PocaoComEstoqueVazioNaoTemEfeito() throws Exception {
		Partida partida = new Partida(new Mago("Bia"));
		partida.getJogador().setVidaAtual(50);
		partida.getInventario().limpar();
		List<String> antes = estado(partida);

		assertThrows(AcaoInvalidaException.class,
				() -> partida.usarPocao());

		assertEquals(antes, estado(partida));
	}

	@Test
	void caso09ArquivoInvalidoERecusadoEPreservaPartidaAtual() throws Exception {
		Partida atual = new Partida(new Mago("Bia"));
		atual.getCombate().atacar();
		List<String> antes = estado(atual);
		File ruim = pasta.resolve("ruim.txt").toFile();

		// arquivo cortado
		Files.write(ruim.toPath(), antes.subList(0, 4));
		assertThrows(PersistenciaException.class, () -> gerenciador.carregarPartida(ruim));

		// valores inválidos ou incoerentes em um arquivo completo
		recusa(ruim, antes, "vida", "abc");
		recusa(ruim, antes, "vida", "500");
		recusa(ruim, antes, "vida", "0");
		recusa(ruim, antes, "ataque", "999");
		recusa(ruim, antes, "pontuacao", "5000");
		recusa(ruim, antes, "inimigo", "Malakar");
		recusa(ruim, antes, "inimigoVida", "0");
		recusa(ruim, antes, "intervalo", "talvez");

		// versão desconhecida
		List<String> outraVersao = new ArrayList<String>(antes);
		outraVersao.set(0, "GUARDIOES_PARTIDA;99");
		Files.write(ruim.toPath(), outraVersao);
		assertThrows(PersistenciaException.class, () -> gerenciador.carregarPartida(ruim));

		assertEquals(antes, estado(atual));
	}

	/** Troca o valor de uma chave e confere se o arquivo é recusado. */
	private void recusa(File arquivo, List<String> base, String chave, String valor)
			throws Exception {
		List<String> alterado = new ArrayList<String>(base);
		for (int i = 0; i < alterado.size(); i++) {
			if (alterado.get(i).startsWith(chave + "=")) {
				alterado.set(i, chave + "=" + valor);
			}
		}
		Files.write(arquivo.toPath(), alterado);
		assertThrows(PersistenciaException.class,
				() -> gerenciador.carregarPartida(arquivo));
	}

	@Test
	void caso10AcaoAposVitoriaOuDerrotaEBloqueada() throws Exception {
		Partida vitoria = new Partida(new Mago("Bia"));
		for (int i = 0; i < 3; i++) {
			Inimigo inimigo = vitoria.getInimigoAtual();
			inimigo.receberDano(999);
			vitoria.verificarFimCombate();
			if (vitoria.emIntervalo()) {
				vitoria.avancarEncontro();
			}
		}
		Partida derrota = new Partida(new Mago("Caio"));
		derrota.getJogador().receberDano(999);
		derrota.verificarFimCombate();

		for (Partida partida : new Partida[] { vitoria, derrota }) {
			int vida = partida.getJogador().getVidaAtual();
			int pontos = partida.getPontuacao();
			int pocoes = partida.getInventario().quantidadeItens();

			assertThrows(AcaoInvalidaException.class, partida::atacar);
			assertThrows(AcaoInvalidaException.class, partida::defender);
			assertThrows(AcaoInvalidaException.class, partida::usarHabilidade);
			assertThrows(AcaoInvalidaException.class, partida::usarPocao);
			assertThrows(AcaoInvalidaException.class, partida::avancarEncontro);

			assertTrue(partida.partidaFinalizada());
			assertEquals(vida, partida.getJogador().getVidaAtual());
			assertEquals(pontos, partida.getPontuacao());
			assertEquals(pocoes, partida.getInventario().quantidadeItens());
		}
		assertTrue(vitoria.partidaVencida());
		assertFalse(derrota.partidaVencida());
	}
}
