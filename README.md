# Animal Garden

A Fabric mod for Minecraft 1.21.11. Animals shape the land around them:
cows walk to and eat tall grass, chickens peck grass, animals drop seeds, and
animals that stand on grass make vanilla Minecraft flowers or mushrooms grow.
Different species near each other can grow a different vanilla flower (a mixed
flower). Near a river or ocean, and in pine and birch forests, mushrooms can
come out in flushes.

Needs Fabric Loader 0.17.3+, Fabric API 0.141.3+1.21.11 and Java 21.
Put the mod on the server and on the client.

## What animals do

Animals in this list roll once every 30 seconds (600 ticks). Only animals
within 24 blocks of a player are checked.

**Every slider is a frequency in events per hour.** A higher value means the
event happens more often. Minutes between events = 60 / value. 0 turns it off.

Covered animals: cow, pig, chicken, horse, goat.

1. **Flowers on grass.** An animal that stands on grass makes a vanilla flower
   appear on a nearby grass block (up to 20 blocks away). The spot is picked
   uniformly at random in that 20 block radius. The flower is from the
   animal's own family.
2. **Mixed flowers.** If an animal of a different covered species is within
   20 blocks, a flower can be the mixed flower of the two species. The mixed
   flower frequency is compared with the flower spread frequency: 3 per hour
   next to 6 per hour gives 33% mixed flowers.
3. **No tall flowers, no tall grass.** Animals only place one-block flowers.
   Sunflower, Lilac, Rose Bush and Peony (the two-block tall flowers) are not
   used by animals. Animals never place tall grass or short grass.
4. **Cows walk to tall grass and eat it.** A cow looks for tall grass within
   12 blocks. The nearest few spots are picked from at random. If found, the
   cow refuses with a chance from `cowRefuseChance` / `cowEatChance` (15 / 60 =
   25%). Otherwise the cow walks to the tall grass, stops, lowers its head far
   down (25 ticks), chews with a clear up-and-down head bob (35 ticks), and the
   tall grass then disappears with grass break particles. Cows never eat short
   grass, and short grass is never touched by this mod.
5. **Chickens peck.** A chicken pecks the grass block it is standing on, or a
   grass block in its 5x5 area when the block under it cannot be pecked. The
   block turns to dirt with grass break particles and a grass sound, just like
   a sheep eating grass, but no sheep is there. No custom animation.
6. **Seed drops.** Animals drop one vanilla seed: wheat, beetroot, melon,
   pumpkin or pitcher seeds. Torchflower seeds are not dropped.
7. **Gamerule.** Cow eating and chicken pecking do not depend on
   `doMobGriefing`. They work with the gamerule on or off.
8. **Mushroom flushes.** See below.

## Mushroom flushes

A flush is one rare event. When it starts, the total amount of mushrooms is
decided. The mushrooms then come out over time in small groups of 1 to 3
mushrooms, with about 3 to 7 seconds between groups. Each group is 4 to 15
blocks away from the last group and near the player, on grass blocks only.
Mushrooms never appear in water. So you can pick the first ones, look around,
and see more come out until the whole amount is out.

### River or ocean flush

- When: a player rolls this event while within 50 blocks of a river or ocean
  biome. Any river or ocean biome counts (frozen rivers, deep oceans).
- What: red and brown mushrooms, 2 to 64 in total. Most flushes are 9 to 16
  mushrooms, some are small (2 to 8) and a few are big (17 to 64).
- Slider: `mushroomFlushChance`, default 1.0 per hour.

### Forest red flush

- When: a player rolls this event while in one of these biomes: taiga, old
  growth pine taiga, old growth spruce taiga, snowy taiga, birch forest, old
  growth birch forest.
- What: red mushrooms only, 1 to 12 in total, in the same small groups of 1
  to 3.
- Slider: `forestMushroomChance`, default 0.1 per hour (about once per 10
  hours spent in these forests).

There is no local difficulty link. The flush chance is the same at any
difficulty and in any area.

## Flower families (vanilla flowers and mushrooms)

| Animal | Flowers |
| --- | --- |
| Cow | Dandelion, Oxeye Daisy |
| Pig | Pink Petals, Pink Tulip |
| Chicken | Azure Bluet, Orange Tulip |
| Horse | Brown Mushroom, Red Mushroom |
| Goat | Lily of the Valley, Allium |

## Mixing rules (mixed vanilla flowers)

When a flower grows for species A and species B is within 20 blocks, the mixed
flower frequency decides between A's own flower and the mixed flower of A + B.
All mixed flowers are one block tall.

| Pair | Mixed flower |
| --- | --- |
| Cow + Pig | Cornflower |
| Cow + Chicken | Poppy |
| Cow + Horse | Blue Orchid |
| Pig + Chicken | Red Tulip |
| Pig + Horse | Wildflowers |
| Pig + Goat | Open Eyeblossom |
| Chicken + Horse | Pink Petals |
| Chicken + Goat | White Tulip |
| Horse + Goat | Closed Eyeblossom |

