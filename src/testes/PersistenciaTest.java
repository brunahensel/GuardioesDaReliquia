package testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dominio.Partida;
import excecoes.PersistenciaException;
import inimigos.Gruk;
import inimigos.Malakar;
import inimigos.ODestruidor;
import persistencia.Configuracao;
import persistencia.GerenciadorPartida;
import persistencia.GerenciadorRanking;
import personagens.Arqueiro;
import personagens.Guerreiro;
import personagens.Mago;

/** Testes de salvar, carregar e ranking, sempre em pasta temporária. */
class PersistenciaTest {

	@TempDir
	Path pasta;

	private final GerenciadorPartida gerenciador = new GerenciadorPartida();

	private Partida salvarECarregar(Partida partida) throws PersistenciaException {
		File arquivo = pasta.resolve("partida.txt").toFile();
		gerenciador.salvarPartida(partida, arquivo);
		return gerenciador.carregarPartida(arquivo);
	}

	@Test
	void restauraJogadorInventarioPontuacaoEGruk() throws Exception {
		Guerreiro guerreiro = new Guerreiro("João Ção");
		Partida partida = new Partida(guerreiro);
		guerreiro.setVidaAtual(61);
		guerreiro.setEnergiaAtual(6);
		partida.getInventario().usarPocao(guerreiro);
		guerreiro.setVidaAtual(42);
		partida.getInimigoAtual().receberDano(30);
		((Gruk) partida.getInimigoAtual()).setForcaAtual(4);

		Partida lida = salvarECarregar(partida);

		assertEquals("João Ção", lida.getJogador().getNome());
		assertEquals(42, lida.getJogador().getVidaAtual());
		assertEquals(6, ((Guerreiro) lida.getJogador()).getEnergiaAtual());
		assertEquals(2, lida.getInventario().quantidadeItens());
		assertEquals(0, lida.getPontuacao());
		assertEquals(50, lida.getInimigoAtual().getVidaAtual());
		assertEquals(4, ((Gruk) lida.getInimigoAtual()).getForcaAtual());
	}

	@Test
	void restauraMalakarComEspecialJaUsado() throws Exception {
		Mago mago = new Mago("Bia");
		Partida partida = new Partida(mago);
		mago.setManaAtual(8);
		partida.getInimigoAtual().receberDano(999);
		partida.verificarFimCombate();
		partida.avancarEncontro();
		partida.getInimigoAtual().receberDano(80);
		((Malakar) partida.getInimigoAtual()).setEspecialUsado(true);

		Partida lida = salvarECarregar(partida);

		assertEquals(8, ((Mago) lida.getJogador()).getManaAtual());
		assertEquals(100, lida.getPontuacao());
		assertEquals(1, lida.getInimigosDerrotados());
		assertEquals(40, lida.getInimigoAtual().getVidaAtual());
		assertTrue(((Malakar) lida.getInimigoAtual()).isEspecialUsado());
	}

	@Test
	void restauraODestruidor() throws Exception {
		Arqueiro arqueiro = new Arqueiro("Caio");
		Partida partida = new Partida(arqueiro);
		arqueiro.setPrecisaoAtual(7);
		for (int i = 0; i < 2; i++) {
			partida.getInimigoAtual().receberDano(999);
			partida.verificarFimCombate();
			partida.avancarEncontro();
		}
		((ODestruidor) partida.getInimigoAtual()).setForcaAtual(9);

		Partida lida = salvarECarregar(partida);

		assertEquals(7, ((Arqueiro) lida.getJogador()).getPrecisaoAtual());
		assertEquals(250, lida.getPontuacao());
		assertEquals(9, ((ODestruidor) lida.getInimigoAtual()).getForcaAtual());
	}

	@Test
	void arquivoInvalidoOuAusenteGeraExcecao() throws Exception {
		File arquivo = pasta.resolve("ruim.txt").toFile();
		assertThrows(PersistenciaException.class, () -> gerenciador.carregarPartida(arquivo));
		Files.writeString(arquivo.toPath(), "qualquer coisa");
		assertThrows(PersistenciaException.class, () -> gerenciador.carregarPartida(arquivo));
	}

	@Test
	void rankingOrdenaPorPontosTurnosENome() throws Exception {
		File arquivo = pasta.resolve("ranking.txt").toFile();
		GerenciadorRanking ranking = new GerenciadorRanking(arquivo);
		ranking.registrarPontuacao("Ana", "Mago", 100, "Derrota", 9);
		ranking.registrarPontuacao("Duda", "Mago", 500, "Vitória", 30);
		ranking.registrarPontuacao("Caio", "Arqueiro", 500, "Vitória", 25);
		ranking.registrarPontuacao("Bia", "Guerreiro", 500, "Vitória", 30);

		// um novo gerenciador simula fechar e reabrir o jogo
		assertEquals(List.of("Caio;Arqueiro;500;Vitória;25", "Bia;Guerreiro;500;Vitória;30",
				"Duda;Mago;500;Vitória;30", "Ana;Mago;100;Derrota;9"),
				new GerenciadorRanking(arquivo).consultarRanking());
		assertThrows(PersistenciaException.class,
				() -> ranking.registrarPontuacao("A;B", "Mago", 1, "Derrota", 1));
	}

	@Test
	void caminhoComEspacosEAcentosComIntervalo() throws Exception {
		Partida partida = new Partida(new Mago("Bia"));
		partida.getInimigoAtual().receberDano(999);
		partida.verificarFimCombate();
		File arquivo = pasta.resolve("Pasta de Dados ção").resolve("minha partida é.txt").toFile();

		gerenciador.salvarPartida(partida, arquivo);
		Partida lida = gerenciador.carregarPartida(arquivo);

		assertTrue(lida.emIntervalo());
		assertEquals(1, lida.getInimigosDerrotados());
		assertEquals(100, lida.getPontuacao());
		assertEquals(1, arquivo.getParentFile().list().length); // sem temporários
	}

	@Test
	void pastaDeDadosEscolhidaPermaneceAposReabrir() throws Exception {
		File config = pasta.resolve("config.txt").toFile();
		File escolhida = pasta.resolve("meus dados").toFile();
		new Configuracao(config).setPastaDados(escolhida);

		assertEquals(escolhida.getAbsoluteFile(), new Configuracao(config).getPastaDados());
	}
}
