# Netherite Supremo (Forge 1.19.2 e 1.20.1)

Mod que deixa a netherite OP e remove o limite de armadura do jogo.

| Recurso | Valor |
|---|---|
| Armadura | capacete 14, peitoral 20, calças 17, botas 13 |
| Teto de armadura | removido (vanilla limita o total a 30; aqui o máximo vira 1024) |
| Queda e explosão | dano zero com o conjunto |
| Qualquer outro dano | reduzido em 97% com o conjunto |
| Voo | voa como no criativo com o conjunto (duplo pulo para ligar), em velocidade ~3x a da aranha do nether montada (~58 blocos/s; correr no ar dobra). Valor em `NETHERITE_FLYING_SPEED` |
| Escudo | flechas quicam e não dão dano, com o som do escudo |
| Efeitos | Resistência ao Fogo, Força II e Resistência IV |
| Espada / machado | 100 / 120 de dano total, Fire Aspect II |
| Espada (efeitos no alvo) | Fraqueza II, Wither II e Lentidão III por 10 segundos |
| Picareta | quebra qualquer bloco instantaneamente |
| Inquebrável | armadura, espada, machado, picareta e pá de netherite |
| Mobs | tudo vale também para mobs que usarem o equipamento (exceto o voo) |

Os efeitos da armadura (voo, escudo, imunidades, -97% e efeitos) ativam com o conjunto
completo (4 peças). Para ativar com qualquer peça, mude `requireFullSet` para `false` no
arquivo `config/netheritesupremo-common.toml`.

Com a Força II o dano sobe +6: espada 106 e machado 126 quando o conjunto está vestido.

Limite da picareta: blocos que o jogo marca como indestrutíveis (bedrock, barreira, etc.)
continuam impossíveis de quebrar no modo survival, porque isso é fixo no jogo.

Os valores e durações dos efeitos da espada ficam no topo de `SupremoEvents.java`.

## Mobs novos (somente Forge 1.20.1)

O Forge 1.19.2 continua na versão 1.1.0, sem os mobs.

### Golem de Netherite (neutro)
- **Invocação:** 4 blocos de netherite em T (dois braços, corpo e pé) e uma abóbora talhada ou
  jack-o'-lantern por cima, colocada por último, igual ao golem de ferro. Vale colocando a abóbora à mão.
- **Atributos:** 1800 de vida, 500 de dano e velocidade 0,45 (corre rápido). Valores no topo de `NetheriteGolem.java`.
- **Imunidades:** efeito e dano de Wither, projéteis (flechas, bolas de fogo, caveiras) e explosões.
- **Não ataca cavaleiros de netherite.**
- **Neutro:** só ataca o jogador se for atacado. Protege aldeões e ataca monstros hostis.
- **Aura de fogo:** partículas de fogo e incendeia monstros hostis (e quem ele está atacando) num raio de 4 blocos.
- **Bolas de fogo:** lança salvas de 5 bolas de fogo (120 de dano cada, mais Wither III por 30 s e Lentidão III por 45 s) em alvos entre 6 e 24 blocos.
  As bolas de fogo não acendem blocos, então não queimam aldeias.
- **Cura golens de ferro feridos** que estiverem por perto.
- **Curar o próprio golem:** botão direito com barra de ouro (+150) ou de netherite (+450).
- **Drop:** 4 blocos de netherite.

### Cavaleiro de Netherite
- **Equipamento:** conjunto completo de netherite e espada de netherite. A armadura não aparece no corpo dele,
  só a skin (a espada na mão aparece).
- **Atributos:** 35 de vida e 1 de dano de mão. O dano real vem da espada.
- **Neutro com jogadores:** só revida se for atacado. Ataca qualquer criatura hostil (menos outros cavaleiros).
- **Escala blocos** como uma aranha.
- **Spawn:** natural dentro da área de fortalezas do Nether e bastiões (modificador de bioma do Nether + checagem de estrutura no código). Dentro dos corredores da fortaleza o jogo usa a lista de mobs própria dela, então ele aparece mais no entorno e nos bastiões.
- **Grupos de dez:** nasce em grupo de 10 e os selvagens ficam perto uns dos outros. Se um deles for atacado (por mob ou jogador),
  o grupo inteiro por perto ataca o agressor. Existe no máximo um grupo selvagem por mundo; não somem por distância.
  Quando todos morrem, outro grupo pode nascer. Para nunca mais nascer, mude `knightRespawnsAfterDeath` para `false`
  em `config/netheritesupremo-common.toml`. Ovos de geração e `/summon` não têm essa trava.
- **Domesticar:** botão direito com **bloco de esmeralda ou de ferro** (gasta 1, sempre funciona). Domesticado, nunca ataca jogadores,
  segue o dono, defende o dono de mobs e deixa de contar como parte do grupo selvagem.
- **Rivalidade:** cavaleiros domesticados e selvagens atacam uns aos outros (mas nunca outro do mesmo lado).
- **Parado/seguindo:** dono com a mão vazia clica no cavaleiro domesticado para alternar entre **parado** (não anda nem ataca, como um lobo sentado) e seguindo.
- **Aranhas do nether:** cavaleiros nunca atacam aranhas do nether. Cerca de 1 em cada 4 cavaleiros selvagens já nasce montado
  numa aranha do nether selvagem. Com os dois domesticados, o dono **agachado + mão vazia** clica no cavaleiro (ele monta na aranha
  domesticada mais próxima, ou desmonta se já estiver montado) ou na aranha (o cavaleiro mais próximo monta nela).
  A aranha domesticada que carrega um cavaleiro segue o dono.
- **Skin:** `assets/netheritesupremo/textures/entity/netherite_knight.png` (modelo clássico, braços de 4 pixels).

### Necromante (boss)
- **Atributos:** 195 de vida e 55,5 de dano. Barra de boss roxa.
- **Voa e atravessa paredes**, usando o modelo de esqueleto com a textura `textures/entity/necromancer.png`.
- **Invoca esqueletos** com armadura de diamante encantada e arco ou espada de diamante encantados (somem após 90 s ou quando ele morre).
- **Cabeças de wither** como projétil (55,5 de dano + Wither II); não destroem blocos.
- **Spawn:** por enquanto só pelo ovo de geração ou `/summon netheritesupremo:necromancer`.

### Aranha do Nether
- **Modelo de aranha** com a textura `textures/entity/nether_spider.png`, 30% maior (hitbox e tamanho). Filhote tem metade do tamanho.
- **Atributos:** 65 de vida, dano de 6 a 12 (sorteado a cada ataque), velocidade 0,45 (cavalos chegam a 0,34).
- **Imune a fogo e explosões.** Escala paredes. Solta bolas de fogo (6 a 12 de dano, não acendem blocos) entre 5 e 18 blocos.
- **Hostil:** ataca jogadores, piglins e zoglins. Spawna **só na Floresta Carmesim**, em bandos de 3 ou 4 (modificador de bioma `add_nether_spider.json`, peso 10).
- **Montada:** solta bolas de fogo sozinha no mob que o dono atacou por último, ou no hostil/piglin/zoglin mais próximo à vista, e escala paredes com o dono em cima.
- **Domar:** botão direito com barra de ouro (1 chance em 3 por barra). Domada, não ataca mais jogadores (continua atacando piglins). Barra de ouro também cura 10 de vida.
- **Montaria:** o dono clica com a mão vazia para montar (agachar desmonta). Anda e escala paredes montada.
- **Reprodução:** o dono dá fungo carmesim ou distorcido a uma aranha domada adulta; ela procura outra aranha do nether apaixonada ou qualquer outra aranha (comum, das cavernas...) e gera um **filhote passivo** (já domado, cresce em 20 min). Intervalo de 5 min.
- **Drops:** linha e pepitas de ouro.

### Zumbi Dourado
- Modelo de zumbi com a textura `textures/entity/golden_zombie.png`. Mesma IA do zumbi comum (queima ao sol, chama reforços, infecta aldeões).
- **Atributos:** 27 de vida, 8 de dano e velocidade 0,30 (zumbi comum: 0,23). Não vira afogado na água.
- **Drop:** 1 a 2 blocos de ouro.
- **Spawn:** por enquanto só pelo ovo de geração ou `/summon netheritesupremo:golden_zombie`.

Os cinco mobs têm ovo de geração na aba de ovos do modo criativo.

## Proteção contra golpe fatal (jogadores)
Com a armadura de netherite completa, um único golpe que mataria o jogador de uma vez (dano final, já depois da armadura,
maior ou igual à vida atual **e** à metade da vida máxima) é **anulado**, com som de escudo e aviso na barra de ação.
Não vale para mobs, nem para vazio e `/kill`. Desligue com `lethalHitProtection = false` em `config/netheritesupremo-common.toml`.

## Encantamentos multiplicadores (somente Forge 1.20.1)
- **Multiplicador 2x / 4x / 8x / 16x** (`netheritesupremo:multiplier_2x`, `_4x`, `_8x`, `_16x`): multiplicam os atributos do item
  (armadura, resistência da armadura, dano de ataque, resistência a repulsão...) e a velocidade de mineração.
  Valem em armaduras, ferramentas e armas. A velocidade de ataque não é multiplicada (ficaria negativa).
- **Como obter:** o **Necromante** dropa um livro com o 2x. Na bigorna, **2x + 2x = 4x** e **4x + 4x = 8x** e **8x + 8x = 16x** (livro com livro,
  ou item encantado + livro; custa 10, 20 e 39 níveis). Não aparecem na mesa de encantamento nem em baús.
- Só um multiplicador por item. Para pegar pelo criativo: `/give @s enchanted_book{StoredEnchantments:[{id:"netheritesupremo:multiplier_8x",lvl:1s}]}`.
- Os tetos de armadura e de resistência da armadura foram removidos para os valores multiplicados valerem.

## Instalar (para amigos)
- Use **somente** o jar `netherite-supremo-forge-1.20.1-<versão>.jar` (o do 1.19.2 está congelado e quase vazio).
- Precisa de **Minecraft 1.20.1**, **Forge 47.1.0 ou mais novo** e **Java 17**. Coloque o jar na pasta `mods`.
- Se o jogo fechar ou der erro, envie `logs/latest.log` (ou o arquivo em `crash-reports`) para o autor.

## Compilar

### Opção 1: GitHub Actions (sem instalar nada)
1. A cada push na branch `main`, o workflow **Build mods** compila as duas versões.
2. Quando termina, ele publica uma **Release** (aba Releases) com os dois `.jar`:
   `netherite-supremo-forge-1.19.2-<versão>.jar` e `netherite-supremo-forge-1.20.1-<versão>.jar`.

### Opção 2: no seu computador
Precisa do JDK 17. Dentro de `forge-1.20.1` ou `forge-1.19.2`:

```
./gradlew build        (Windows: gradlew.bat build)
```

O `.jar` sai em `build/libs/`.

## Instalar
Coloque o `.jar` na pasta `mods` do Forge, no cliente e no servidor. Se você estava usando o
datapack anterior, remova-o: o mod faz o mesmo trabalho e mais.

## Versões usadas
- 1.20.1: Forge 47.1.0, ForgeGradle 6, Gradle 8.1.1
- 1.19.2: Forge 43.2.0, ForgeGradle 5, Gradle 7.6.4

## Estruturas: Vila Umbral e Castelo Umbral (1.20.1)

Estruturas do datapack "Vila Umbral" agora geram naturalmente (vila + castelo juntos, lado a lado (castelo a 8 blocos da vila)):
- **Planícies** (`plains`, `sunflower_plains`): muito raras (spacing 100 / separation 50 chunks).
- **Nether** (qualquer bioma do Nether): raras (spacing 60 / separation 30 chunks).
- Teste manual: `/place structure netheritesupremo:umbral_plains` ou `netheritesupremo:umbral_nether`.

### Moradores da Vila Umbral e mercadores (1.20.1)
- A estrutura nasce com **3 golens de netherite**, **10 cavaleiros de netherite** e **2 Mercadores Umbral**.
- **Mercador Umbral**: mesma aparência do mercador viajante, não desaparece, fica perto de onde nasceu e vende as melhores trocas (livros e equipamentos de diamante totalmente encantados, maçã dourada encantada, totem, elytra, sinalizador...). Único item de netherite à venda: o **peitoral** (encantado). Ovo de geração na aba de ovos.
- **Mercador viajante melhorado**: preços das trocas normais pela metade, trocas extras boas e o **Mapa Umbral** (64 esmeraldas), que aponta para a Vila Umbral mais próxima (a busca é feita ao aparecer o mercador).
- Planícies agora usam spacing 64 / separation 32 (antes 100/50) para o mapa conseguir achar uma vila.

## Robô (1.20.1)
- 150 de vida, ataque 25 (golem de ferro: 15), imune a projéteis e a dano de queda, **voa** e dispara **lasers** (raio que atravessa e fere inimigos na linha, 12 de dano, alcance 28).
- Neutro como o golem de ferro: protege quem o construiu, ataca monstros hostis (menos creepers e cavaleiros de netherite) e revida se for atacado.
- **Invocação:** bloco de ferro no chão, sinalizador em cima, dois blocos de diamante nos lados do sinalizador (em T) e uma abóbora talhada por último na cabeça.
- Três skins (sorteadas ao nascer). Dropa ferro e diamante. **Só nasce pela construção** (sem ovo de geração e sem spawn natural).

## Netherite Bomb-Robot e Netherbot (1.20.1, hostis, Nether)
Ambos são **imunes a fogo, explosões e projéteis** (e a dano de queda).
- **Netherite Bomb-Robot**: 45 de vida, 15 de dano, muito rápido, voa (chama azul nas costas ao voar), solta projéteis explosivos e, **ao morrer, explode com força 30** (10x um creeper). Configurável em `bombRobotDestroysBlocks` (false = só dano, sem destruir blocos). Spawn natural no Nether.
- **Netherbot (mini boss)**: 666 de vida, 66 de dano, lasers de 45, voa (aura de fogo normal), invoca bomb-robots durante a luta e tem um **totem da imortalidade**: na primeira morte recupera toda a vida e fica mais forte (+50% dano, +20% velocidade, lasers 67) e mais resistente (armadura e Resistência II). Muito raro no Nether; dropa netherite, diamantes, estrela do Nether e totem.
- Ambos têm ovo de geração na aba de ovos.

## Netherite Robot Rainbow Boss e Joia Colorida (1.20.1)
- **Boss** (`netherite_robot_rainbow_boss`, ovo de geração na aba de ovos; sem spawn natural): 4500 de vida, 150 de dano, **imune a projéteis, fogo e explosões**, voa (aura de fogo), lasers de 150, bolas de fogo explosivas, **explosão de força 225 (75x um creeper)** carregada por 3 s a cada ~30 s, quebra blocos, **agarra quem ataca e desfere vários golpes** antes de arremessar, invoca **2 netherbots + 10 bomb-robots** (uma onda no início e outra depois do totem) e tem um **totem da imortalidade** (cura total + Força III + Resistência II).
- Drops: 2 estrelas do Nether, 4 totens, 7 maçãs douradas encantadas e a **Joia Colorida**.
- **Joia Colorida**: segurando dá Resistência 5 e Visão Noturna; botão direito solta uma explosão 75x creeper onde você mira (até 100 blocos, recarga 30 s). Com Resistência 5 o usuário fica imune à própria explosão.
- Config: `rainbowExplosionPower` (padrão 225) e `rainbowDestroysBlocks`. Explosões desse tamanho destroem uma área enorme e podem travar o jogo; diminua a força se precisar.

## Precursor (boss, 1.20.1)
- 20.000 de vida, 1.500 de dano, **voa, nada e atravessa paredes**, quebra qualquer bloco (até bedrock, sem drops), **imune a explosões e projéteis** (também a queda e sufocamento; fogo o fere).
- Ataques: salva de lasers (500 de dano cada, um no alvo, vários espalhados e um em cada outro jogador), 3 explosões fortes (força 10) sobre o alvo, **maldição dos guardiões** (Fraqueza II + Fadiga de Mineração III e o efeito do guardião ancião) e invocação de guardiões e guardiões anciões.
- **Cinco totens da imortalidade**: cada um recupera toda a vida (6 "vidas" no total).
- Dropa 4 estrelas do Nether, 5 totens e 16 lingotes de netherite. Só nasce por ovo de geração ou `/summon netheritesupremo:precursor`.
- Config: `precursorDestroysBlocks` (false = só dano, sem destruir blocos).

## Núcleo do Precursor (1.20.1)
- Só é obtido matando o **Precursor** (drop garantido). Item `netheritesupremo:precursor_core`.
- **Segurando** (qualquer mão): Força VI e Health Boost 40 (+160 de vida extra).
- **Tecla K** (configurável em Controles > Netherite Supremo) com o item na mão: liga/desliga **atravessar paredes** (sem colisão e voando; ao desligar dentro de um bloco você continua sem colisão até sair, para não sufocar).
- O boss Rainbow dropa a Joia Colorida (já estava no loot; agora coberto por teste).

