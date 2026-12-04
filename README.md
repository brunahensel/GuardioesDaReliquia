# ⚔️ Guardiões Da Relíquia #
Um RPG de fantasia com batalhas estratégicas por turnos, personagens com habilidades únicas e a missão de recuperar a relíquia.

# Sobre o projeto 

Guardiões da Relíquia é um jogo de RPG desenvolvido em Java como Trabalho Final da disciplina de Programação Orientada a Objetos, na Universidade Regional de Blumenau (FURB).
No jogo, o jogador assume o papel de um herói e precisa enfrentar uma sequência de adversários em batalhas por turnos. Antes de iniciar a aventura, é possível escolher um nome e uma classe para o personagem, cada uma com suas próprias características e habilidades.
A jornada é composta por três encontros consecutivos. Para alcançar a vitória, será necessário utilizar estratégias, administrar os pontos de vida e aproveitar as habilidades especiais de cada personagem.

# Versão do Java
Java 11 ou superior (JDK). Não há bibliotecas externas para executar o jogo; os testes usam o JUnit 5 que vem com o Eclipse, sem precisar de internet.

# Como executar
- **Eclipse:** File > Import > Existing Projects into Workspace; execute `src/principal/Main.java`.
- **Jar:** no Prompt de Comando, na pasta do arquivo: `java -jar GuardioesDaReliquia.jar`

# Controles
| Botão | O que faz |
|---|---|
| Novo Jogo | escolhe nome e classe |
| Atacar / Defender / Habilidade / Poção | ação do turno |
| Próximo encontro | encerra o intervalo entre encontros |
| Salvar / Carregar | grava ou abre uma partida, sempre entre turnos |
| Ranking | mostra os resultados |
| Pasta de dados | escolhe onde ficam o ranking e as partidas (menu inicial) |
| Menu / Nova partida | volta ao menu, com confirmação |

# Regras
## Turno
Uma ação válida do jogador e, se o inimigo continuar vivo, a ação do inimigo. Ação inválida não muda o estado nem conta turno.

## Intervalo
Depois de vencer o 1º e o 2º encontros, o jogador pode usar poções (sem ataque inimigo e sem contar turno) antes de avançar. Vida, recurso e inventário são mantidos.

## Personagens (vida 100)
| Classe | Ataque | Defesa | Recurso | Habilidade |
|---|---|---|---|---|
| Guerreiro | 18 | 15 | Energia | 1,5 x ataque |
| Mago | 25 | 8 | Mana | 2 x ataque |
| Arqueiro | 22 | 10 | Precisão | 1,8 x ataque |

O recurso começa em 0, sobe 2 a cada ataque (máximo 10) e a habilidade custa 10. O resultado da habilidade é truncado para inteiro.

## Inimigos
| Encontro | Inimigo | Vida | Ataque | Defesa | Decisão |
|---|---|---|---|---|---|
| 1 | Gruk | 80 | 16 | 5 | ganha 2 de força por turno; com 10, usa Golpe Brutal |
| 2 | Malakar | 120 | 18 | 10 | usa Explosão Arcana uma única vez, abaixo de metade da vida |
| 3 | O Destruidor | 140 | 20 | 11 | ganha 3 de força por turno; com 10, usa Escudo das Trevas |

O especial dos três inimigos causa 2 x ataque (antes da defesa).

## Dano e cura
- No inimigo: `dano = máximo(0, ataque do jogador - defesa do inimigo)`.
- No jogador: `dano = máximo(0, ataque do inimigo - defesa)`.
- Defendendo: o dano que passaria é dividido por 2 (divisão inteira) e a defesa expira.
- A vida fica entre 0 e 100. São 3 poções iniciais, cada uma cura até 100.

## Pontuação
`100` (Gruk) + `150` (Malakar) + `200` (O Destruidor). Na vitória soma-se a vida restante arredondada para baixo em múltiplos de 10. Nunca é negativa; o máximo é 550.

## Ranking
Ordem: maior pontuação; empate: menos turnos; depois nome em ordem alfabética.

# Arquivos
A pasta de dados padrão é `dados`, a partir de onde o jogo é iniciado. A escolha feita pelo jogador fica em `config.txt`.

Os arquivos são texto em UTF-8. Partida e ranking têm identificação de versão na primeira linha.

- **Partida:** `GUARDIOES_PARTIDA;1`, seguida de linhas `chave=valor`. Exemplo em `exemplos/partida-exemplo.txt` (use **Carregar Partida** para abrir).
- **Ranking:** `GUARDIOES_RANKING;1`, seguida de linhas `nome;classe;pontos;resultado;turnos`.

**Gravação segura:** o conteúdo vai primeiro para um arquivo temporário na mesma pasta; só depois de gravado ele substitui o destino. Se falhar, o arquivo anterior permanece.

**Carregamento:** arquivo inexistente, de outra versão, incompleto ou incoerente é recusado com mensagem, e a partida atual continua como estava.

# Decisões de modelagem
- Pacotes: `dominio`, `personagens`, `inimigos`, `excecoes` (regras), `persistencia` (arquivos), `telas` (Swing).
- `Personagem` e `Inimigo` são abstratas; cada subclasse define seu comportamento (polimorfismo).
- `Partida` é composta por inventário, inimigos e combate.
- As regras não dependem de Swing, por isso podem ser testadas.
- O jogo avança só pelos eventos dos botões, sem threads ou temporizadores.
- Exceções próprias separam ação inválida, dados inválidos e falha de arquivo.

Diagrama em `diagrama/diagrama-classes.png`.

# Testes
Pacote `src/testes`. No Eclipse: botão direito em `testes` > Run As > JUnit Test. Se o JUnit não for encontrado: Build Path > Add Libraries > JUnit > JUnit 5. Os casos 1 a 10 do enunciado estão em `CasosObrigatoriosTest`.

# Documentação
Abra `doc/index.html`.

**Gerar o Javadoc de novo:** Project > Generate Javadoc; selecione os pacotes (menos `testes`) e o destino `doc`.

**Gerar o jar de novo:** File > Export > Java > JAR file; marque `src` (desmarque `testes`), nome `GuardioesDaReliquia.jar`; avance até a última tela e escolha a Main class `principal.Main`.
