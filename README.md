# ⚔️ Guardiões Da Relíquia #
Um RPG de fantasia com batalhas estratégicas por turnos, personagens com habilidades únicas e a missão de recuperar a relíquia.

# Sobre o projeto 

Guardiões da Relíquia é um jogo de RPG desenvolvido em Java como Trabalho Final da disciplina de Programação Orientada a Objetos, na Universidade Regional de Blumenau (FURB).
No jogo, o jogador assume o papel de um herói e precisa enfrentar uma sequência de adversários em batalhas por turnos. Antes de iniciar a aventura, é possível escolher um nome e uma classe para o personagem, cada uma com suas próprias características e habilidades.
A jornada é composta por três encontros consecutivos. Para alcançar a vitória, será necessário utilizar estratégias, administrar os pontos de vida e aproveitar as habilidades especiais de cada personagem.

# Como executar

Requisito: Java 11 ou superior (JDK).

1. No Eclipse: File > Import > Existing Projects into Workspace e selecione a pasta do projeto.
2. Execute `src/principal/Main.java` como Java Application.

## Salvar e carregar

- Durante o combate, use o botão **Salvar** e escolha o arquivo.
- No menu inicial, use **Carregar Partida** para continuar.

## Testes

Os testes JUnit 5 ficam no pacote `src/testes`. No Eclipse: botão direito no pacote `testes` > Run As > JUnit Test.

O ranking é gravado em `dados/ranking.txt`.

## Executar o .jar

Requer Java 11 ou superior. No Prompt de Comando, dentro da pasta onde está o arquivo:

    java -jar GuardioesDaReliquia.jar

A pasta `dados/` (ranking e partidas salvas) é usada a partir da pasta onde o comando é executado.

## Documentação

Abra `doc/index.html` no navegador.

Para gerar novamente no Eclipse: Project > Generate Javadoc. Para gerar o jar: File > Export > Java > Runnable JAR file.