Cow + Goat has no mixed flower: only the cow's own flower can grow there.

Every flower is a real vanilla block placed directly in the world. The mod adds
no new blocks, items or textures. Sunflower, Lilac, Rose Bush and Peony are not
used. Some single-block flowers are used by more than one family or mix.

Notes:
- Pink Petals are placed as one petal cluster. You can bonemeal them in vanilla
  to get more petals.
- Eyeblossoms change between open and closed with the day and night cycle, as
  in vanilla. So a placed Open Eyeblossom looks closed at day, and a placed
  Closed Eyeblossom can open at night.
- Torchflower is not used, because that block needs farmland. Cactus Flower
  and Wither Rose are skipped as requested.

## Changes in 1.0.7

- **All sliders are now frequencies in events per hour.** Higher value = more
  often. Minutes between events = 60 / value. One roll is still every 30
  seconds. The slider step is still 0.1, the yellow default tick, snap and
  Reset buttons are the same. The command still takes two decimals like 0.03.
- **New slider `forestMushroomChance`** for the forest red mushroom flush
  (default 0.1 per hour). The river/ocean flush slider is now
  `mushroomFlushChance` (default 1.0 per hour).
- **New: red mushroom flush in pine and birch forests.** In taiga, old growth
  pine taiga, old growth spruce taiga, snowy taiga, birch forest and old
  growth birch forest, a rare event puts out 1 to 12 red mushrooms near the
  player on grass, in groups of 1 to 3.
- **Mushroom flushes now spread over time.** The flush event decides the
  total amount once. Then groups of 1 to 3 mushrooms come out every 3 to 7
  seconds, each group 4 to 15 blocks from the last one and near the player, on
  grass only, never in water.
- **Local difficulty link removed.** The flush chance no longer depends on how
  long you stay in an area.
- **River/ocean flush kept:** same 50 block check for river or ocean water,
  red and brown mushrooms, 2 to 64 per flush with most 9 to 16.
- Everything from 1.0.6 that still applies is kept: cow walks to tall grass
  and lowers its head, chicken pecks the grass under itself, horse spreads
  mushrooms, only one-block flowers, 30 second roll, 0.1 slider steps.

## Changes in 1.0.6

- Roll time changed to 30 seconds.
- 0.03 can be set with the command.
- Cows walk to tall grass and lower the head, chickens peck the grass under
  them, horse spreads mushrooms, tall flowers removed, mushroom flushes added.

## Changes in 1.0.5

- Every slider moves in steps of 0.1. Values show one decimal.

## Changes in 1.0.4

- Cactus Flower and Torchflower are not used. Torchflower seeds are not in the
  seed drop list.
- Cow eating and chicken pecking no longer depend on `doMobGriefing`.

## Changes in 1.0.3

- A new flower can appear up to 20 blocks from the animal. The mixed flower
  check uses 20 blocks.

## Changes in 1.0.2

- The invented flower blocks are gone. Animals grow real vanilla flowers.

## Changes in 1.0.1

- **Slider snap.** As you drag a slider past its default value, the handle
  catches and holds on the default for a moment, then moves on if you keep
  dragging.
- **Goat jump.** A goat's long jump goes one third as high as vanilla.
- **Goat ram.** With `goatTweaksEnabled` (default `true`), a goat only rams
  other goats. Players and armor stands keep the vanilla rule.

## Sliders and defaults

All numbers are frequencies in events per hour, from 0 to 100. The slider moves
in steps of 0.1; the command takes up to two decimals (like `0.03`). Values
are saved in `config/animalgarden.json`. 0 turns an event off. One roll happens
every 30 seconds for each animal near a player and for each player.

| Key | What it controls | Default |
| --- | --- | --- |
| `flowerSpreadChance` | How often an animal on grass makes a flower appear | 6.0 per hour |
| `mixedFlowerChance` | Mixed flower frequency when another species is near (compared with flower spread) | 3.0 per hour |
| `chickenPeckChance` | How often a chicken pecks a grass block to dirt | 12.0 per hour |
| `seedDropChance` | How often an animal drops a seed | 3.0 per hour |
| `cowEatChance` | How often a cow looks for tall grass | 60.0 per hour |
| `cowRefuseChance` | How often a cow refuses tall grass (refusal chance = this / cowEatChance) | 15.0 per hour |
| `mushroomFlushChance` | How often a river/ocean flush event starts for a player near water | 1.0 per hour |
| `forestMushroomChance` | How often a forest red flush event starts for a player in pine/birch forests | 0.1 per hour |
| `goatTweaksEnabled` | On/off: goats jump one third as high and only ram goats | true |

### What the defaults mean in time

Minutes between events = 60 / value. With the defaults:

