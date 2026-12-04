
package personagens;

import excecoes.AcaoInvalidaException;
import excecoes.PersonagemInvalidoException;

/**
 * Base dos personagens jogáveis.
 */
public abstract class Personagem {

	private final String nome;
    private int vidaMaxima;
    private int vidaAtual;
    private int ataqueBase;
    private int defesa;
    private String especialidade;
    private boolean defendendo;

    /**
     * Cria um personagem com a vida cheia.
     *
     * @param nome nome sem '
     * '
     * @param vidaMaxima vida máxima
     * @param ataqueBase ataque
     * @param defesa defesa
     * @param especialidade descrição da classe
     * @throws PersonagemInvalidoException se algum valor for inválido
     */
    public Personagem(String nome, int vidaMaxima, int ataqueBase,
            int defesa, String especialidade) throws PersonagemInvalidoException {
    	
        if (nome == null || nome.isBlank()) {
            throw new PersonagemInvalidoException("O nome não pode ser vazio.");
        }

        if (nome.contains(";") || nome.contains("\n") || nome.contains("\r")) {
            throw new PersonagemInvalidoException(
                    "O nome não pode conter ';' nem quebra de linha.");
        }

        this.nome = nome;
        setVidaMaxima(vidaMaxima);
        setAtaqueBase(ataqueBase);
        setDefesa(defesa);
        setEspecialidade(especialidade);

        this.vidaAtual = vidaMaxima;
        this.defendendo = false;
    }
    
    //gets
    /**
     * Informa o nome.
     *
     * @return nome
     */
    public String getNome() {
    	return nome;
    }
    
    /**
     * Informa a vida máxima.
     *
     * @return vida máxima
     */
    public int getVidaMaxima() {
        return vidaMaxima;
    }

    /**
     * Informa a vida atual.
     *
     * @return vida atual
     */
    public int getVidaAtual() {
        return vidaAtual;
    }

    /**
     * Informa o ataque.
     *
     * @return ataque base
     */
    public int getAtaqueBase() {
        return ataqueBase;
    }

    /**
     * Informa a defesa.
     *
     * @return defesa
     */
    public int getDefesa() {
        return defesa;
    }

    /**
     * Informa a especialidade.
     *
     * @return descrição da classe
     */
    public String getEspecialidade() {
        return especialidade;
    }

    /**
     * Informa a postura de defesa.
     *
     * @return true se estiver defendendo
     */
    public boolean isDefendendo() {
        return defendendo;
    }
    
    /**
     * Altera a postura de defesa.
     *
     * @param defendendo nova postura
     */
    public void setDefendendo(boolean defendendo) {
        this.defendendo = defendendo;
    }

    //sets
    /**
     * Altera a vida máxima.
     *
     * @param vidaMaxima maior que zero e não menor que a atual
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public void setVidaMaxima(int vidaMaxima) throws PersonagemInvalidoException {
        if (vidaMaxima <= 0) {
            throw new PersonagemInvalidoException("A vida máxima não pode ser menor ou igual a zero");
        }

        if (vidaMaxima < vidaAtual) {
            throw new PersonagemInvalidoException (
                    "Vida máxima menor que a vida atual!");
        }

        this.vidaMaxima = vidaMaxima;
    }

    /**
     * Altera a vida atual.
     *
     * @param vidaAtual entre zero e a máxima
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public void setVidaAtual(int vidaAtual) throws PersonagemInvalidoException {
        if (vidaAtual < 0 || vidaAtual > vidaMaxima) {
            throw new PersonagemInvalidoException("A vida atual não pode ser maior que a vida máxima nem menor que zero");
        }

        this.vidaAtual = vidaAtual;
    }

    /**
     * Altera o ataque.
     *
     * @param ataqueBase valor não negativo
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public void setAtaqueBase(int ataqueBase) throws PersonagemInvalidoException {
        if (ataqueBase < 0) {
            throw new PersonagemInvalidoException ("Ataque inválido!");
        }

        this.ataqueBase = ataqueBase;
    }

    /**
     * Altera a defesa.
     *
     * @param defesa valor não negativo
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public void setDefesa(int defesa) throws PersonagemInvalidoException {
        if (defesa < 0) {
            throw new PersonagemInvalidoException ("Defesa inválida!");
        }

        this.defesa = defesa;
    }

    /**
     * Altera a especialidade.
     *
     * @param especialidade texto não vazio
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public void setEspecialidade(String especialidade) throws PersonagemInvalidoException {
        if (especialidade == null || especialidade.isBlank()) {
            throw new PersonagemInvalidoException("Especialidade inválida!");
        }

        this.especialidade = especialidade;
    }

    
   
    /**
     * Faz o ataque básico.
     *
     * @return dano antes da defesa do alvo
     */
    public int atacar() {
        return ataqueBase;
    }