## Lula Brilhante Gigante (boss, 1.20.1)
- Lula brilhante enorme (modelo e textura da lula brilhante do jogo, ~4,5x), 700 de vida. Lança **tinta brilhante** (projétil de 10,7 de dano, Brilho + Cegueira rápida) e, a cada 6 tiros, uma rajada de 5. De perto bate com os tentáculos.
- **Spawn:** só em oceano fundo e cavernas subaquáticas grandes (bolsão de água ~7x7x7, bem abaixo do nível do mar), bem raro. **Só existe um por vez** (não nasce outro enquanto houver um carregado na dimensão). Também por ovo de geração ou `/summon netheritesupremo:giant_glow_squid`.
- **Drops:** 8–16 blocos de diamante, 64–128 tinta brilhante e o **Ovo de Lula Brilhante Gigante**.
- **Ovo:** coloque dentro d'água; amadurece (3 etapas) e choca um **filhote domesticado** do jogador mais próximo (até 32 blocos). Fora da água não amadurece.
- **Filhote:** triplo das estatísticas do boss (2100 de vida, 32,1 de dano de tinta, 60 de dano corpo a corpo), segue o dono, ataca monstros e é **montaria** (clique direito; W/S para nadar para onde você olha; Shift desce). Filhote sem dono pode ser domesticado com tinta brilhante.

- **Robô:** além da construção (bloco de ferro + sinalizador + diamante + abóbora), voltou o ovo de geração (aba de ovos).

## Katana, Shuriken e Kunai (1.20.1)
- **Katana**: 17 de dano, velocidade de ataque 3,0, durabilidade 2500 (diamante: 1561), **dobro de dano em bosses** (tag `forge:bosses`, que inclui os bosses do mod, Warden e Ancião Guardião).
- **Shuriken**: 6,5 de dano na mão; botão direito **arremessa** (consome uma; dano de 1x a 3x, ou seja 6,5 a 19,5). Se cair num bloco, 60% de chance de poder ser recolhida. Empilha até 16.
- **Kunai**: 8 de dano, ataque rápido; na mão principal dá **velocidade 1,75x** e, com ele em qualquer mão, **pulo duplo** (aperte espaço de novo no ar).
- Receitas: katana = 2 lingotes de netherite empilhados sobre um graveto, shuriken = ferro em cruz com fragmento de netherite no centro (4), kunai = lingote de netherite + graveto. Todos na aba Combate do criativo.

## Ninja (1.20.1)
- Mob **neutro** que spawna em **Cherry Grove** (bandos de 1 a 3). 50 de vida, **7 ou 12 de dano** (sorteado por ninja, fixo mesmo segurando a arma) e **armadura de ferro invisível** com Proteção III, Inquebrável III (e Peso Pena IV nas botas). Cada ninja nasce com **katana**, **kunai** (fica mais rápido, como o item) ou **shurikens** (arremessa de 4 a 16 blocos; cada shuriken dá o mesmo dano do ninja).
- Só ataca se for atacado; ao ser ferido, chama os outros ninjas por perto.
- Drops: 1–3 shurikens, 1–4 pepitas de ferro, 6% de chance de kunai e 4% de katana. Ovo de geração na aba de ovos.

## Samurai (boss, 1.20.1)
- Spawna em **Cherry Grove**, **um só por vez** (não nasce outro enquanto houver um carregado na dimensão). 250 de vida, **15 de dano que aumenta com a vida perdida (até 45 quase morto)**, katana, **armadura de diamante completa invisível**.
- **Chama ninjas** (2, ou 3 abaixo de metade da vida; até 6 por perto) e arremessa **salvas de 5 shurikens** (10 de dano cada) de 5 a 20 blocos.
- Drops: katana, kunai, 16–32 shurikens e 6–12 diamantes. Ovo de geração na aba de ovos; barra de boss.

## Ladrão (1.20.1)
- Mob hostil que **só aparece à noite**, ao ar livre no Overworld, **em bandos de 3 a 5**; de dia, sem ter roubado nada, ele some. 15 de vida, velocidade 0,32 (mais rápido que o jogador), **espada de madeira ou de pedra**; 3 skins (sorteada por ladrão). Ataca jogadores e aldeões e chama os outros ladrões quando é ferido.
- **Rouba:** ao acertar, 50% de chance de roubar **metade de uma pilha** do inventário de um jogador (ou do inventário de aldeões, ou o equipamento de outro mob, como a arma de um esqueleto) e foge por ~10 s. **O que ele roubou cai quando ele morre.**
- Drops: esmeraldas, lingotes ou pepitas de ouro e, raramente (4%), 1 diamante. Ovo de geração na aba de ovos.

## Aldeão Precursor (1.20.1)
- Variante **neutra e mais fraca do Precursor**, com 3 skins sorteadas. 750 de vida, 25 de dano, **vive na água (nada em 3D) e na terra**. Nasce em rios (grupos de 2 a 4) e pelo ovo de geração.
- **Defesa:** ao ver uma ameaça (monstro hostil) ou ser atacado, **chama 2 robôs** (até 6 por perto, a cada 15 s) que atacam o alvo; se for atacado, **todos da espécie num raio de 48 blocos** também vão atrás do agressor.
- **Trocas** (como um aldeão; reabastecem a cada ~5 min): a moeda é **ferro e diamante**. Ferro: comida, maçã dourada, flechas, **shurikens**, **kunai**, escudo, peitoral e espada de ferro encantados, pérolas. Diamante: garrafas de XP, livros (Inquebrável III, Remendo), espada, picareta e peitoral de diamante encantados, **katana**, totem, élitro e **ovo de geração do Robô**.
- Drops: 4–10 esmeraldas, 1–3 diamantes e 4–12 ferros.

## Obsidiana (1.20.1)
- **Barra de obsidiana** (4 obsidianas em quadrado) e, com ela, **espada, machado, picareta, pá, enxada, capacete, peitoral, calças e botas** (receitas iguais às vanilla).
- Ferramentas: durabilidade 2400 (diamante 1561), nível de diamante. **Espada 32 de dano** e **machado 34** (mais lento); picareta 10, pá 9,5, enxada 6.
- Armadura: 46 de armadura no conjunto (9/16/13/8, melhor peça a peça que a Armadura de Fusão: 5/14/11/5) + 5 de resistência da armadura + resistência a repulsão; durabilidade 660/960/900/780 (a da fusão: 528/768/720/624), encantabilidade 20. **Conjunto completo = imunidade a explosões.** Mais forte que o diamante, mais fraca que o netherite do mod.
- Texturas dos itens: as que você enviou. A folha de armadura veio em layout de skin 64x64; as peças foram remapeadas para as duas camadas de armadura do jogo (capacete, peitoral, braços e botas na camada 1; calças e cinto na camada 2).

## Armadura Ninja (1.20.1)
- Capuz, roupa, calças e botas ninja. **Receitas:** couro + pepitas e lingotes de ferro (capuz: LLL/LNL; roupa: LNL/LIL/LLL; calças: LIL/N N/L L; botas: L L/N N).
- Defesa um pouco acima do couro (2/4/3/2 = 11, couro = 7) e durabilidade 12x (couro = 5x).
- **Conjunto completo:** Velocidade III e Pulo IV, e **furtividade**: os mobs quase nunca escolhem você como alvo (só se estiver a menos de 3 blocos ou se você os atacou).
- **Ninjas** largam uma peça aleatória da armadura com 50% de chance. Texturas da armadura: as que você enviou (camada 1 da folha para capuz/roupa/botas, camada 2 montada a partir dela para as calças).

## Armadura de Fusão (ferro + diamante, 1.20.1)
- **Como fazer:** na bancada, coloque **uma peça de ferro e a peça de diamante do mesmo tipo** (ex.: capacete de ferro + capacete de diamante) -> peça de fusão.
- **Atributos = soma das duas:** armadura 5/14/11/5 (= 35; ferro 15 + diamante 20), resistência 2 (a do diamante), durabilidade ferro + diamante (528/768/720/624), encantabilidade 19.
- **Textura:** em cada face, **metade ferro e metade diamante**; as texturas são geradas na hora a partir das armaduras de ferro e de diamante do jogo (acompanha resource packs), e o ícone usa as duas metades dos ícones vanilla.

## Nova receita do lingote de netherite (1.20.1)
- A receita padrão (4 fragmentos + 4 barras de ouro) foi **substituída**: agora é **4 fragmentos de netherite + 3 barras de obsidiana + 1 estrela do Nether** (sem formato fixo; o da imagem funciona). O resto (bloco <-> lingote, melhoria na bancada de ferraria) não muda.

## Árvore Cristalina (1.20.1)
- Novo tipo de árvore com as suas texturas (tronco e tábuas). **Ainda não nasce naturalmente** (não há bioma/spawn configurado), só plantando a **muda** (cresce a feature `netheritesupremo:crystal_tree`) ou com `/place feature netheritesupremo:crystal_tree`.
- Blocos: tronco, madeira, tronco e madeira descascados (machado), tábuas, escada, laje, cerca, portão, botão, placa de pressão, folhas e muda. Receitas das tábuas/escadas etc. **não foram adicionadas** (só pegar no criativo/dropando da árvore); porta, alçapão, placa e barco ficaram de fora por falta de textura.
- Texturas das folhas, da muda e do tronco descascado foram geradas por mim nas cores da árvore.

## Rubi e Olho do Dragão (1.20.1)
- **Rubi** (dropado só pelo Samurai, garantido): botão direito solta um leque de 9 projéteis de rubi (12 de dano cada, recarga de 1 s, não gasta o item).
- **Olho do Dragão** (dropado só pelo Ender Dragon, cai perto do portal ao morrer): segurando dá voo rápido (~26 blocos/s, mais que cavalo), +15 corações e dobra a força (dano de ataque x2). O voo é o voo de criativo acelerado (duplo pulo), não a pose de elytra.
- **Olho do Dragão, portais:** botão direito abre um portal (2x3, dura 30 s) para a dimensão escolhida; agachado + botão direito troca o destino, percorrendo todas as dimensões carregadas no servidor (inclusive de outros mods). No destino aparece um portal de volta. Fora da dimensão do mod só funciona o que o servidor tiver carregado.

## Manopla Suprema (1.20.1)
- Receita sem formato: Olho do Dragão + Rubi + Núcleo do Precursor + Joia Colorida.
- 5000 de dano. Segurando junta os poderes x10: Núcleo (+18 dano, +160 vida) e Olho (+30 vida, força x20, voo 10x mais rápido), Joia (Resistência V, visão noturna, imune a explosões), tecla K atravessa paredes. Botão direito: rajada de 90 projéteis de rubi (120 de dano cada). Agachado: explosão da Joia Colorida onde olha (recarga 30 s). Agachado olhando para baixo: liga/desliga projéteis explosivos (poder 4 cada). Correndo + botão direito: abre portal; agachado olhando para cima: troca a dimensão.
- Cada mob/jogador morto com ela na mão conta um abate; com 100 (`GauntletItem.INFINITE_KILLS`) o dano vira infinito.
- A armadura de netherite completa (a do bônus de conjunto) sofre menos com o dano infinito da Manopla: quem usa ainda toma dano, mas reduzido: 25% da vida máxima por golpe infinito.

## Portais pela tecla R e compatibilidade com Avaritia (1.20.1)
- Com o Olho do Dragão ou a Manopla Suprema na mão: **R** abre o portal; **segurar R e girar o scroll** troca a dimensão (o scroll não troca o item da hotbar enquanto R está apertada). O botão direito não abre mais portais.
- **Avaritia / Re-Avaritia** (detectados pelo nome registrado `avaritia`, sem dependência): a armadura de netherite completa anula o dano das espadas do mod (inclusive o tipo de dano `avaritia:infinity`); a espada de netherite e a Manopla Suprema ferem quem veste armadura do mod, passando a imunidade e a redução dela. A armadura do mod não tem durabilidade, então ela em si não "quebra".

## Plutão com oceano, árvores de cristal e spawns (1.20.1)
- O mod **Sistema Solar** (repositório `mod-de-planetas`) agora tem Plutão com crosta de gelo e **oceanos por baixo**. Árvores de cristal e os spawns de **Aldeão Precursor** e **Robô** ficam neste mod, ligados aos biomas de Plutão por tags opcionais (`netheritesupremo:pluto_biomes`): sem o Sistema Solar instalado, não fazem nada.
- O Robô passou a ser criatura (antes era categoria "misc") para poder nascer em biomas; os Robôs construídos por jogadores continuam iguais.
- O boss de Plutão ainda não existe (futuro).

## Datapack do Sistema Solar e Satélite (1.20.1)
- Os dados do mod **Sistema Solar** (dimensões dos 14 corpos, inclusive Plutão com oceano sob o gelo) agora vêm **dentro deste mod** (`data/sistemasolar`), então não precisa instalar o outro mod/datapack para as dimensões existirem. Se instalar os dois juntos, o conteúdo é o mesmo.
- **Satélite:** estrutura rara que aparece no **oceano** (sobre a água, com pernas de ferro) e nas **ilhas externas do End**. Dentro há um baú com loot e um **portal para Plutão** (bloco `satellite_portal`). Ao entrar, uma plataforma com portal de volta é criada em Plutão; o portal de lá leva de volta ao lugar de onde a pessoa veio (ou ao Overworld).