| Setting | Default | Average time |
| --- | --- | --- |
| Flower spread | 6.0 per hour | one flower per animal every 10 minutes |
| Mixed flower | 3.0 per hour | with another species near: 33% of flowers are mixed (3 / (6 + 3)) |
| Chicken peck | 12.0 per hour | one pecked block per chicken every 5 minutes |
| Seed drop | 3.0 per hour | one seed per animal every 20 minutes |
| Cow looks for tall grass | 60.0 per hour | every 1 minute |
| Cow refuses | 15.0 per hour | 25% of lookups refused (eats about every 1 min 20 s) |
| River/ocean flush | 1.0 per hour | about one flush event per hour near a river or ocean |
| Forest red flush | 0.1 per hour | about one flush event per 10 hours in pine/birch forest |

Other values:
- 0.3 per hour = one event every 3 h 20 min.
- 0.03 per hour = one event every 83 h 20 min (about 3.5 days).
- 1.0 per hour = one event every 60 minutes.
- 10.0 per hour = one event every 6 minutes.
- 100.0 per hour = one event every 36 seconds.

Five animals near each other make a flower event about 5 times as often as one
animal: with the default 6.0 per hour that is about once every 2 minutes.

### Open the slider screen

- Run `/animalgarden` in chat (or `/animalgarden config`). This is a
  client-side command, so it works in singleplayer and on servers with or
  without the mod.
- Or open Options -> Controls -> Key Binds and click the **Animal Garden...**
  button at the top right.
- Or (on any server, also dedicated) use the server commands below.

Every row has:
- a slider; **a yellow tick on the track marks the default value**, and the
  label also shows `(default X)`;
- a **Reset** button that puts that slider back to its default;
- **Reset all to defaults** and **Done** at the bottom.

The slider handle snaps to the default value when dragged past it: it holds on
the default for a moment, then moves on if you keep dragging.

Under the sliders there is one on/off button for `goatTweaksEnabled` with its
own Reset button.

In singleplayer the screen changes the world's config straight away. On a
dedicated server the screen only changes your own copy, so use the server
commands there:

```
/gardenconfig                 show all values (op level 2)
/gardenconfig get <key>       show one value
/gardenconfig set <key> <value>   (0-100 events per hour, up to two decimals like 0.03; true/false for a toggle)
/gardenconfig reset <key>     put one value back to default
/gardenconfig reset all       put all values back to default
```

## Build

```
gradle build
```

The jar is `build/libs/animalgarden-1.0.7.jar`. The GitHub workflow also builds
the jar and, for a tag like `v1.0.7`, makes a release with the jar and a
`.jar.txt` copy of it.

## Test list

1. Put the jar in `mods` on the client and the server (or singleplayer).
2. Sit near a cow next to tall grass (a few blocks away) for a minute or two.
   The cow should walk to the tall grass, stop, lower its head, chew with a
   clear head bob, and the tall grass should disappear with particles. Short
   grass should never be eaten. Set `cowRefuseChance` to `60` with
   `cowEatChance 60` and the cow should always refuse. Also try with
   `/gamerule doMobGriefing false`: eating still works.
3. Put a chicken in a small pen on grass for a few minutes. The grass block
   it stands on should turn to dirt with grass particles and a grass sound.
   Raise `chickenPeckChance` to `50` to see it faster.
4. Stand with cows on grass for a while. Dandelions and Oxeye Daisies should
   appear. No tall grass, short grass or two-block tall flowers should be
   placed.
5. Put cows and pigs within 20 blocks of each other on grass. Over time
   Cornflowers (mixed) should appear next to the cow-only flowers. Put a
   horse near cows: Brown/Red Mushrooms (horse own) and Blue Orchid (mixed)
   should appear.
6. Near a river or ocean on grass, set `mushroomFlushChance 30` and wait. A
   flush should start and the mushrooms should come out in groups of 1 to 3
   over some seconds, not all at once. Pick them and look around: more should
   come out until the flush amount (2 to 64) is reached. Check that no
   mushroom appears in water.
7. In a taiga or birch forest on grass, set `forestMushroomChance 30` and wait.
   A flush of 1 to 12 red mushrooms should come out in groups of 1 to 3.
   Check that it does not happen outside those six forest biomes.
8. Wait near animals and watch the ground for dropped seeds.
9. Open the slider screen with `/animalgarden` (or the Key Binds button). Check
   the labels say "per hour" and there are two mushroom flush sliders. Move a
   slider: the yellow tick stays at the default and the value shows
   `(default 6)`. Press **Reset**: the slider goes back. Check
   `config/animalgarden.json` changed and stayed after a restart.
10. On a dedicated server try `/gardenconfig set flowerSpreadChance 0.03`,
    `/gardenconfig get flowerSpreadChance` (it should show `0.03 per hour`),
    `/gardenconfig reset all`.
