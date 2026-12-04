package dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import excecoes.AcaoInvalidaException;
import personagens.Personagem;

/**
 * Guarda as poções do jogador.
 */
public class Inventario {

	private final List<Item> itens;
	
	
	
	/**
	 * Cria um inventário vazio.
	 */
	public Inventario() {
		itens = new ArrayList<Item>();
	}
	
	/**
	 * Adiciona um item.
	 *
	 * @param item item não nulo
	 * @throws NullPointerException se o item for nulo
	 */
	public void addItem(Item item) {
		Objects.requireNonNull(item, "O item não pode ser nulo."); //lança NullPointerException (NOVO) evita colocar o throws.
		itens.add(item);
	}

	/**
	 * Conta os itens.
	 *
	 * @return quantidade de itens
	 */
	public int quantidadeItens() {
		return itens.size();
	}
	
	/**
	 * Verifica se não há itens.
	 *
	 * @return true se estiver vazio
	 */
	public boolean inventarioVazio() {
		return itens.isEmpty();
	}
	
	/**
	 * Remove todos os itens.
	 */
	public void limpar() {
	    itens.clear();
	}
	
	
	//vai dar acesso por posição
	/**
	 * Consulta um item pela posição.
	 *
	 * @param indice posição a partir de zero
	 * @return o item
	 * @throws IndexOutOfBoundsException se a posição não existir
	 */
	public Item getItem(int indice) {
		return itens.get(indice);
	}
	
	/**
	 * Consome a primeira poção e cura o personagem.
	 *
	 * @param personagem quem recebe a cura
	 * @return a poção consumida
	 * @throws AcaoInvalidaException se estiver vazio ou o personagem derrotado
	 */
	public Item usarPocao(Personagem personagem) throws AcaoInvalidaException {
		if(itens.isEmpty()) {
			throw new AcaoInvalidaException("Não há poções no inventário.");
		}
		if(personagem.estaDerrotado()) {
			throw new AcaoInvalidaException("Você foi derrotado! Não pode usar itens.");
		}
		Item pocao = itens.remove(0);
		personagem.recuperarVida(pocao.getCura());
		return pocao;
	}
	
	/**
	 * Resume o inventário.
	 *
	 * @return texto com a quantidade de itens
	 */
	@Override
	public String toString() {
		return "Inventário: " + itens.size() + " item(ns)";
	}

}