## Alienígenas aquáticos e animais do Cambriano (1.20.1)
- **Alienígena Aquático** (40 vida, 6 de dano): humanoide que nada e ataca como um afogado, sem tridente; dropa cristais/lascas de prismarinho e raramente um Coração do Mar.
- **Anomalocaris** (160 vida, 16 de dano desde a 1.59.0): predador; nada muito rápido em oceanos profundos, caça peixes, lulas e axolotes, evita jogadores mas ataca se provocado. **Trilobita** (6 vida) e **Opabínia** (14 vida): pacíficos, fogem do jogador.
- Todos nascem **só nos oceanos de Plutão** (dentro d'água, qualquer luz). Os modelos dos animais são feitos em código (corpo segmentado) e as texturas foram geradas por mim, então dá para trocar por texturas suas. Cada um tem ovo de geração.

## Cidades futuristas de Plutão (1.20.1)
- Estrutura **só em Plutão** (biomas Coração de Tombaugh e Terra Escura de Cthulhu), gerada pelo mod em `netheritesupremo:pluto_city`: praça com torre central de vidro e antena, 4 arranha-céus nos cantos com escadas, 8 prédios baixos, ruas com postes de luz, monotrilho elevado em anel e baús com loot (`chests/pluto_city`).
- Moradores fixos: 4 Aldeões Precursores e 2 Robôs em todas as cidades.
- **Boss Precursor:** em cerca de 1 a cada 3 cidades ele já nasce dentro do salão da torre central (não some sozinho).
- As estruturas são geradas por `tools/gerar_cidade.py` (sem texturas novas, só blocos do jogo).

## Spectrite (porte do mod 1.12.2 para 1.20.1)
- O mod original (Spectrite 1.7.1, de Samuel Harbord) é do Minecraft 1.12.2 e não roda no 1.20.1, então portei o essencial **para dentro do nosso mod**: **Gema**, **Minério** (Overworld, y -64 a 16, um pouco mais raro que o diamante; 5 tentativas de veia de até 5 blocos por chunk, metade descartada se exposta ao ar; brilha), **Bloco**, **Armadura** (4 peças) e **Ferramentas** em duas linhas como no original: *Diamond Spectrite* (cabo de graveto; 2400 de durabilidade, eficiência 10, dano +6) e *Spectrite* "special" (cabo de Bastão de Spectrite, o mais forte; 3600 de durabilidade, eficiência 12, dano +10), com as texturas animadas do mod original (a armadura vestida usa um quadro fixo, o jogo não anima armadura).
- **Armadura de Spectrite:** levemente melhor que a de Fusão: defesa 6/15/12/6 (Fusão 5/14/11/5), dureza 3 (Fusão 2), durabilidade x50 (Fusão x48), encantabilidade 22 (Fusão 19). Craft: gemas no formato de armadura normal.
- Não portados (por enquanto): chefes, estruturas, baús, bigorna, fogo/fluido de Spectrite, arcos, flechas e demais itens do mod original.

### Efeitos do Spectrite (1.42.0)
- **Armadura:** cada peça aumenta a vida máxima, como no mod original (capacete +4, peitoral +8, calça +6, botas +2 = **+20 de vida, 10 corações**). Com o **set completo** e a fome não zerada: Velocidade I, Força II, Resistência II e Resistência ao Fogo (renovados sozinhos, sem partículas).
- **Espadas de Spectrite** (as duas): ao acertar, soltam uma **explosão colorida** (esfera de partículas em ciclo do arco-íris + fagulhas) que fere os outros seres em volta sem destruir blocos nem ferir você: 12 de dano em 5 blocos na espada Spectrite (special) e 8 em 4 blocos na de Diamante-Spectrite.
- No mod original esses efeitos são ligados a uma poção própria de Resistência de Spectrite e a orbes; não portei as orbes, então usei efeitos do próprio jogo.

## Laboratório de Robôs (1.20.1)
- Estrutura grande (47x47) que aparece no **Overworld** (florestas, planícies, montanhas, desertos, etc.; não em oceano) e no **Nether**: um pavilhão na superfície com escada para **4 andares subterrâneos** de dungeon, gerada por `tools/gerar_laboratorio.py`.
- **Andar 1 e 2 (fáceis):** só Robôs Bomba (8 e 12). **Andar 3 (médio):** 12 Netherbots. **Andar 4 (difícil):** o **Rainbow Bot** (chefe) no salão central + 6 Netherbots. Cada andar tem 4 salas, um salão em cruz e escadas em cantos opostos, então é preciso atravessar o andar.
- Baús com loot por dificuldade (`chests/robot_lab_easy`, `_medium`, `_hard`). No Nether a entrada (pavilhão) pode estar dentro de rocha: é preciso cavar ou achar uma caverna.

## Invasão alienígena (1.20.1)
- **Gatilhos** (chance de começar uma invasão): matar um **Guardião ou Guardião Ancião 10%**, **entrar em Plutão 30%**, matar um **Aldeão Precursor 60%**, matar um **boss Precursor 100%**. Ao sortear, o jogador recebe um aviso e a invasão começa em 30 segundos (se ele estiver no Overworld; senão espera ele voltar).
- **A invasão** tem 6 ondas de **robôs hostis reforçados** (Robôs Bomba e Netherbots com o dobro de vida e +50% de dano), **Soldados Precursores** (infantaria que atira laser) e **Naves Espaciais** (até 3, orbitam o alvo e disparam lasers explosivos que destroem casas, respeitando `mobGriefing`). Ao fim das ondas surge o **boss Precursor**.
- **Alienígenas vencem** se matarem **todos os aldeões da vila** (os que estavam num raio de 80 blocos quando a invasão começou) **e** matarem o jogador **3 vezes** durante a invasão. Aí passam a surgir **Aldeões Precursores nas vilas** e **cidades futuristas** (até 5, uma por vez, a 180-280 blocos do jogador).
- **Se perderem** (boss morto ou tempo esgotado): os invasores somem e deixam um **baú de oferta de paz** (netherite, maçãs douradas encantadas, totens, estrelas do Nether, armadura/espada/picareta de netherite encantadas, etc.) perto da casa do jogador (cama, ou onde a invasão começou).
- Soldados e naves têm ovo de geração. O boss da invasão não dispara um novo sorteio enquanto ela estiver ativa. Desligue tudo com `invasionEnabled=false` na config.
- Comandos de operador: `/invasion start|stop|win|lose|reset|status|city x z|peace x y z|test x z`.

### Aliados alienígenas, soldados e híbridos (1.45.0)
- **Aliados:** Robôs (todas as variantes), Robôs Bomba, Netherbots, Rainbow Bot, Precursor, Soldados Precursores, Naves e Aldeões Precursores **não se atacam** nem se ferem (lasers, explosões e golpes), e nenhum escolhe o outro como alvo.
- **Aldeão Precursor** ficou mais fraco que o Soldado: 100 de vida, 10 de dano, armadura 4 (Soldado: 150 de vida, 22 de dano, armadura 12).
- **Soldados Precursores** atacam **primeiro os bosses** (tag `forge:bosses`, exceto aliados), depois **saqueadores (pillagers, vindicators, evokers, ravagers) e piglins**, depois jogadores e aldeões normais.
- **Aldeão Híbrido:** um Aldeão Precursor e um aldeão normal adultos lado a lado (5 blocos) têm 50% de chance a cada 5 s de gerar um filhote híbrido (recarga de 5 min). O híbrido tem 50 de vida e 5 de dano, as mesmas trocas e textura própria (gerada por mim).
- **Depois que os alienígenas vencem:** perto de cada jogador a população de Precursores (híbridos incluídos) é mantida em cerca do **dobro** da de aldeões normais (+2, mínimo 4, máximo 40).

### Mods incorporados (1.46.x)
Os mods **Claude Content** e **Vila de Ferro** agora fazem parte deste mod (mesmo jar, namespace `netheritesupremo`; os IDs mudaram, ex.: `/summon netheritesupremo:mossling`).
- **Claude Content:** Ceifador de Cinzas (boss, invocado com o Selo de Cinzas), Musgolim, Lumiléu, Colosso de Musgo (guardião do Altar das Raízes), Espreitador de Brasa, armadura de Brasa (bônus de conjunto), Núcleo Enraizado, Broto Antigo, Altar das Raízes, Santuário das Raízes (estrutura em florestas) e uma aba própria no criativo.
- **Vila de Ferro:** Villager Guerreiro (neutro, espada ou arco, nada 4x mais rápido), Chefe Villager (invoca guerreiros e golems, totem, equipamento de diamante) e o Filhote do Chefe (pet leal ao jogador, cresce com o tempo). Vilas ganham um Chefe e guerreiros quando o jogador chega perto; ao derrotar o Chefe sai a conquista "Fim do Chefe da Vila".

### Invocador do Necromante e Rei Esqueleto (1.48.0)
- **Invocador do Necromante:** clique em um bloco para invocar o Necromante (consome o item). Receita (3x3): `carvão | estrela do Nether | carvão` / `obsidiana | Selo de Cinzas | obsidiana` / `osso | Núcleo Enraizado | osso`.
- **Rei Esqueleto (boss, só por ovo de geração):** esqueleto 60% maior que um jogador, de coroa dourada, **7500 de vida e 100 de dano**, imune a fogo e a Wither. Invoca as três variantes (esqueleto, stray e wither) com **armadura e espada de Spectrite** (até 9 vivos, somem em 2 min, sem drops) e arremessa **bolas de fogo** e **cabeças de wither** (50% do dano dele, sem quebrar blocos).
- **Fase 2 (metade da vida):** invoca **dois Necromantes** (sem drops), causa **3x mais dano** (300) e recebe **1/3 do dano**. A barra de boss fica vermelha.
- Drops: 2–3 estrelas do Nether, 6–12 gemas de Spectrite, 3–6 blocos de diamante, 2–4 maçãs douradas encantadas, 1–2 totens e blocos de osso. Está na tag `forge:bosses`.

### Steve Vermelho e a Terra Negra (1.49.0)
- **Steve Vermelho:** modelo de jogador com a skin que você enviou. **20 de vida e 550 de dano**, **neutro** (só revida se atacado). É **muito raro** de achar: tem o menor peso de spawn possível no Overworld, só 1 em 4 das tentativas passa e nasce sozinho. Também tem ovo de geração.
- **Quem o matar** (jogador ou mob) é **teletransportado para a Terra Negra** (`netheritesupremo:black_realm`), nas mesmas coordenadas x/z (procura um ponto seguro perto).
- **Terra Negra:** sempre noite, céu preto, terra preta (`Terra Preta`), subsolo de blackstone, **árvores sem folhas** bem separadas (troncos de carvalho-escuro bifurcados, ~1 a cada 2 chunks), **rios e lagos de Líquido Negro** e **ruínas abandonadas e quebradas** (casa, torre e salão em ruínas, com baús de pouca coisa). **Não há mobs** na dimensão (nada nasce lá; só quem foi levado para dentro). **Sons estranhos** aleatórios (gemidos graves, sussurros invertidos, arranhões metálicos, batidas de coração, lamentos distantes, feitos por mim em `tools/gerar_sons_estranhos.py`) somados ao zumbido do Soul Sand Valley e aos ruídos de caverna; sem luz ambiente.
- **Líquido Negro:** causa 8 de dano a cada meio segundo, Lentidão IV, **puxa para o fundo** (não dá para nadar para cima) e afoga. Não é água: não apaga fogo, não serve para barcos.
- **Música invertida:** faixa sombria **sintetizada por mim e tocada de trás para frente** (`tools/gerar_musica.py`), que toca na dimensão.
- **Sair:** morrendo você volta ao seu ponto de renascimento. Operadores têm `/blackrealm enter` e `/blackrealm leave`.

### Old Gun, esqueletos neutros, Esqueleto Villager, vilas e guerra (1.50.0)
- **Esqueletos neutros:** esqueleto, stray, wither esqueleto, Esqueleto Villager e o Rei só reagem se alguém atacar um deles; aí os esqueletos num raio de 40 blocos (e o Rei) o defendem. Usam a **Old Gun** no lugar do arco: atiram de longe e, de perto, atacam corpo a corpo. Esqueletos invocados pelo Rei ou pelo Necromante continuam hostis, e esqueletos não se ferem entre si.
- **Old Gun:** projétil de **50 a 150 de dano** (aleatório), recarga de **5 segundos**, 250 usos, conserto com barra de ferro. Receita: 3 barras de ferro em cima, pólvora + tábua embaixo à esquerda, tábua no meio (`III / GW. / .W.`). Textura enviada por você.
- **Esqueleto Villager:** esqueleto de terno (textura enviada por você). Pacífico, 30 de vida, revida com a Old Gun. Troca por **pepitas de ferro ou de ouro**, trocas boas (ossos, flechas, pólvora, comida, XP, maçã dourada, pérola, diamante) e vende a **Old Gun por 4 barras de ferro**. Reabastece as trocas a cada ~5 min.
- **Vila de esqueletos:** 9 casas simples e modernas (concreto branco, vidro, telhado liso), **9 esqueletos villagers** (um por casa), **estradas de asfalto** (concreto preto com faixa amarela e calçadas) e uma praça do trono com o **Rei Esqueleto**, calmo enquanto ninguém o atacar. Surge em planícies, savana, deserto, floresta, taiga e tundra (raro: espaçamento de 44 chunks).
- **Guerra:** se um jogador matar o Rei, os esqueletos declaram guerra a até 2 vilas e 1 outpost de pilhagem próximos. Chegam em 4 ondas (esqueleto, stray, wither) com armadura de ferro e a Old Gun. **Só vencem se matarem todos os moradores** (aldeões, golems de ferro, saqueadores); se perderem todos, a guerra acaba e eles somem. Se vencem, o lugar fica **conquistado** e esqueletos e esqueletos villagers passam a surgir lá. Operadores: `/skeletonwar declare|status|stop|reset`.
- Gerador da vila: `tools/gerar_vila_esqueletos.py`.

### Esqueletos mais fortes, guerra montada e Old Gun corpo a corpo (1.51.0)
- **Esqueletos normais:** 45 de vida, armadura de ferro completa (inquebrável, então o sol não os queima nem quebra o capacete) e **vivem em grupos**: nascem em grupos de 3 a 6 e quem fica longe dos outros anda até o esqueleto mais próximo. Strays e wither esqueletos continuam como eram.
- **Guerra:** os atacantes agora vêm montados em **cavalos esqueleto** (só durante a guerra; o cavalo some quando ela termina). Corrigido: em lugar **conquistado** aldeões, golems de ferro, saqueadores, vindicators e evokers **não nascem nem carregam mais** num raio de ~64 blocos, e os que sobrarem são removidos. Os esqueletos que surgem nos lugares conquistados vêm em grupos de 2 a 4 (limite de 12).
- **Old Gun:** a arma em si dá **6 de dano** corpo a corpo; os tiros continuam dando 50 a 150.

### Tanque de guerra (1.52.0)
- **Tanque de Guerra:** 270 de vida, armadura 12, resistente a empurrão e a fogo. Dispara **obuses explosivos de 750 de dano** (raio de 3,5 blocos, a cada ~3,5 s, alcance até 36 blocos) que **não destroem blocos**; não ferem esqueletos, cavalos esqueleto nem outros tanques. Ataca jogadores (fora do criativo) e os moradores das vilas.
- **Nas guerras:** a partir da segunda onda um tanque chega com um esqueleto de tripulante em cima (no máximo 2 ao mesmo tempo). O ataque só termina quando os tanques também forem destruídos. Se os esqueletos vencem, o tanque some e o tripulante fica como morador; se perdem, os dois morrem. Dropa ferro, pólvora e às vezes um bloco de ferro. Também tem ovo de geração.
- **Visual:** modelo próprio (casco, duas esteiras e torre que gira) com **textura que eu pintei por código** (`tools/gerar_tanque.py`), não é arte sua: se quiser outra, é só me mandar.

### Marca de Guerra (1.53.0)
- Quem **matar o Rei Esqueleto** recebe o efeito **Marca de Guerra** (duração infinita, ícone de caveira vermelha). Ela **não some** com leite, `/effect clear` nem morte.
- A guerra **começa quando o jogador marcado chegar a uma vila ou a um outpost de pilhagem**; nesse momento a marca some e os esqueletos atacam aquele lugar (ondas, cavalos e tanques, como antes). Se o lugar já foi atacado ou conquistado, a marca some sem guerra nova.
- Ops: `/skeletonwar mark <jogador>`, `/skeletonwar unmark <jogador>`, `/skeletonwar arrive <x y z>` (simula a chegada); chegar = ficar a até 48 blocos de uma vila ou outpost. O `/skeletonwar declare` antigo continua existindo.
- O ícone do efeito foi pintado por mim por código (`tools/gerar_icone_marca.py`).

### Esqueletos abrem portas e escalam (1.54.0)
- Todos os esqueletos (comum, stray, wither, atacantes de guerra) **abrem portas** e **escalam paredes** como aranhas quando vão atrás de um alvo e batem num muro.

### Tanques atacam moradores (1.54.1)
- Os tanques de guerra miram **aldeões, saqueadores (pillager, vindicator, evoker) e golems de ferro** sem precisar enxergá-los, e a guerra escolhe sempre o mais próximo como alvo.

### Maçãs de netherite, bolo de netherite e armadura adaptativa (1.55.0)
- **Maçã de Netherite:** `NNN / NAN / NNN` (N = lingote de netherite, A = maçã). Efeitos: Regeneração IV 30 s, Absorção X 2 min, Resistência III 5 min, Resistência ao Fogo 5 min, Força II 3 min, Aumento de Vida III 5 min. Sempre dá para comer.
- **Maçã de Netherite Encantada:** `BSB / SAS / BSB` (B = bloco de netherite, S = estrela do Nether, A = maçã de netherite). Brilha. Regeneração V 1 min, Absorção XX 3 min, Resistência IV 10 min, Resistência ao Fogo 10 min, Força III 5 min, Aumento de Vida X 10 min, Velocidade II 5 min.
- **Bolo de Netherite:** `MMM / SAS / NNN` (M = balde de leite, S = açúcar, A = maçã de netherite, N = lingote de netherite). Bolo cinza com **cobertura vermelha**, 7 fatias como o bolo comum; cada fatia dá Regeneração II 15 s, Absorção IV 1 min e Resistência I 1 min (como o bolo comum, só dá para comer com fome).
- **Armadura de netherite adaptativa:** com o conjunto de netherite vestido (jogador, mob ou qualquer um), se por perto (24 blocos) houver um jogador ou mob **que não use o conjunto de netherite** com armadura **superior**, as peças se adaptam: ganham armadura e resistência da armadura para passar a dele, e Resistência/Força sobem acima das dele (Resistência até V, Força até VII). **Só melhora o que a outra armadura tem de superior; contra armaduras iguais ou mais fracas nada muda.** A adaptação fica gravada em cada peça (NBT `NetheriteAdapt`), nunca diminui, aparece na dica do item e tem uma pausa de 5 s entre melhorias. Dois conjuntos de netherite não se adaptam um ao outro (evita uma corrida infinita).
- Texturas de maçãs e bolo **pintadas por mim por código** (`tools/gerar_comidas.py`), não são arte sua.

### Adaptação e encantamentos multiplicadores (1.55.1)
- A adaptação fica gravada nas peças (NBT `NetheriteAdapt`): **continua mesmo depois que o mob/jogador com a armadura superior morre** (ou que você se afasta).
- **Encantamentos 2x, 4x, 8x, 16x** agora também valem para a adaptação: o multiplicador multiplica a armadura e a resistência da armadura adaptadas, e **os efeitos do conjunto escalam**: nível de Força/Resistência × multiplicador (Resistência até V, Força até o limite do jogo). Ao se comparar com outra armadura, o sistema já conta os valores multiplicados.

### Ganso, Galinha de Netherite e Aranha Colossal (1.56.0)
**Não testado no jogo** (só compilação/servidor de teste no CI). Texturas e modelos feitos por mim (IA), não enviados por você.
- **Ganso**: neutro, 10 HP, 3,5 de dano, rápido, planeia ao cair (sem dano de queda). Spawna perto de água (rios, planícies, pântanos, florestas). Sementes domesticam (1/3 de chance; domesticado segue o dono, clique com a mão vazia senta/levanta); pão reproduz. Drop: 3 carnes de frango e 2 penas.
- **Galinha de Netherite**: clique com uma maçã de netherite (ou encantada) numa galinha adulta. 250 HP, 25 de dano, revida. Drop: 25 frangos assados e 1 maçã de netherite. Ovo de spawn no criativo.
- **Aranha Colossal** (mini boss, barra de boss roxa): 450 HP, 50 de dano. Spawna raramente em taigas/pinheiros. Coloca teias no chão e em árvores; quem encosta numa teia dela vira alvo. Tem medo de fogo, tochas, lanternas, fogueiras, lava e de quem segura tocha/isqueiro. Em combate atira teias (lentidão + teia) e agarra o alvo de perto dando 5 golpes. As teias somem quando ela morre.

### Mosquito Gigante e Strongest Zombie (1.57.0)
**Não testado no jogo.** Texturas/modelos feitos por mim (IA).
- **Mosquito Gigante** (do tamanho de um cavalo, voa): 120 HP, 5 de dano na mordida. Ataca qualquer mob (jogadores só se o atacarem) e **gruda** no alvo, chupando 7 de dano por segundo até o alvo morrer. Domestica com carne podre (1/3 de chance). O dono monta (clique direito, voo rápido seguindo para onde olha) e abre o inventário próprio de 27 espaços com Shift + clique direito. Spawna em pântanos.
- **Strongest Zombie**: zumbi grande, 150 HP, 10 de dano, corre e nada rápido, dá grandes saltos, arremessa quem acerta e invoca zumbis para defendê-lo. Spawna raramente (qualquer lugar do overworld, à noite) ou quando um zumbi comum é atingido por um raio. Drop: **Cabeça do Strongest Zombie**.
- **Cabeça**: usável como capacete (clique direito ou no slot). Quando quem a usa é atacado, invoca 3 zumbis defensores (dura 60 s, recarga 15 s) que atacam o agressor e nunca o dono.

### Perseguidor, Besouro Colossal e Fungus (1.58.0)
**Não testado no jogo.** Ideias do GPT; texturas/modelos feitos por mim (IA). Os drops foram escolha minha.
- **Perseguidor** (3 blocos, humanoide magro, braços longos de 3 pontas, pernas invertidas, olhos brancos brilhantes): 120 HP, 12 de dano. Aparece à noite em florestas/taigas e persegue jogadores de longe (alcance 64). Mais rápido que um zumbi. Fica invisível enquanto o alvo está a mais de 24 blocos. Não atravessa água. Ao amanhecer foge e some. Drop: ossos e, às vezes, pérola do fim.
- **Besouro Colossal** (estilo besouro-rinoceronte, chifre grande, 6 patas): 250 HP, 18 de dano. Spawna em cavernas profundas (abaixo de y=0). A carapaça reduz 50% do dano recebido. Ataca qualquer criatura que entre em 18 blocos de onde nasceu e dá investidas que empurram. Drop: ferro e, às vezes, diamante.
- **Fungus** (tronco apodrecido com chapéu de cogumelo, 4 raízes, cogumelos nas costas): 90 HP, 7 de dano. Spawna em pântanos e florestas escuras, ataca principalmente à noite. Esporos causam Lentidão II e Fraqueza (na mordida e em explosão de esporos num raio de 6). Regenera perto de cogumelos gigantes. Drop: cogumelos e farinha de ossos.

### Anomalocaris reformulado e Guardião Ancestral (1.59.0)
**Não testado no jogo.** Ideia do GPT; texturas/modelos feitos por mim (IA).
- **Anomalocaris**: 160 HP, 16 de dano, velocidade de natação bem maior. Spawna também em oceanos profundos. Caça peixes, lulas e axolotes; foge de jogadores, mas se for atacado revida e não foge mais.
- **Guardião Ancestral** (boss, 5 blocos, 4 braços, 2 chifres, rachaduras de magma brilhantes): 1.500 HP, 35 de dano. Nasce adormecido nas profundezas (spawn raríssimo no bioma Deep Dark, abaixo de y=-10; ovo de spawn o cria acordado) e acorda quando um jogador chega a 10 blocos ou ele leva dano. Ataque de impacto em área (raio 7, 21 de dano e arremesso) a cada 5 s, invoca 3 **Guardiões de Pedra** (40 HP, 8 de dano, até 8) a cada 20 s e recebe só 25% do dano de flechas/projéteis. Drops (escolha minha): sucata de netherite, diamantes, obsidiana e bloco de magma.

### Escavador, Autômato e Tartaruga Ancestral (1.60.0)
**Não testado no jogo.** Ideias do GPT; texturas/modelos feitos por mim (IA). Drops e detalhes não especificados foram escolha minha.
- **Escavador** (quadrúpede magro de costas arqueadas, braços compridos, mandíbula que abre muito): 180 HP, 15 de dano. Vive em cavernas (abaixo de y=50, sem céu). Fica parado quando não percebe ninguém; sente jogadores a até 5 blocos e escuta quem se move (andando/correndo, não agachado) até 24 blocos; persegue e esquece após 5 s sem ouvir. Escala paredes. Drop: ossos e ferro bruto.
- **Autômato** (humanoide de placas metálicas, visor azul e núcleo luminoso no peito, 2,5 blocos): neutro, 200 HP, 14 de dano. Aparece em minas abandonadas e portais em ruínas. Domestica com barra de ferro (1/3 de chance; ferro cura 25 quando domesticado). Domesticado segue e protege o dono, atacando esqueletos, zumbis e outros monstros; clique com a mão vazia senta/levanta. Drop: ferro e redstone.
- **Tartaruga Ancestral** (casco enorme escuro com placas ósseas, fósseis e plantas): neutra, 300 HP, 20 de dano (cabeçada que empurra). Vive em rios e oceanos, raro. Nunca ataca primeiro; ao ser ferida se esconde no casco por 3 s (recebe 80% menos dano) e depois revida. Drop: escudos de tartaruga (scute) e ossos. Altura em torno de 1,8 bloco (você pediu 2).

### Escavador mais assustador e Devorador do Nether (1.61.0)
**Não testado no jogo.** Texturas/modelos feitos por mim (IA).
- **Escavador**: pernas reposicionadas (estavam soltas do corpo); agora tem espinhos nas costas, dentes na boca, garras nas mãos, mandíbula maior e pele com veias/costelas.
- **Devorador do Nether** (antigo Guardião Ancestral; só o nome de exibição mudou, o id interno continua `ancient_guardian`): 2.500 HP, 45 de dano, impacto em área de 27, **solta bolas de fogo** (explosão 2, a cada 3 s) e continua invocando Guardiões de Pedra. Com **metade da vida fica mais agressivo**: mais rápido, ataques mais frequentes e 3 bolas de fogo por vez (a barra de vida fica roxa). **Spawna em fortalezas do Nether** (raro, um por vez; o ovo de spawn cria em qualquer lugar). Substitui o spawn antigo no Deep Dark.

### Armadura de obsidiana: efeitos (1.61.1)
**Não testado no jogo.** O conjunto completo de obsidiana agora dá Resistência IV e Força I (além da imunidade a explosões).

### Guardião Ancestral (verdadeiro) e O Abismo (1.62.0)
**Não testado no jogo.** Texturas, modelos e estruturas feitos por mim (IA). Drops, loot e detalhes não especificados foram escolha minha.
- **Guardião Ancestral** (boss, golem de pedra de 7 blocos de altura, cabeça colada ao tronco, braços enormes quase no chão, pernas de camadas de rocha, blocos que flutuam levemente, olhos de fenda dourada e runas brilhantes): 1.500 HP, 35 de dano. Fica adormecido e acorda quando um jogador chega a 10 blocos ou ele leva dano. Impacto em área (raio 7, 21 de dano, arremesso) a cada 5 s, invoca 3 **Guardiões de Pedra** a cada 20 s (até 8) e recebe só 25% do dano de flechas/projéteis. Drops: pedra, blocos de ouro, diamantes, às vezes estrela do Nether e sucata de netherite. Não tem spawn natural solto: vive no **Templo Ancestral**.
- **Templo Ancestral** (estrutura nova, **subterrânea**, rara, em qualquer bioma do overworld, por volta de y=-24): salão com pilares, runas de blackstone dourado, 4 baús, 4 guardiões de pedra de guarda e o Guardião dormindo no centro. Há um poço de 3x3 com escada subindo, mas a entrada **não chega à superfície** (você precisa cavar até ele ou achar por caverna). Use `/locate structure netheritesupremo:ancestral_temple`.
- **O Abismo** (chefe secreto, 8 blocos, massa escura em gaiola aberta com **núcleo roxo que pulsa**, vários olhinhos, 6 tentáculos de tamanhos diferentes): 5.000 HP, 60 de dano. Só existe na **Terra Negra**: nasce adormecido no **Santuário do Abismo** (estrutura rara de lá) e, em qualquer outra dimensão, ele não entra no mundo (nem por ovo/comando). Acorda a 24 blocos.
  - **Tentáculos**: cada um tem alcance e recarga próprios (11,5 a 7 blocos) e escolhe o próprio alvo, 24 de dano e arremesso.
  - **Invoca Crias do Abismo** (endermites roxos de 20 HP, até 12).
  - **3 fases** pela vida: >66% normal; ≤66% mais rápido, tentáculos mais frequentes, invoca mais e dá um **pulso** que puxa todos e escurece a visão; ≤33% ainda mais rápido e o pulso também causa dano. O núcleo pulsa mais rápido a cada fase.
  - Drops: estrelas do Nether, netherite, cacos de eco, ametista, maçã dourada encantada.
- Ovos de spawn: Guardião Ancestral, O Abismo (só funciona na Terra Negra) e Cria do Abismo.

### Wood Stalker (1.63.0)
**Não testado no jogo.** Textura/modelo feitos por mim (IA). Drops (gravetos, tronco de carvalho escuro, 15% diamante) e detalhes não especificados foram escolha minha.
- **Wood Stalker** (magro, 3 blocos, madeira escura com galhos e olhos verde-pálido brilhantes): 125 HP, 25 de dano. Hostil; spawna em florestas e taigas e ataca qualquer mob e jogador.
- **Agarrar e sugar**: ao acertar, 1/3 de chance de agarrar a vítima por até 5 s (recarga 8 s): ela fica presa à frente dele e leva 12 de dano por segundo, que ele recupera como vida.
- **Quebra blocos** (dureza até 5, respeita a regra mobGriefing) quando trava no caminho até o alvo, **escala paredes** e **se abaixa** sob tetos baixos (altura 1,6; automático, mas o pathfinding dele ainda trata túneis de 2 blocos como difíceis).
- **Medo de fogo e água**: foge de fogo, lava, fogueira e água num raio de 3 blocos (e solta quem agarrou).
- **Regenera** perto de árvores, folhas, tábuas, mudas, flores e plantações (até 6 HP por segundo com 6+ blocos num raio de 4).
- **Resistências**: recebe 25% do dano de flechas/projéteis, 25% do dano de queda e **não morre afogado** (mesmo assim ele tem medo de água e foge dela).
- **Domesticável com diamante** (1/3 de chance). Domesticado segue e protege o dono, ataca só monstros; clique vazio senta/levanta; diamante cura 30.

### Correção de crash ao criar mundo (1.63.1)
A 1.63.0 e a 1.62.x com o Wood Stalker travavam ao criar/entrar no mundo: o arquivo de spawn do Wood Stalker tinha um erro (lista de biomas misturando tags, que o Minecraft não aceita). Agora usa uma lista normal de biomas de floresta/taiga. **Não testado no jogo** (o servidor de teste do CI é quem verifica que o mundo carrega).

### Ancient Wood (boss) e Fungus Stalker (1.64.0)
**Não testado no jogo.** Texturas/modelos feitos por mim (IA). Nome "Fungus Stalker", drops, spawn do boss e detalhes não especificados foram escolha minha.
- **Ancient Wood** (boss, 7 blocos, raízes nos braços, flores e cogumelos nos ombros e nas costas): 4.700 HP, 70 de dano. Tem as habilidades do Wood Stalker, só que melhores: agarra por 8 s (50% de chance) e suga 25 por segundo (40 enfurecido) alcançando mais longe, **quebra qualquer bloco** (só não os inquebráveis, como bedrock) numa área de 3x7, escala tudo, regenera 5x mais perto de plantas e **não tem medo** de fogo nem água. Invoca 2 Wood Stalkers a cada 20 s (até 4; 6 enfurecido). Com **metade da vida** fica enfurecido (+30% de dano, mais rápido, sugada mais forte, barra vermelha). Tem um **Totem da Imortalidade**: na primeira vez que morreria revive com metade da vida, regeneração e absorção (não funciona com /kill). Drops: **totem da imortalidade**, troncos escuros, diamantes, cogumelos, maçã dourada. Não se domestica. Spawn natural raríssimo (florestas escuras e taigas antigas, um por região, nunca na geração do mundo); o ovo cria em qualquer lugar.
- **Fungus Stalker** (híbrido: Wood Stalker bípede com 4 pernas, chapéu grande de cogumelo e cogumelos nas costas): **250 HP e 50 de dano** (o dobro de um Wood Stalker). Mantém todas as habilidades do Wood Stalker (agarrar e sugar, quebrar blocos, escalar, agachar, medo de fogo e água, regeneração) e ganha os esporos do Fungus: mordida e nuvem de esporos (a cada 3 s, raio 6) dão Lentidão II e Fraqueza, e regenera também perto de cogumelos.
  - **Cruzamento**: dê uma flor ou um cogumelo a um Wood Stalker e a um Fungus (a menos de ~8 blocos um do outro, em até 1 min) e eles se encontram e nasce um Fungus Stalker. **Spawn natural** raro em florestas, florestas escuras e pântanos.
- **Wood Stalker x Fungus**: Wood Stalkers (e suas variantes) nunca atacam Fungus, e os esporos do Fungus não afetam eles. Raramente, um Wood Stalker selvagem sobe nas costas de um Fungus próximo e fica montado nele (pode descer se tiver medo).

### Hunter (1.65.0)
**Não testado no jogo.** Usa **a skin que você enviou**. Drops e detalhes não especificados foram escolha minha.
- **Hunter** (hostil): 250 HP, 7 de dano base, velocidade 0,26 (cerca de 2x a corrida de um jogador). Mora numa **cabana pequena e isolada** (estrutura rara em florestas e taigas, com cama, baú, fornalha e o Hunter dentro; `/locate structure netheritesupremo:hunter_cabin`) e volta para perto dela quando não tem alvo.
- **Armas**: de longe (mais de ~8 blocos) usa a **Old Gun** (mesmo tiro dela: 50 a 150 de dano, recarga de 5 s); de perto (menos de 5 blocos) troca para uma **espada de diamante com Sharpness VII**. Contando a espada e o Sharpness, o corpo a corpo dele passa bastante de 7.
- **Escala paredes** e **quebra vidro, vidraças, portas e alçapões** que atrapalhem o caminho (respeita mobGriefing).
- **Não desiste do alvo**: persegue sem esquecer e só para quando o alvo morre ou quando outro mob o ataca (aí ele revida nesse mob).
- **Drops**: 1 bloco de spectrite, 4 barras de obsidiana e a **Old Gun encantada** (Unbreaking III, Mending, Sharpness V).

### Hunter mais rápido e nadador; Cavaleiro sem Cabeça (1.66.0)
**Não testado no jogo.** Texturas/modelos feitos por mim (IA). Drops, spawn e detalhes não especificados foram escolha minha.
- **Hunter**: velocidade 0,26 → 0,36 (cerca de 2,8x a corrida de um jogador) e agora **nada rápido** (velocidade de nado 2,5x, não evita água ao perseguir).
- **Cavaleiro sem Cabeça** (boss): esqueleto preto e alto (1,25x) com detalhes verdes brilhantes (costelas, coluna, juntas), **abóbora-lanterna no lugar da cabeça** (a cabeça do esqueleto é escondida) e armadura de obsidiana sem capacete. 2.500 HP. **Espada própria** (Espada do Cavaleiro): 57 de dano e Veneno II por 5 s.
  - **Montado num cavalo esqueleto** (300 HP, rápido, não pode ser montado por jogadores): faz **investidas** (a cada 12 s, se o alvo estiver entre 6 e 30 blocos) que dão 25 de dano e **agarram** o alvo; também agarra de vez em quando no corpo a corpo. Agarrado, o alvo fica preso à frente dele por 3,5 s tomando 10 de dano e Veneno por segundo, e é arremessado no final.
  - **Abóboras explosivas** (a cada ~4 s entre 7 e 30 blocos): explodem (força 2, quebram blocos só se mobGriefing estiver ligado) e dão Veneno II por 5 s num raio de 4.
  - **Corrente**: se o alvo estiver longe (12 a 36 blocos), puxa ele para perto com uma corrente (partículas de corrente) a cada 8 s.
  - **Quebra blocos** de dureza até 10 (não quebra obsidiana nem bedrock) numa área de 3x4 à frente.
  - **Sem montaria**: se o cavalo morrer, ele procura qualquer mob próximo (até 24 blocos; sem chefes) e monta nele, guiando-o até o alvo. Se não houver mob por perto, continua a pé atacando.
  - Spawn natural raríssimo (só à noite, florestas escuras, pântanos e taigas, um por região); o ovo cria em qualquer lugar (já vem montado).
  - **Drops**: a **Espada do Cavaleiro** e um **Filhote do Cavaleiro**, que nasce já **domesticado por quem o matou**.
- **Filhote do Cavaleiro**: 470 HP, 35 de dano, versão pequena (0,6x) com abóbora na cabeça. Age como lobo domesticado: segue o dono, senta/levanta com clique vazio, ataca quem ataca o dono e os monstros. **Troca de armadura sozinho** ao encontrar no chão uma melhor que a atual (ou se o dono der uma armadura na mão); a armadura antiga cai no chão. Osso cura 40 (e doma um filhote selvagem, 1/3 de chance).

### Correção de crash ao spawnar o Cavaleiro sem Cabeça (1.66.1)
O cavalo esqueleto dele usava o renderer vanilla, que só tem textura para os cavalos do jogo e dava erro com o cavalo do mod ao desenhar. Agora usa um renderer próprio com a textura de esqueleto. **Não testado no jogo.** Se ainda travar, mande o arquivo de crash (pasta `crash-reports`).

### Parasitas (1.67.0)
**Não testado no jogo.** Os visuais são **modelos de vanilla com uma camada verde translúcida por cima**, feitos por mim (IA); a skin do Jogador Parasita também é minha (gerada por `tools/gerar_parasitas.py`). Estatísticas, drops, spawn e detalhes não especificados foram escolha minha. Inspirado no mod Scape and Run: Parasites, sem copiar nada dele.
- **Parasita** (verme, 12 HP): spawn natural raro no Overworld (peso baixo, em áreas escuras). Persegue qualquer mob que não seja parasita, **entra nele (o verme some)** e o infecta. Em jogadores só morde (2 de dano), **sem infectar**.
- **Efeito Infestação** (só em mobs que têm versão parasita): dura 5 min, deixa o mob 20% mais lento e tira 1 de vida a cada 3 s. **Se o mob morrer com Infestação, ele é trocado pela sua versão parasita** (sem drops do original; a armadura vai junto).
- **Versões parasitas**: Vaca (40 HP/6 de dano), Porco (30/5), Galinha (12/3), Zumbi (40/8; não queima no sol), Esqueleto (30/6; luta corpo a corpo, sem arco, não queima), Creeper (30; explosão infecta quem estiver perto), Aranha (30/5) e **Jogador Parasita** (60/8). São hostis a tudo que não é parasita, **infectam quem ferem** e dropam podridão/slime (veja os loot tables).
- **Jogador Parasita**: surge quando um **jogador morre para um parasita** (ou para um mob Parasitado). Não há infecção de jogadores além disso.
- **Efeito Parasitado** (só em mobs, e só nos que **não têm versão parasita**, ex.: aldeão, ovelha, husk, vaca de cogumelo): dura 2 min; o mob ganha 20% de velocidade e passa a **caçar e morder tudo que não é parasita, infectando quem acerta** (com Infestação se a vítima tiver versão, ou Parasitado se não tiver). Não afeta jogadores nem parasitas.
- Nunca são infectados: jogadores, parasitas, Ender Dragon, Wither e qualquer mob com mais de 400 HP (chefes).
- Ovos de geração de todos na aba de ovos. Os efeitos têm ícones próprios.

### Novo visual dos infectados e Enderman Parasita (1.67.1)
**Não testado no jogo.** Texturas e espinhos feitos por mim (IA), com as suas 3 imagens como inspiração de estilo (carne vermelha, osso exposto, espinhos e tentáculos saindo das costas); nada foi copiado do mod. Gerados por `tools/gerar_parasitas_visual.py`.
- Todos os infectados (verme, vaca, porco, galinha, zumbi, esqueleto, creeper, aranha) trocam a camada verde por **textura própria de carne, sangue e osso**. O **Jogador Parasita ficou como estava**.
- **Espinhos de carne** nas costas e ombros de zumbi, esqueleto, creeper e enderman (peças fixas: não se mexem com a animação). Vaca, porco, galinha, aranha e verme só têm a textura nova.
- **Enderman Parasita** (80 HP, 12 de dano): preto com veias carmesim e tentáculos longos nas costas. Não pega blocos, caça tudo que não é parasita, infecta quem morde e ainda teletransporta. Enderman comum infestado que morre vira Enderman Parasita. Limitação: os olhos roxos brilhantes continuam sendo a camada vanilla do Enderman.

### Fases dos parasitas, líquido vermelho e Jogador Parasita líder (1.68.0)
**Não testado no jogo.** Interpretações e escolhas minhas estão marcadas abaixo. Texturas das fases e do líquido/balde feitas por mim (IA), geradas por `tools/gerar_parasitas_visual.py` e `tools/gerar_liquido_parasita.py`.
- **Fases por dias do mundo** (contados desde a infecção; dormir e `/time add` contam): **dias 0-5 = fase 1** (como estava), **5-11 = fase 2**, **11 em diante = fase 3** (interpretei "11-22" como "a partir do dia 11").
  - **Fase 2**: vida x1,5, dano x1,4, um pouco mais rápido, mais magro e torto (o modelo é esticado e inclinado) e textura com mais carne. Cura toda a vida ao mudar de fase.
  - **Fase 3**: vida x2,5, dano x2,2, mais rápido ainda, bem mais esticado, curvado e torto, textura mais escura e carnuda.
  - A deformação é **escala + inclinação do modelo vanilla**, não um modelo novo. O dia da infecção passa do mob normal para a versão parasita quando ele vira parasita.
- **Líquido Parasita** (vermelho): nasce em **nascentes dentro de cavernas** (Overworld, y -56 a 40), raras, e só aparece exposto quando uma caverna corta a nascente. **Pega com balde** (Balde de Líquido Parasita, aba de ferramentas). **Todo mob que encosta nele é infectado** (Infestação nos que têm versão parasita, Parasitado nos outros). Jogadores não são infectados.
- **Mudança**: o verme **não nasce mais sozinho**. A infecção começa no líquido; os parasitas continuam espalhando ao ferir (como no pedido original). Ovo de geração ainda existe.
- **Jogador Parasita** (a forma **não muda** nas fases; só fica mais forte e muda o equipamento):
  - **Fase 1**: espada e armadura de ferro (sem capacete). **Fase 2**: armadura de diamante (Proteção III, Inquebrável III) e espada de diamante (Afiação V, Inquebrável III). **Fase 3**: armadura e espada de **obsidiana** e **Old Gun**: usa a arma de fogo quando o alvo está longe (a partir de 8 blocos) e troca para a espada de perto. Os itens são os do mod; o equipamento só é dado ao mudar de fase.
  - **Vê jogadores de longe** (alcance 96 blocos, sem precisar de linha de visão) e **foca em jogadores**.
  - **Tocaia**: segue o jogador a 12-22 blocos sem atacar; ataca de repente depois de 20-50 s, ou se for ferido, se o jogador estiver com 4 corações ou menos, dormindo ou a menos de 6 blocos. Ataca por 60 s e volta a espreitar.
  - **Coloca blocos** (cobblestone): sobe em pilar se o alvo está no alto e faz ponte sobre buracos. **Abre portas**, **quebra portas, alçapões, portões e vidro** no caminho. Usa e **pega do chão armaduras e ferramentas** melhores.
  - **Vara de pesca**: puxa o alvo para perto (entre 8 e 24 blocos, a cada 10 s).
  - **TNT**: joga TNT na casa do jogador quando não há caminho até ele ou ele está sob um teto (no máximo 1 por minuto, só com mobGriefing ligado).
  - **Líder**: os outros infectados num raio de 32 blocos passam a atacar o mesmo alvo que ele.

### Surto natural, infectados do ar, Enderman forte e armadura visível (1.69.0)
**Não testado no jogo.** Modelos e texturas do Totem e da Flor feitos por mim (IA), inspirados nas suas duas imagens (geradas por `tools/gerar_parasitas_ar.py`); estatísticas e frequências não especificadas foram escolha minha.
- **Enderman Parasita mais forte**: 150 HP, 20 de dano, armadura 8, mais rápido (0,36). **Se o alvo está a mais de 16 blocos, ele se teletransporta para perto dele** (a cada 3 s, no máximo). Li "os endermans" como o Enderman Parasita; o enderman comum não mudou.
- **Surto natural**: quando há **mais de 10 infectados carregados** no mundo, mobs que **nascem naturalmente** (só spawn natural e geração de chunk, não ovo nem comando) podem nascer infectados. O relógio do surto conta desde o momento em que passou de 10 pela primeira vez (`/parasite status` mostra, `/parasite reset` reinicia, só para operadores).
  - Dias 0-5 do surto: **1 em cada 3**. Dias 5-25: **2 em cada 3** (você não disse nada para o dia 11-25, mantive 2/3). **Dia 25 em diante: todo mob hostil nasce infectado.**
  - Mob com versão parasita nasce já como ela; os outros nascem com o efeito Parasitado (por 1 hora). Eles já nascem na fase do surto (fase 2 = 5 dias, fase 3 = 11 dias de infecção).
  - Só conta infectados nos chunks carregados; chefes e Ender Dragon/Wither não entram.
- **Quando um infectado morre, saem 3 parasitas (vermes)** de dentro dele (menos o próprio verme).
- **Infectados do ar** (nova classe): **Totem Parasita** (tronco preto com crânios) e **Flor Parasita** (haste preta com copa amarela, tentáculos e base em estrela). 120 HP, lentos, quase imunes a empurrão, mordem fraco. **Todo mob (menos jogador) a até 8 blocos vira infectado na hora** (a cada 1 s; vira a versão parasita se houver, senão fica Parasitado). Soltam partículas verdes na área.
  - Aparecem sozinhos (só no Overworld, de 24 a 48 blocos de um jogador) **só quando o surto está ativo**: **raros na fase 2** (1 chance em 60 a cada 10 s por jogador, no máximo 2 por região) e **um pouco mais comuns na fase 3** (1 em 20, no máximo 4). Têm ovo de geração.
  - Modelos: peças fixas com um leve balanço; não têm animação de ataque.
- **Jogador Parasita agora mostra a armadura** (ferro, diamante encantado ou obsidiana, conforme a fase).

### Infectados grandes: Warden, Wither, Golem de Ferro e Golem de Netherite (1.70.0)
**Não testado no jogo.** Visual e números feitos por mim (IA), com as suas imagens como inspiração de estilo (golens de carne vermelha e pele branca com tentáculos pretos; Warden escuro com boca vermelha). As texturas são **geradas na hora a partir das texturas do próprio jogo** (mesma técnica do golem de netherite), então as peças do modelo ficam no lugar certo; nada de arte do outro mod foi copiado.
- **Golem de Ferro Parasita**: 200 HP, 22 de dano; pele clara manchada de sangue, carne viva, pontos pretos e espinhos de carne nas costas e ombros. Não defende aldeões e não se cura com ferro.
- **Golem de Netherite Parasita**: 2.600 HP, 600 de dano, mais rápido (0,42), imune a projéteis, explosões e Wither como o original; netherite carbonizado com sangue e brasas e os mesmos espinhos. Não tem as bolas de fogo/aura do original.
- **Warden Parasita**: 600 HP, 40 de dano; Warden com textura escura e carne, e **o turquesa vira vermelho** (inclusive o brilho). Ele se enfurece sozinho com qualquer não parasita a até 32 blocos e não considera parasitas como alvo. **Não fiz os chifres/antenas da sua imagem** (o modelo é o do Warden).
- **Wither Parasita**: 450 HP, armadura 6; Wither com ossos sujos, carne e preto. Ataca tudo que não é parasita. Herda o comportamento do Wither original de **soltar uma Estrela do Nether ao morrer**.
- **Todos viram infectados da mesma forma** que os outros: Infestação (ao morrer viram a versão parasita), contato com o líquido vermelho, mordida, infectados do ar e Parasitado. Para esses quatro, o limite de "mais de 400 HP não infecta" não vale. Eles seguem as **fases** (mais HP/dano, deformação por escala e inclinação) e soltam **3 vermes** ao morrer.
- **Sem fogo amigo**: parasita não machuca parasita (valia só por não se atacarem; agora é garantido, inclusive para as caveiras do Wither e explosões).
- Ovos de geração e drops (Wither: caveira de esqueleto Wither, Warden: catalisador de sculk, golens: ferro/restos de netherite, todos: slime).


### Ovelha, Lobo e Zumbi Forte infectados + correção do Warden (1.71.0)
**Não testado no jogo.** Visual e números feitos por mim (IA); texturas geradas na hora a partir das do jogo (vermelho/carne/spikes), sem modelos novos.
- **Warden Parasita corrigido**: não se enterra nem some mais (persistente, sem "dig cooldown") e **agora ataca o Warden normal** (o comum ignorava o próprio tipo); continua ignorando parasitas.
- **Ovelha Parasita**: 30 HP, 5 de dano, sem lã, hostil. **Lobo Parasita**: 30 HP, 7 de dano, rápido, não domesticável. Ambos infectam como os outros e seguem as fases.
- **Zumbi Forte Parasita (quase um chefe)**: 1.500 HP, 45 de dano, armadura 12, resistência total a knockback, barra de chefe. Mantém os pulos/arremesso do Zumbi Forte, mas **invoca Zumbis Parasitas** em vez de zumbis comuns. **Com metade da vida**: +60% de dano, regeneração IV contínua, barra roxa e rugido.
- O Zumbi Forte comum que morrer infectado vira a versão parasita. Ovos de geração e drops incluídos.


### Equipamento herdado, golens feitos por parasitas, meteoros e rituais (1.72.0)
**Não testado no jogo.** Comportamento, números e visuais feitos por mim (IA); o meteoro usa o ícone de bloco de verruga do Nether (vermelho), sem modelo próprio.
- **Equipamento herdado**: quando um jogador morre para um parasita e vira Jogador Parasita, ele **nasce com o mesmo equipamento**: armadura (4 peças), mão principal e secundária, e uma segunda arma da mochila (se tinha Old Gun e espada, usa uma de perto e a outra de longe; sem arma na mão ele pega espada/machado ou Old Gun da mochila). Esse Jogador Parasita **não muda mais de equipamento por fase** e **não solta o equipamento herdado** ao morrer (os itens do jogador já ficam no chão, então não duplica). Limitação: se o servidor reiniciar, a arma de reserva (a que ele alterna) é perdida.
- **Golens de Ferro feitos por parasitas**: **Jogadores e Endermans Parasitas** montam o golem de verdade: colocam os 4 blocos de ferro em T e a abóbora, um por vez (precisa de espaço livre e **mobGriefing ligado**); no fim os blocos somem e nasce um Golem de Ferro Parasita **na mesma fase** de quem o fez. Se forem interrompidos, os blocos colocados são removidos. Máximo de 3 por região. O Golem de Netherite não é feito assim. Mantive também a infecção normal de golens existentes (as outras formas continuam valendo).
- **Meteoros de sangue**: de vez em quando (média de ~20 min; ~8 min durante surto) cai um meteoro perto de um jogador no Overworld. Ele abre uma cratera pequena (só com mobGriefing), faz uma explosão sem fogo, deixa fontes do líquido vermelho e infecta mobs a 6 blocos. Não é salvo no mundo se o chunk descarregar.
- **Rituais**: um **Jogador Parasita é sempre o líder**; ele junta 3+ esqueletos, endermans e outros jogadores parasitas num raio de 24 blocos (cooldown de 4 min por líder). Eles formam uma **roda e giram dançando** (pulos e braços) ao redor do líder, com partículas e batimentos de Warden. No meio do ritual o líder **sacrifica um mob por perto** (não parasita, sem nome, não domesticado, até 100 HP): fica preso no altar, leva um raio visual e morre; os participantes ganham Força e Regeneração, nascem 2 vermes e uma poça de sangue. **Durante o ritual os participantes demoram ~7 s de "tentativas" para perceber qualquer alvo** (a menos que sejam atacados; se o líder é atacado o ritual acaba). Os rituais ficam só na memória (reiniciar o servidor os encerra), pensado para você acrescentar etapas depois.
- Comandos de teste (op): `/parasite meteor` e `/parasite ritual` (inicia com o Jogador Parasita mais próximo).


### Aldeão Parasita e Vendedor Ambulante Parasita (1.73.0)
**Não testado no jogo.** Modelo e texturas feitos por mim (IA), com a sua imagem só como inspiração de estilo; **não é um modelo novo desenhado do zero**: reaproveitei o modelo do **Aldeão Zumbi** (corpo/cabeça de aldeão com nariz, braços soltos) e a textura é **gerada na hora** a partir da textura dele.
- **Aldeão Parasita**: 60 HP, 10 de dano. Pele de carne manchada de sangue, roupa marrom suja, **boca de dentes afiados** (pintada na cabeça), **olhos vermelhos brilhantes** (camada que brilha no escuro) e **garras compridas** saindo das mãos (camada extra que acompanha os braços). Sem a roupa de profissão. Não queima no sol, não pode ser curado, não negocia; segue fases, vermes ao morrer e infecção como os outros. Aldeão comum infectado vira este quando morre.
- **Vendedor Ambulante Parasita (mini chefe)**: mesmo aldeão parasita, mas com **roupa azul e capuz do vendedor ambulante**, **duas espadas de diamante encantadas** (Afiação V, Inquebrável III, mais Varredura III numa e Repulsão II na outra). 500 HP, ~12 de dano base + espadas, resistência a empurrão, barra de chefe. **Cada golpe acerta duas vezes** (uma por espada). Invoca até 4 Aldeões Parasitas (2 por vez, a cada 20 s). **Com metade da vida**: +40% de dano, mais rápido e a barra fica vermelha.
- Limitações: a boca/olhos estão pintados em posições estimadas da cabeça do aldeão (sem ver a textura original aqui), então podem precisar de ajuste fino; os "tentáculos" da imagem são garras retas simples.

**Ajuste 1.73.1 (visual dos dois, a partir do seu print do jogo):** garras bem mais finas (5 por mão, base vermelha e ponta de osso inclinada, em vez da "cortina" grossa), **dentes afiados em 3D** na frente da boca (camada nova, acompanha a cabeça), olhos mais estreitos e inclinados (zangados) com sobrancelha, menos manchas pretas/vermelhas vivas na pele e espinhos de carne nas costas. Continua sendo o modelo do Aldeão Zumbi com camadas extras; **não testado no jogo**.


### Jogador Parasita: totens, maçãs douradas e poções (1.74.0)
**Não testado no jogo.** Números e comportamento feitos por mim (IA).
- **Totens da imortalidade**: o Jogador Parasita nasce com **1 ou 2 totens** (sorteado uma vez). Ao "morrer" gasta um: volta com 1 de vida, Regeneração II (45 s), Absorção II e Resistência ao Fogo, com a animação do totem. Se herdou o equipamento de um jogador, leva os totens que o jogador tinha (mín. 1, máx. 2). Dano do vazio/`/kill` ignora o totem.
- **Maçãs douradas**: com menos de 50% de vida ele come uma (cooldown de 8 s): Regeneração II + Absorção I; a **encantada** (Regeneração II, Resistência, Resistência ao Fogo, Absorção IV; cooldown de 20 s) é usada quando a vida está abaixo de 30% ou acabaram as comuns. Quantidade por fase: 2 comuns / 3 + 1 encantada / 4 + 2 encantadas. Herdado: usa as maçãs que o jogador tinha (até 8 comuns e 3 encantadas; mín. 1 comum).
- **Poções**: **bebe** poções boas (cura/regeneração quando a vida está abaixo de 55%; forca, velocidade, resistência ao fogo etc. ao entrar em combate, sem repetir um efeito que já tem) e **arremessa** poções ruins (dano, veneno, lentidão, fraqueza...) no alvo de 4 a 18 blocos de distância, com linha de visão. O kit cresce por fase (na 3: cura forte x2, força forte, velocidade forte, regeneração forte, dano forte x3, veneno forte, lentidão, fraqueza). Herdado: usa as poções reais que o jogador carregava (até 10).
- Tudo é salvo no mundo (totens, maçãs, poções). Os itens consumidos não existem de verdade no inventário: são do "kit" interno e não caem ao morrer.


### Hunter Parasita e proteção de Robôs, Precursores, Ladrões e Slimes (1.75.0)
**Não testado no jogo.** Números e visual meus (IA); a textura do Hunter Parasita é gerada na hora a partir da skin do Hunter (carne/sangue) e usa os espinhos de carne.
- **Hunter Parasita**: 400 HP, 10 de dano, mais rápido (0,38). Mantém Old Gun de longe, espada de perto, escalar paredes e quebrar vidro/portas, mas **caça qualquer não parasita** e **não fica preso a 24 blocos da cabana**. Um Hunter comum infectado vira este ao morrer. Ovo de geração e drops incluídos.
- **Robôs e Precursores**: Robot, robôs voadores (Bomba, Netherbot, Boss Arco-íris, Precursor), Soldado Precursor e Aldeão Precursor (e o Híbrido) **não podem ser infectados** (nem pelo líquido, mordida, ar ou efeitos) e **os infectados não os escolhem como alvo** (só revidam se forem atacados por eles).
- **Ladrões e Slimes**: também **não podem ser infectados**, mas os infectados **os atacam**. Durante um surto o vírus os expulsa: o **spawn natural** (e na geração do mundo) deles é **cancelado em 30% na fase 1, 70% na fase 2 e 100% na fase 3**. Slimes pequenos que nascem de uma divisão e Ladrões de estruturas/ovos não são afetados.


### Meteoros maiores com parasitas e Soros Acelerador/Retardador (1.76.0)
**Não testado no jogo.** Números meus (IA); os ícones dos soros são pixel art que eu desenhei.
- **Meteoro**: explosão bem maior (poder 9, antes 4; ainda sem fogo nem dano em blocos), cratera de raio ~6 (só com mobGriefing), até 16 fontes de líquido vermelho e infecção de mobs num raio de 10 blocos. Agora **libera parasitas**: 3 vermes + 4 parasitas (6 na fase 2 do surto, 8 na fase 3), já na fase do surto. Tipos: zumbi, esqueleto, aranha e creeper; a partir da fase 2 também Enderman, Aldeão e Lobo; na fase 3 também Jogador Parasita.
- **Soro Acelerador Parasita**: leva o parasita para o **começo da fase seguinte** (a 3 é a última). **Soro Retardador Parasita**: **volta uma fase** (a 1 é a primeira). Clique num parasita (afeta só ele) ou use no ar (afeta todos num raio de 6 blocos). Consome 1 item no survival. Receitas (sem forma): garrafa de vidro + bola de slime + olho de aranha fermentado + redstone (acelerador); garrafa de vidro + bola de slime + cenoura dourada + farinha de osso (retardador). Ao mudar de fase para cima o parasita é curado por completo (regra existente das fases).


### Parasitas novos: Rastejador, Cão Parasita e Matriarca (1.77.0)
**Não testado no jogo.** São **modelos originais feitos por mim (IA)**, com textura gerada na hora (carne, osso, boca escura) e olhos que brilham; não copiei nada de outro mod. Seguem as fases (deformação), vermes ao morrer e infecção como os outros.
- **Rastejador** (aranha + zumbi): tronco, cabeça e braços de zumbi com garra sobre um corpo de aranha de 8 patas. 70 HP, 9 de dano; **escala paredes**, pula no alvo e a mordida **envenena**.
- **Cão Parasita** (lobo + creeper): quadrúpede veloz com presas e espinhos nas costas. 45 HP, corre e pula no alvo; **infla e explode como um creeper** (a explosão infecta quem for atingido) e ainda solta 3 vermes, poças de sangue e infecta mobs a 8 blocos.
- **Matriarca** (massa de carne com tentáculos): grande, lenta, 400 HP, 18 de dano, imune a empurrão. Com alvo por perto "choca" **2 vermes + 1 parasita** a cada 10 s (até 12 parasitas por perto), **regenera os parasitas** num raio de 12 blocos e solta 6 vermes ao morrer.
- Nascem por ovo de geração, **sozinhos durante um surto** (Rastejador e Cão a partir da fase 2; Matriarca rara na fase 3) e **dos meteoros** (fase 2 em diante). Drops incluídos.
- Limitações: animação simples (pernas/tentáculos/braços), os tamanhos de colisão são estimados e podem precisar de ajuste visual.

### Árvore Parasita (1.78.0)
**Não testado no jogo.** Texturas (16x16) e números feitos por mim (IA); as imagens que você mandou serviram só de inspiração de estilo.
- **Árvore Parasita** (bloco coração, aba Ferramentas): ao ser colocada, **contamina o bioma em volta** — a cada segundo converte colunas aleatórias do raio: **água → Líquido Parasita (sangue)**, **terra/areia/cascalho/argila/grama → Terra Parasita** (cinza escura), **árvores → Troncos e Folhas Parasitas** (plantas pequenas somem). O raio cresce com o consumo (8 + blocos/35, máx. 72) e só atua em chunks carregados.
- **Fase 1** (0–499 blocos parasitados): 2 blocos de altura (coração + tronco, com folhas em volta).
- **Fase 2** (500+): 5 blocos de altura, copa maior e **começa a gerar parasitas** no bioma parasitado (zumbi, esqueleto, aranha, creeper, aldeão, lobo, rastejador, cão) — até 6 por perto, só com jogador a menos de 80 blocos.
- **Fase 3** (2500+): 9 a 15 blocos de altura (cresce com o consumo), copa grande com galhos e **parasitas fortes**: Warden, jogador parasitado, Enderman, Hunter, Golem, Matriarca, Zumbi Forte, Cão/Rastejador e Wither raro — até 12 por perto.
- Botão direito no coração mostra fase, blocos parasitados, raio e altura. Os blocos dropam a si mesmos (folhas dropam 0–2 carne podre). Os **meteoros** têm 1 chance em 3 de plantar uma árvore na cratera.
- Limitações: troncos/folhas são cubos simples (sem eixo/decaimento), a conversão não é desfeita se o coração for quebrado, e o ritmo/raio/limites são estimados e podem precisar de ajuste.

### Árvore gera mais parasitas, assimilados e deformação (1.79.0)
**Não testado no jogo.** Modelos reaproveitados (cão, matriarca, aldeão) com texturas geradas por mim (IA); números estimados.
- **A árvore agora gera também** Flor e Totem Parasita (Flor na fase 2; Totem e Flor na fase 3), com **Rastejador e Cão em maior peso** nas duas fases.
- **A árvore nasce sozinha**: Líquido Parasita (fonte ou fluxo) encostando em **tronco de madeira** transforma o tronco no coração de uma Árvore Parasita (checagem aleatória, 1 em 3 por tick aleatório; não nasce outra a 6 blocos de uma existente). Pode levar alguns segundos.
- **Parasitas assimilados** (surgem quando um parasita **infecta de novo um mob que já estava infectado**, 30% por ataque; já nascem na fase 3 e a árvore também os gera na fase 3; têm ovo e drops):
  - **Quimera Parasita** (de animais ou mobs pequenos): modelo do Cão em tamanho 1,5×, 130 HP, 14 de dano, rápida, pula no alvo, mordida dá Fraqueza II.
  - **Abominação Parasita** (de aldeões, zumbis, esqueletos, illagers, bruxas): Aldeão Parasita gigante (1,45×), 220 HP, 16 de dano, mordida dá Lentidão II.
  - **Amálgama Parasita** (de mobs grandes, golems etc.): modelo da Matriarca, 260 HP, 20 de dano, armadura 8, mordida dá Wither, infecta mobs a 8 blocos e solta 4 vermes ao morrer.
- **Mais grotescos**: a deformação das fases 2 e 3 agora é **assimétrica e diferente em cada criatura** (inclinação, corcunda e proporções sorteadas), com **pulsação** na fase 3, e humanoides ganham **caroços de carne** nas costas, ombros, cabeça e barriga a partir da fase 2.
- Limitações: os caroços são estáticos (não seguem braços/pernas), a pulsação é só de escala, e as novas criaturas reusam modelos existentes (só tamanho/textura/comportamento novos).

### Infecção da Vila de Ferro (1.80.0)
**Não testado no jogo.** Mesma infecção de sempre (Infestação; ao morrer/terminar vira a versão parasita):
- **Guerreiro Villager** infectado → **Aldeão Parasita**.
- **Umbral Merchant** e **Chefe Villager** infectados → **Vendedor Ambulante Parasita** (mini boss). A armadura é copiada.
- O Filhote do Chefe não foi incluído (não foi pedido).

### Estruturas de ritual e chuva de meteoros (1.81.0)
**Não testado no jogo.** Estruturas montadas por código (blocos vanilla), desenhos meus (IA); tamanhos, frequências e quantidades são estimados.
- **Estruturas de ritual**, só a partir da **fase 2 do surto** (a cada 10 s, 1 chance em 12 por jogador de montar uma a 40–90 blocos dele, em terreno firme, seco e quase plano e com chunks carregados; sempre a 80+ blocos de outra, posições salvas no mundo). Elas limpam árvores/plantas da área e deixam o chão de terra grossa:
  - **Estátua de palha**: boneco grande de fardos de feno (braços abertos, cabeça de abóbora, chifres de osso, peito de lã vermelha) dentro de um **cercado de cerca escura** com lanternas de alma, com **um Aldeão e um animal (vaca, porco ou ovelha) não infectados** presos dentro.
  - **Círculo de velas**: anel de velas vermelhas acesas (1 a 4 por bloco) em volta de um altar de blackstone com caveira de wither esqueleto.
  - **Totem de ossos**: poste de blocos de osso com caveira e cruzeta, e 6 tocos de osso em volta (velas ou caveiras).
  - **Círculo de espantalhos**: 6 espantalhos (cerca, feno e abóbora virada para o centro) em volta de uma fogueira de almas, com 2 animais no meio.
- **Chuva de meteoros**: o evento aleatório agora solta **5 a 20 meteoros** espalhados num raio de 36 blocos, caindo ao longo de ~15 s (surto: ~1 chuva a cada 13 min em média; sem surto: ~40 min). Cada meteoro da chuva solta só 1 verme + 1 parasita e tem 1 chance em 8 de plantar uma árvore (o meteoro solitário do comando `/parasite meteor` continua com o efeito completo).
- Comandos de teste (op): `/parasite shower` e `/parasite structure <0-3>` (monta no lugar onde você está).

### Lulas, Estourador, Traça e ajustes (1.82.0)
**Não testado no jogo.** Texturas geradas por mim (IA) a partir das vanilla; números estimados.
- **Lula Parasita** e **Lula Brilhante Parasita** (infectar uma lula ou lula brilhante dá a versão parasita): hostis **dentro da água** (nadam até o alvo e mordem); 28 e 34 HP; ovos e drops.
- **Pillagers** não são mais infectados: são **presa** dos parasitas.
- **Infecção sem variante parasita**: o mob "Parasitado" agora **perde 5% da vida máxima a cada 10 s** (dano mágico, ignora armadura).
- **Aranha Parasita**: ganhou **pulo de ataque** (de 3 a 6 blocos do alvo, com linha de visão, recarga de 2 s; morde ao encostar).
- **Estourador Parasita** (bolsa de carne, tem ovo): se aproxima e infla como um creeper, mas o estouro **não é explosão** (raio 0, sem dano a blocos): solta **4 vermes, 3 Aranhas Parasitas e 1 parasita**, infecta mobs a 6 blocos e envenena/enjoa jogadores por perto. Também estoura ao morrer. A árvore o gera (fase 2 e 3).
- **Traça Parasita** (mini boss, tem ovo; infectar uma traça dá ela): tamanho 2,4×, 180 HP, 9 de dano, barra de vida; **infecta todos os mobs a 6 blocos a cada 3 s**, bota 3 vermes a cada 10 s (até 14 parasitas por perto) e com menos da metade da vida fica 30% mais rápida. A árvore a gera na fase 3.
- **Mais magros e com tumores**: corpos mais finos em todas as fases (fase 1 leve, fase 2 e 3 bem mais finos) e **caroços de carne desde a fase 1** nos humanoides, creepers e endermans, além dos ossos expostos.
- Limitações: lulas só caçam na água; o Estourador usa o modelo da Matriarca (tamanho/textura próprios); os tumores não aparecem em animais quadrúpedes, aranhas, golems e vermes.

### Bruxa Parasita, parasitas sem filhote e armas novas (1.83.0)
**Não testado no jogo.** Texturas (itens e bruxa) geradas por mim (IA); números estimados.
- **Tumores**: removidos da cabeça/rosto (ficam só no corpo).
- **Bruxa Parasita** (mini boss, tem ovo; infectar uma bruxa dá ela; a árvore a gera na fase 3): 160 HP, 1,2× maior, barra de vida. Joga **poções que infectam** todos os mobs a 4 blocos do impacto (e dão Fraqueza + Lentidão a quem não é parasita; veneno em jogadores), a cada 1,5 s; chama 2 aranhas parasitas a cada 15 s (até 12 parasitas por perto); com menos da metade da vida fica 25% mais rápida e joga **2 poções por vez**.
- **Enderman Parasita** leva **até 4 parasitas por perto** (raio 6) junto quando se teletransporta (tanto no teleporte normal quanto no de aproximação).
- **Nenhum parasita nasce filhote** (zumbi, aldeão, vaca, porco, ovelha, lobo etc.): se nascer ou carregar do disco como bebê, vira adulto.
- **Armas novas** (aba Combate; receitas incluídas):
  - **Uzi**: automática, segure o botão direito; 3,5 de dano por bala, 10 tiros/s, mais imprecisa. **AK**: automática, 7 de dano, 5 tiros/s, precisa. Munição: **Pepita de Ferro** (cada pepita rende 4 tiros na Uzi e 2 no AK; infinita no criativo). Segurar para atirar não deixa o jogador lento.
  - **RPG**: foguete que explode como **TNT** (potência 4, quebra blocos e machuca quem atirar de perto); munição: **1 TNT** do inventário por tiro; recarga de 2 s (infinita no criativo).
- Limitações: as armas não têm animação/modelo 3D (item 2D simples), sem som próprio (usam sons do jogo), e o balanceamento é estimado.

### Mobs usam as armas (1.84.0)
**Não testado no jogo.** Números estimados.
- **Zumbi e esqueleto, normais e parasitas**, e o **Jogador Parasita**, sabem atirar com **Uzi, AK e RPG** (munição infinita para eles): ficam a 5–30 blocos do alvo e atiram, os de Uzi/AK em **rajadas** (6 e 4 tiros, pausa de ~2 s) e os de RPG **1 foguete a cada 3,5–5 s**. São menos precisos que o jogador. Foguete de mob só quebra blocos se o mobGriefing permitir.
- **Como pegam as armas**: ao nascer, zumbi normal 5% (só se estiver de mãos vazias), esqueleto normal 8% (troca o arco pela arma), zumbi parasita 20%, esqueleto parasita 25%. Quem tem arma solta ela com 8,5% de chance. Sorteio: Uzi 40%, AK 40%, RPG 20%.
- **Jogador Parasita**: a partir da fase 2 carrega uma arma reserva (fase 2: Uzi/AK/RPG; fase 3: Old Gun, Uzi, AK ou RPG) e troca para ela quando o alvo está longe; ao herdar o equipamento de um jogador morto, também aceita Uzi/AK/RPG que ele tinha.
- Limitações: o Jogador Parasita só atira com a arma reserva a 8+ blocos; zumbi e esqueleto só a 5+ (mais perto, vão no corpo a corpo).
- **Endermen (normais e parasitas) agora levam os tiros** da Uzi e do AK: o dano da bala é aplicado como ataque do atirador (e não como "projétil", que o Enderman desvia teletransportando). Efeito colateral: encantamentos de proteção contra projétil não reduzem o dano das balas.


### Criaturas do covil e novos parasitas (1.85.0)
**Não testado no jogo.** Inspirado em mecânicas e mobs do **Bewitchment** (1.12.2) e do **Scape and Run: Parasites** (1.12.2). Todo o código, os modelos e as texturas são meus (feitos por IA): os mods de referência só serviram para escolher o que fazer, nada foi copiado; as texturas são os modelos do jogo recoloridos por código ou desenhos gerados por script (`tools/gerar_coven_srp.py`). Números estimados. **Só parte dos dois mods foi trazida** (mobs e mecânicas); o resto fica para depois.
- **Bewitchment — criaturas** (todas com ovo de geração): **Lobisomem** (noite, pula no alvo, rouba vida), **Pessoa-Sombra** (teletransporta, maldição das trevas), **Fantasma** (voa, imune a flechas, maldição da paranoia), **Demônio** (mini boss com barra de vida: bolas de fogo, invoca Cambions, enfurece com metade da vida), **Cambion** (fogo, maldição do ódio solar), **Cobra** (neutra, veneno), **Cão Negro** (corpo de lobo, hostil), **Corvo** e **Coruja** (corpo de papagaio; domesticados com sementes dão Sorte e Visão Noturna ao dono), **Sapo** (corpo de rã; quem bate nele leva veneno). Nascem por bioma (floresta, pântano, Nether...) via modificadores de bioma.
- **Maldições** (7 efeitos): Ódio Solar (queima de dia), Hidrofobia (dano na água/chuva), Superaquecimento, Para-raios, Trevas, Infortúnio (azar e solta o item da mão) e Paranoia (sons assustadores). Leite remove.
- **Bola de Cristal**: clique para ver a sorte do dia (1 por jogador a cada 24000 ticks); a fortuna acontece na hora (efeitos, tesouro, um familiar domesticado, ou uma visita de Cambion/Demônio/Pessoa-Sombra/Cão/Lobisomem, raio, maldição). Receita: 4 vidros, pérola do Ender, obsidiana.
- **Vassoura**: usar no chão coloca uma vassoura; clique direito para montar, W/S aceleram na direção em que você olha, agachar desmonta, bater nela devolve o item. O visual é o sprite do item deitado (sem modelo 3D). Receita: 2 gravetos + 3 trigos.
- **Proteção Mágica** (encantamento de armadura, nível até IV): reduz dano mágico (maldições, poções, parasitas).
- **Scape and Run: Parasites — parasitas novos**: **Cabeça Andante** (parasitas mortos com 18+ de vida deixam uma, 20% de chance), **Mosquito** (voa em enxame; um Morcego infectado vira Mosquito), **Bombardeiro** (Fantasma/Phantom infectado vira ele; solta bombas parasitas que infectam e envenenam, sem destruir blocos), **Blaze Parasita** (Blaze infectada), **Rooter** (tentáculo parado que puxa quem chega a 10 blocos e infecta na mordida). A árvore parasita passa a gerar Rooter, Cabeça e Mosquito na fase 2, e Bombardeiro, Rooter e Blaze na fase 3.
- **Purificador de Bioma**: colocado, durante ~8 s desfaz a infecção num raio de 24 blocos (terra, madeira, folhas, coração e sangue parasita voltam ao normal) e cura Parasitado/Infestação de quem estiver na área; depois some. Receita: 4 diamantes, 4 lingotes de ouro e 1 maçã dourada.
- Limitações: modelos de Fantasma/Lobisomem/Demônio/Cambion/Pessoa-Sombra são o corpo de zumbi recolorido e redimensionado; Cobra é o modelo da traça esticado; sem sons próprios; Pessoa-Sombra pode estar com os olhos fora do lugar (UV estimado). Não existe ainda o resto do Bewitchment (poções/caldeirão, rituais, pactos, vampiros, familiares com habilidades) nem os outros ~100 parasitas do Scape and Run.

### Dr. Doom, Totem de Netherite e ajustes (1.86.0)
**Não testado no jogo.** Números estimados. O **Imp** e o **Cão Infernal** (1.85.0) foram removidos.
- **Totem de Netherite**: na mão (principal ou secundária) impede a morte uma vez: vida cheia, Regeneração III, Resistência V (30 s), Resistência ao Fogo, Absorção V e fome cheia; é consumido. Não salva de `/kill` nem do void. Receita: 4 lingotes de netherite, 4 bedrock e 1 Totem da Imortalidade. A textura é o totem que você mandou, retraçado por mim (IA) com as cores da netherite.
- **Dr. Doom** (boss com barra verde, ovo de geração; skin é a que você mandou): **75000 de vida** e **5000 de dano**. O jogo limita o atributo de vida a 1024 e o de dano a 2048, então a vida é uma reserva própria (a barra mostra ela) e o golpe é aplicado direto (5000). Imune a explosão, fogo, queda e afogamento. Habilidades: **explosões** em volta do alvo; **5 projéteis verdes** em leque que ignoram armadura (1000 de dano mágico); **raio** com carga de 2 s que alcança 64 blocos, causa 3000 de dano e **destrói construções inteiras** (só com mobGriefing ligado; bedrock resiste); **telecinese** (levanta o alvo, partículas verdes, 5 s) e **agarrar** de perto (esmaga, 3x por s) e depois **arremessa para longe**; o golpe comum também arremessa (1 em 3). Dropa Totem de Netherite, lingotes de netherite e estrelas do Nether. Não nasce sozinho: use o ovo ou `/summon netheritesupremo:dr_doom`.
- **Correção**: o item Cabeça do Strongest Zombie estava com o rosto virado para trás (face no lado errado do modelo); agora o rosto aparece na frente, no inventário e na cabeça.

### Totem melhorado e Strongest Zombie evolutivo (1.87.0)
**Não testado no jogo.** Números estimados por mim (IA).
- **Totem de Netherite**: agora dá **+40 de vida** (Absorção X, 30 s) além de vida cheia, Regeneração IV, Resistência V, Resistência ao Fogo (3 min), **Força III, Velocidade II**, Respiração Aquática e Saturação.
- **Cabeça do Strongest Zombie removida** (item, drop, capacete que invocava zumbis, textura e modelo).
- **Textura do Strongest Zombie**: é a que você mandou (strongestzombiebetter.png).
- **Strongest Zombie evolutivo**: cada golpe dado ou recebido conta como "luta" (até 100, salva no mob). Cada luta dá **+3% de dano** e **+5% de vida máxima** (até 4x dano e 6x vida, respeitando o limite de 1024 de vida do jogo) e aumenta a **regeneração** (cura a cada segundo, maior quanto mais lutou). Também **quebra blocos** no caminho até o alvo (dureza até 30, só com mobGriefing ligado; bedrock e obsidiana ficam) e **agarra** o oponente: segura à frente, machuca (metade do dano a cada 0,5 s) por 2 s e depois **arremessa** (recarga de 5 s). A versão parasita herda tudo isso.

### Ajustes (1.87.1)
**Não testado no jogo.**
- **Infecção**: mobs que têm versão parasita (aranha, vaca, zumbi, etc.) viraram Abominação/Quimera/Amálgama quando infectados de novo (30%). Agora eles sempre viram a própria versão parasita; a assimilação só vale para mobs sem versão parasita.
- **Strongest Zombie**: a regeneração agora acontece 2x mais seguido e é 2x mais forte (de 0,6% da vida máxima a cada 0,5 s, subindo até 6,6% com 100 lutas).

### Lobisomem removido (1.87.2)
O **Lobisomem** foi removido (mob, ovo, drops, geração natural e a sorte "meet_werewolf" da Bola de Cristal). Inclui os ajustes do 1.87.1. **Não testado no jogo.**

### Cthulhu e Dr. Doom reformulado (1.88.0)
**Não testado no jogo.** Modelo, textura e números são meus (IA); as imagens que você mandou serviram só de inspiração para o visual (corpo verde-escuro, cabeça cúbica com tentáculos, asas de morcego, garras). A skin do Dr. Doom é a que você mandou.
- **Dr. Doom**: agora tem **1024 de vida** (antes 75000), continua com 5000 de dano. É **imune a dano infinito** (`/kill`, void e qualquer dano infinito ou acima de 10 milhões é ignorado). Carrega um **Totem de Netherite** na mão: na primeira vez que morre ele revive com a vida cheia (Regeneração, Resistência e Absorção X por um tempo) e o totem some.
- **Cthulhu** (boss, ovo de geração `cthulhu_spawn_egg`): **16 blocos de altura**, **1.000.000 de vida** (reserva própria, pois o atributo do jogo para em 1024; a barra roxa mostra) e **50.000 de dano**, o mais forte do mod. Voa e **atravessa blocos**, **quebra qualquer bloco** em volta do corpo (bedrock inclusive; só com mobGriefing ligado). Habilidades: **raios** em todos os jogadores num raio de 100 blocos (8000 de dano mágico cada); **telecinese** (levanta o alvo 100 ticks e arremessa); **feixe** (carga de 4 s, 160 blocos de alcance, 40000 de dano) que termina numa **explosão elíptica de 240x122 blocos** (raio 120 x 61), que apaga os blocos coluna por coluna do centro para fora ao longo de alguns segundos (5000 blocos por tick; pode dar lag em servidor fraco), só em chunks carregados e com mobGriefing ligado; quem está dentro leva 100000 de dano. O feixe grande tem recarga de 45 s. Imune a explosão, fogo, queda, afogamento, raio e dano infinito.
- **Adormecido em Plutão**: nasce de forma natural (bem raro) nos oceanos de Plutão (biomas Coração de Tombaugh e Terra Escura de Cthulhu), **dormindo** e invulnerável, afundado no fundo. **Acorda** com qualquer **explosão** a até 96 blocos, ou com o **ritual dos parasitas**: um **Jogador Parasita** (ou jogador com Infestação/Parasitado) e um **Enderman Parasita** a até 48 blocos dele (os dois parasitas são sacrificados). Ovo/`/summon` o criam acordado; use `{Dormant:1b}` para criar dormindo.
- Drops: 1 Totem de Netherite, 32-64 lingotes de netherite e 8-16 estrelas do Nether.

### Cthulhu pai e Filho do Cthulhu (1.89.0)
**Não testado no jogo.** Modelos, texturas e números são meus (IA), inspirados nas imagens que você mandou.
- **Cabeça e asas corrigidas** no modelo anterior: a cabeça foi para frente (os tentáculos não atravessam mais o peito) e as asas viraram uma peça só, sem a emenda aberta.
- Esse modelo agora é o **Filho do Cthulhu** (`cthulhu_son`, ovo `cthulhu_son_spawn_egg`), **mais fraco que o pai**: 250.000 de vida (o pai tem 1.000.000), 10.000 de dano (o pai 50.000) e 8 blocos de altura (o pai 16). Ataca em corpo a corpo e com raios (2000 de dano).
- **Novo Cthulhu (pai)**: peitoral e barriga menores e **oito tentáculos no lugar das pernas** (textura nova). Mantém tudo do 1.88.0 (dormir em Plutão, ritual, raios, telecinese, feixe com explosão 240x122, voar, atravessar e quebrar blocos).
- **O filho só surge quando o pai é derrotado** (no lugar onde ele morre), selvagem e agressivo contra quem o enfrentou. **Ele não morre para quem o enfrenta**: quando a vida dele chega a 0, quem deu o golpe final vira o **dono**, ele **recupera toda a vida** e vira **pet**. (`/kill` e void ainda o matam.)
- **Pet**: segue o dono voando, ataca quem o dono ataca ou quem o machuca, teleporta se ficar a mais de 80 blocos, o dono não o machuca. **Clique direito** (dono) = **montar** e voar na direção em que você olha (W/S frente e trás, A/D lado). **Agachado + clique direito** = sentar/levantar.

### Gigant Crab e Garra do Caranguejo (1.90.0)
**Não testado no jogo.** Modelo, textura (corpo vermelho/laranja, rosto branco com manchas, olhos em haste, uma garra grande de mandíbula e outra levantada) e números são meus (IA), inspirados na imagem enviada.
- **Gigant Crab** (mini-boss, ovo `giant_crab_spawn_egg`): **250 de vida, 9 de dano**, armadura 8. **Anda debaixo da água** (pelo fundo, um pouco mais rápido na água), **escala paredes** (como aranha) e **respira na água e em terra**. Tem barra de vida vermelha. **Surge em praias e oceanos** (raro, só onde chega luz do céu: praia e fundo raso).
- **Drop**: sempre dropa a **Garra do Caranguejo**.
- **Garra do Caranguejo**: **9,7 de dano** na mão (velocidade de ataque de espada lenta) e **botão direito puxa o oponente** na mira (até 24 blocos) até você, com recarga de 1,5 s. 1000 de durabilidade.

### Vida real do Cthulhu e do Filho (1.90.2)
**Não testado no jogo.** O jogo limita o atributo de vida a 1024, então o Cthulhu e o Filho do Cthulhu mostravam 1024 de vida. Agora o teto do atributo de vida é elevado (ajuste no código do mod) e a **vida real** (`Health`) é a própria reserva deles: **Cthulhu 1.000.000** e **Filho do Cthulhu 250.000** (o máximo também é informado assim). O **Dr. Doom** continua com 1024, como pedido no 1.88.0.

### Vida do Dr. Doom (1.90.3)
**Não testado no jogo.** O **Dr. Doom** agora tem **753.000 de vida** (vida real, usando o teto de vida elevado do 1.90.2). Continua com 5000 de dano, totem de netherite (revive uma vez) e imunidade a dano infinito. Doom já existentes em mundos salvos mantêm a vida guardada antiga; use um novo.

### Novos bosses, Dragão fase 2 e Jetpack (1.91.0)
**Não testado no jogo.** Modelos, texturas (desenhadas por código) e números são meus (IA).
- **Líder da Tribo** (ovo, selva/savana): 300 de vida, 6 de dano. Solta saraivada de 6 flechas envenenadas, invoca até 8 ajudantes (arqueiros e guerreiros de espada de pedra) e regenera a vida deles. Drop: **Cajado da Tribo** (botão direito regenera você, jogadores próximos e seus pets; recarga 15 s).
- **Esqueleto Ciclope** (5 blocos, noite/cavernas escuras): 450 de vida, 12 de dano, laser pelo olho, agarra e "come" o oponente, queima no sol e foge de luz/fogo. Drop: **Olho do Ciclope** (restaura toda a fome).
- **Escorpião Gigante** (deserto/badlands): 240 de vida, 7 de dano, arremessa o jogador, cospe projéteis venenosos e solta filhotes. Drop: **Veneno de Escorpião** (efeito sem duração, dobro do dano do veneno, só sai ao morrer ou beber leite; clique direito em um alvo para aplicar).
- **Ender Dragon, segunda forma**: com 50% de vida cura 25%, causa 2,5x de dano, investe no jogador e solta várias bolas de fogo do dragão.
- **Fusão do Nether** (só ovo, sem corpo de player): fusão de Cavaleiro de Netherite + Netherbot, 1000 de vida, voa, laser, totem, invoca cavaleiros. Drop: blocos de ferro, netherite e redstone.
- **Jetpack** (slot do peitoral): voa como no criativo, um pouco mais lento, com partículas de fogo. Receita: barras de ferro + bloco de redstone no centro. A textura de armadura é simples.

### Ajustes dos bosses e do Jetpack (1.91.1)
**Não testado no jogo.** Modelos, texturas e números são meus (IA).
- **Jetpack**: agora aparece como mochila a jato nas costas (dois tanques vermelhos, placa e bocais) em vez de parecer armadura; a chama sai dos bocais para baixo. O item e o ícone também mudaram. A mochila só é desenhada em jogadores.
- **Fusão do Nether**: pernas bem maiores (coxa + canela + pé, com animação de andar), mais alto (4,3 blocos) e a espada agora aponta para a frente. Ela **anda quase sempre** e só voa quando o oponente está longe (>16 blocos) ou bem acima; volta a andar ao chegar perto.
- **Escorpião**: braços abertos para os lados com as garras fechando à frente (antes pareciam cruzados).
- **Líder da Tribo** e **Ajudantes**: novo visual inspirado no Barako do Mowzie's Mobs: líder grande e musculoso com máscara de sol dourada com raios, cocar de penas, colar de ossos e saia de palha; ajudantes pequenos com máscaras grandes de madeira (vermelha = guerreiro, verde = arqueiro). Modelos próprios (não usam mais o corpo de player).
- **Esqueleto Ciclope**: novo **feixe contínuo** pelo olho (cerca de 4 s, segue o alvo devagar) que fere quem atravessa e **quebra blocos** no caminho (respeita a regra mobGriefing). Mantém o laser rápido de antes.

### Biomas de caverna: Terror, Limão e Diamante (1.92.0)
**Não testado no jogo.** Modelos, texturas e números são meus (IA).
**Importante:** no Forge 1.20.1 um mod não consegue adicionar biomas ao overworld sem outro mod de apoio, então são **regiões subterrâneas** geradas por uma feature (não aparecem no F3 como bioma e não mudam o clima). Funcionam só em **chunks novos** (explore áreas ainda não geradas ou crie um mundo novo). As regiões ficam abaixo de y≈38, têm cavernas grandes próprias e mostram um aviso na tela ao entrar. Use `/cavebiome terror|limao|diamante` para ver as coordenadas (x, z) da região mais próxima.
- **Terror** (comum): pedra escura (**Pedra do Terror**) e os melhores minérios (diamante, esmeralda, ouro, **ancient debris**, etc.). Todo monstro que nasce lá fica mais forte (+150% vida, +100% dano, +15% velocidade). Mobs próprios: **Cave Dweller** (90 de vida, 16 de dano, pula no alvo, dá Escuridão/Lentidão) e **Sem Rosto** (220 de vida, 26 de dano, dá Cegueira/Fraqueza). Sons assustadores ocasionais.
- **Limão** (comum): pedras amarelas e verdes (**Pedra de Limão** e **Pedra Verde de Limão**), minério de ferro, carvão e **Minério de Limão** (dropa **Limão**, comida, e às vezes **Semente de Limoeiro**, que vira uma árvore de limoeiro com folhas que também dropam limão). Mobs: **Limãozinho**, pequeno e pacífico (foge se machucado).
- **Diamante** (o mais raro): a pedra vira minério de diamante (65%) ou bloco de diamante (30%). Mobs: **Golem de Diamante** (350 de vida, 40 a 45 de dano). Eles ficam andando/parados e **atacam quem quebrar diamante** a menos de 40 blocos (por 2 minutos) ou quem bater neles.
- Todos os mobs têm ovo de geração no menu de criativo, e os blocos novos também.

### Biomas de caverna: ajustes (1.92.1)
**Não testado no jogo.**
- **Limão iluminado**: as pedras de limão (amarela e verde) emitem luz (nível 11) e o minério de limão nível 13, então a caverna inteira fica clara.
- **Limãozinhos**: já nascem junto com a região (ao gerar o chunk) e o spawner próprio tenta várias vezes por segundo (até 14 por região perto de você); eles não somem ao se afastar.
- **Terror e Diamante**: regiões bem mais comuns (terror 22% das células, limão 20%, diamante 8%, antes 18/18/3) e maiores; já nascem com moradores (Cave Dweller/Sem Rosto, Golem de Diamante). Chunks gerados antes da 1.92 **não mudam**. Novo comando (precisa de permissão de operador): `/cavebiome tp terror|limao|diamante` teleporta você para dentro da região mais próxima (gera os chunks na hora). `/cavebiome terror|limao|diamante` continua só mostrando as coordenadas.

### Biomas de caverna: comando criar (1.92.2)
**Não testado no jogo.** Novo comando (operador): `/cavebiome criar terror|limao|diamante` transforma a área em volta de você (7x7 chunks, ~56 blocos de raio, abaixo de y=38) na região pedida, **mesmo em chunks já gerados**, com cavernas, pedras, minérios e moradores. O teste de servidor agora conta os blocos de cada região gerada naturalmente.

### Ciclope Gladiador e Ciclope de Pedra (1.93.0)
**Não testado no jogo.** Modelo, textura e números são meus (IA).
- **Esqueleto Ciclope Gladiador** (ovo; também nasce à noite, raro): mesmo corpo e textura do ciclope, mas com **7 blocos de altura**, **706 de vida**, **ombreiras de ferro** (parte do modelo), **machado de ferro** (18 de dano: 10 base + machado), **escudo**, peitoral de ferro e **capacete de spectrite** (a armadura conta nos atributos, mas não é desenhada). **Não tem medo de nada**: não foge do sol, da luz ou do fogo e não queima. O escudo **bloqueia ~75% dos golpes e flechas que vêm de frente** (com som e o braço levantando) e empurra o atacante. Mantém o laser, o feixe que quebra blocos e o "comer" do ciclope. Dropa Olho de Ciclope, lingotes de ferro e, às vezes, o machado e o escudo.
- **Versão de pedra** (vale para o ciclope comum e o gladiador): depois de **mais de 15 segundos seguidos no sol** ele vira a versão de pedra (é o mesmo mob): textura cinza, **+400 de vida máxima** (e cura 400), **imune a flechas** e deixa de ter medo. Se sair do sol o contador volta devagar.

## 1.94.0
- Bioma de limão maior, com rios de suco (limão/lima), peixes de limão, árvores que dropam limão e limão taiti, casas de Limãozinho com barril, blocos comestíveis e sons do Lemonling.
- Novos mobs: Lime Monster (70 HP, 7 de dano) e híbrido neutro (Lemon Monster).
- Novo bioma de caverna: Oceano Primordial (água azul clara, corais, trilobitas, opabinia, anomalocaris e Omnidens, que também aparece em oceanos e praias).
- Petróleo (raro, em cavernas e oceano) usado como combustível do Submarino.
- Comandos: `/cavebiome oceano`, `/cavebiome criar limao|oceano`, `/cavebiome tp oceano`.
- Modelos, texturas e números gerados por IA; não testado no jogo.

## 1.95.0
- Submarino: cabine com interior (bancos, painel, volante), cúpula de vidro mais atrás e sem grades, lanternas que brilham, mais rápido e com mísseis (botão esquerdo do mouse ao pilotar; 100 de dano; custa combustível).
- Omnidens refeito com modelo de caranguejo-ferradura (casco em ferradura, cauda, 5 pares de patas).
- Mobs aquáticos agora detectam água primordial e suco como água (não se afogam mais).
- Bioma de limão: sem água, lava, nem vegetação/blocos de outras cavernas (musgo, dripstone, sculk, ametista etc.); regiões de caverna não se sobrepõem mais.
- Modelos e texturas gerados por IA; não testado no jogo.

## 1.95.1
- O mob que era chamado de Omnidens agora se chama Caranguejo-ferradura (o Omnidens de verdade ainda não foi feito).

## 1.96.0
- Parasitas: 26 modelos novos e bem mais deformados (cabeças enormes com mandíbulas, braços e tentáculos longos, carne e ossos expostos), cada criatura com modelo próprio (sem repetidos). Golem de ferro e golem de netherite parecidos com os originais, mas com buraco no corpo e carne parasita dentro. Jogador parasitado e Hunter parasitado não mudaram.
- Os modelos ficam em `assets/netheritesupremo/parasite_models/*.json` (gerados por `tools/gerar_parasitas_modelos.py`; feitos por IA).
- Submarino não afunda mais na água primordial e o caranguejo-ferradura (e outros mobs que respiram na água) não se afoga mais nos fluidos do bioma de limão/primordial.

## 1.96.1
- Creeper parasita: olho que flutuava na boca foi para o corpo. Silverfish e verme: pinças não se cruzam mais. Burster e Amalgam redesenhados (mais olhos, bolhas de carne, núcleo brilhante, várias cabeças e bocas).

## 1.96.2
- Corrige a compilação: o afogamento nos fluidos parecidos com água (suco, água primordial) foi desligado pela propriedade do fluido (jogadores também não se afogam neles).

## 1.97.0
- **Amalgam:** o terceiro olho da cabeça grande flutuava fora do rosto; agora os olhos ficam dentro da cabeça.
- **Braços para frente:** zombie, esqueleto, aldeão, vendedor ambulante, bruxa, abomination e strongest zombie parasitas ficam com os braços esticados para frente (o vendedor ambulante também nos tentáculos). Os golems continuam com os braços caídos, mas agora abertos para fora (antes apontavam para dentro).
- **Água primordial:** agora tem bolhas de oxigênio e afogamento só para o **jogador**; os outros mobs (inclusive o submarino) respiram normalmente nela. Som de splash ao entrar, som de nado, ambiente submerso e bolhas (sons e partículas do jogo). Os sucos de limão/lima continuam sem afogar.
- **OVNIs (novo):** eventos aleatórios no Overworld (em média a cada ~15 min de jogo, só 1 nave por vez): a nave pode **passar pelo céu abduzindo mobs**, **abduzir o jogador** ou **pousar e soltar alienígenas**. Quatro formatos: disco, oval, orgânico (com tentáculos) e a esfera vermelha brilhante.
  - **Abdução do jogador:** um raio puxa você, você fica preso numa **gaiola** sob a nave por ~10 s (leva 1 de dano a cada 1,25 s, sem morrer) e depois volta ao lugar de onde foi abduzido, com uma **modificação permanente aleatória** (boa, ruim, neutra ou mista; até 3 de cada). Exemplo: +40 de vida máxima e −15% de velocidade. Guardado no jogador (sobrevive à morte). `/ufo limpar [jogador]` remove tudo.
  - **Pouso:** Eagle River (nave disco): 2–3 seres pequenos de traje trocam **1 balde de água por 4 panquecas** (neutros, 14 de vida, 2 de dano). Nave oval: os pequenos vêm generosos e dão um item. Nave orgânica: os pequenos vêm hostis. Esfera vermelha (Voronezh): 2 gigantes de ~3,5 blocos com 3 olhos (o do meio gira e emite luz vermelha), mais 1–2 robôs-caixa acompanhantes; todos hostis (60 e 20 de vida; 8 e 4 de dano). Depois de 5 min (ou sem ocupantes) a nave decola levando quem sobrou.
  - **Mothman:** humanoide alado de pelagem escura e olhos vermelhos brilhantes, 1,8 ou 2 blocos de altura, 30 de vida, 5 de dano, **neutro**; surge em florestas (spawn natural e à noite perto do jogador). Planeia sem dano de queda.
  - Item novo: **Panqueca**. Ovos de geração dos 4 seres. Comando (op): `/ufo passagem`, `/ufo abduzir [jogador]`, `/ufo pouso [disco|oval|organica|esfera]`, `/ufo limpar [jogador]`.
  - Modelos/texturas geradas por `tools/gerar_ufo_modelos.py` (feitos por IA). Vida, dano, tempos e valores das modificações são escolhas minhas. O OVNI não é salvo no mundo; se você sair no meio da abdução, volta ao lugar original ao entrar.


## 1.98.0
- **Bounty Hunters (novo):** alienígena cinza-azulado de padrão hexagonal com núcleo azul brilhante no peito, 5 olhos azuis, antena, máscara de respiração, ombreiras grandes, cinto, luvas-blindadas e pistola laser (modelo baseado na descrição das suas imagens; feito por IA). **400 de vida, 40 de dano corpo a corpo**, pistola laser de **700 por tiro**, que alterna entre **modo tiro** (2 tiros) e **modo feixe** (1 s de feixe contínuo; cada pulso do feixe dá 100 de dano, valor meu). De perto (menos de 3 blocos) usam o corpo a corpo.
  - **Neutros/passivos**, vivem em **bando** (alertam uns aos outros quando um é ferido), **abrem portas** e usam armas.
  - **Capturam mobs** (animais, aldeões e monstros de até 100 de vida, sem nome/domesticados) em **caixas tecnológicas** (aparece uma caixa nos braços deles) e andam até a nave.
  - **Amizade:** ajudar a capturar (ferir o mob que eles vão capturar) dá +2; dar uma **muda de árvore** (clique direito) dá +1; ferir um deles ou a nave tira pontos. Com 5 ou mais vocês são amigos: eles e a nave te defendem. Comando de teste: `/bounty amizade <valor>`.
  - Quem recebe uma **muda** guarda e leva para a nave (interpretei "entregar a muda para a árvore" como entregar para a nave, que leva ao planeta).
- **Nave dos Bounty Hunters (novo):** casco de ovo prateado, para-brisa azul-escuro, dois braços laterais com anéis propulsores azuis, antena com luz azul, faixas ciano e bocais sob a barriga. **4000 de vida**, lasers iguais aos das armas (700) e os **mísseis do submarino**.
  - Evento aleatório no Overworld (1 nave por vez): chega do céu perto de um jogador e solta 3–4 hunters. Fica pairando sobre o bando.
  - **Cordas** (linhas de partículas): só puxa um hunter para dentro **quando ele está em perigo** (menos de 40% de vida; volta curado depois de ~12 s sem ameaça) **ou quando ele já leva um mob/muda**. Ela mesma também **abduz mobs** por cordas e **árvores** naturais inteiras (troncos + folhas) para levar ao planeta.
  - **Defende** os hunters e, se você for amigo, você; atira laser e míssil em quem ataca.
  - Depois de ~8 min (ou com carga cheia/sem tripulação) puxa quem sobrou e sobe ao espaço, **entregando tudo ao planeta**.
  - **Derrotada** (vida a zero): fica desativada, cai no chão e você assume o controle clicando com o botão direito. **Pilotagem:** olhe para onde quer ir + W/A/S/D; botão esquerdo = laser, botão direito = míssil; até 3 passageiros; em 1ª pessoa o casco some para você enxergar.
- **Planeta dos Bounty Hunters (novo, dimensão `netheritesupremo:bounty_planet`):** mundo plano, dia fixo, começa com terra seca e só uma plataforma de pouso. **Só se chega de nave:** suba com a nave acima da atmosfera (altura 300 no Overworld) e você é levado para lá; para voltar, suba de novo (altura 236 no planeta). Cada entrega solta os mobs capturados e os hunters, planta árvores e o chão vira grama, então o planeta vai ganhando vida (até 12 hunters lá).
- Ovos de geração do Bounty Hunter e da nave. Comandos (op): `/bounty chegada`, `/bounty nave [propria]` (propria = nave sua, para testar), `/bounty planeta [jogador]`, `/bounty entrega` (entrega de teste), `/bounty amizade <valor>`.
- Modelos/texturas gerados por `tools/gerar_bounty_modelos.py` (feitos por IA, a partir de descrição; podem diferir das imagens). Vida, danos, tempos, alcance das cordas e o planeta são escolhas minhas. Não testado no jogo.