    /**
     * Entra em postura de defesa.
     *
     * @throws AcaoInvalidaException se estiver derrotado
     */
    public void defender() throws AcaoInvalidaException {

        if (estaDerrotado()) {
            throw new AcaoInvalidaException ("Personagem derrotado não pode defender!");
        }

        defendendo = true;
    }

    // Receber dano
    /**
     * Desconta a defesa e, se defendendo, reduz o resto pela metade.
     *
     * @param dano dano bruto
     * @throws IllegalArgumentException se o dano for negativo
     */
    public void receberDano(int dano) {

        if (dano < 0) {
            throw new IllegalArgumentException("Dano inválido!");
        }

        int danoRecebido = dano - defesa;

        if (danoRecebido < 0) {
            danoRecebido = 0;
        }

        if (defendendo) {
            danoRecebido = danoRecebido / 2;
            defendendo = false;
        }

        vidaAtual = vidaAtual - danoRecebido;

        if (vidaAtual < 0) {
            vidaAtual = 0;
        }
    }

    
    // Recuperar vida
    
    /**
     * Cura até o limite da vida máxima.
     *
     * @param cura pontos recuperados
     * @throws IllegalArgumentException se a cura for negativa
     */
    public void recuperarVida(int cura) {

        if (cura < 0) {
            throw new IllegalArgumentException("Cura inválida!");
        }

        vidaAtual = vidaAtual + cura;

        if (vidaAtual > vidaMaxima) {
            vidaAtual = vidaMaxima;
        }
    }

    
    
    /**
     * Verifica se foi derrotado.
     *
     * @return true com vida zero
     */
    public boolean estaDerrotado() {
        return vidaAtual == 0;
    }

    
    //metodo abstrato para habilidade especial
    /**
     * Verifica se há recurso para a habilidade.
     *
     * @return true se puder usar
     */
    public abstract boolean podeUsarHabilidade();
    /**
     * Usa a habilidade especial.
     *
     * @return dano antes da defesa do alvo
     * @throws AcaoInvalidaException se a ação não for permitida
     */
    public abstract int habilidadeEspecial() throws AcaoInvalidaException;

    /**
     * Informa o nome do recurso gasto pela habilidade.
     *
     * @return nome do recurso
     */
    public abstract String getNomeRecurso();

    /**
     * Informa o recurso disponível.
     *
     * @return valor atual do recurso
     */
    public abstract int getRecursoAtual();

    /**
     * Informa o limite do recurso.
     *
     * @return valor máximo do recurso
     */
    public abstract int getRecursoMaximo();

    /**
     * Restaura o recurso, por exemplo ao carregar uma partida.
     *
     * @param valor valor entre zero e o máximo
     * @throws PersonagemInvalidoException se o valor for inválido
     */
    public abstract void setRecursoAtual(int valor) throws PersonagemInvalidoException;

    /**
     * Descreve a habilidade especial da classe.
     *
     * @return texto com custo e efeito
     */
    public abstract String getDescricaoHabilidade();
}
