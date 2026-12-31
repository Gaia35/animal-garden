# Animal Garden

A Fabric mod for Minecraft 1.21.11. Animals shape the land around them:
cows walk to and eat tall grass, chickens peck grass, animals drop seeds, and
animals that stand on grass make vanilla Minecraft flowers or mushrooms grow.
Different species near each other can grow a different vanilla flower (a mixed
flower). Near a river or ocean a player can find a flush of mushrooms grow
on the grass.

Needs Fabric Loader 0.17.3+, Fabric API 0.141.3+1.21.11 and Java 21.
Put the mod on the server and on the client.

## What animals do

Animals in this list roll once every 30 seconds (600 ticks). Only animals
within 24 blocks of a player are checked. The percent value is how often:
a higher percent means more flowers, seeds, pecks and eating.

Covered animals: cow, pig, chicken, horse, goat.

1. **Flowers on grass.** An animal that stands on grass has a chance to make a
   vanilla flower appear on a nearby grass block (up to 20 blocks away). The
   spot is picked uniformly at random in that 20 block radius. The flower is
   from the animal's own family.
2. **Mixed flowers.** If an animal of a different covered species is within
   20 blocks, a flower that appears has the mixed flower chance to be the mixed
   flower of the two species instead. More species nearby gives more pairs to
   pick from, so more mixed kinds can appear.
3. **No tall flowers, no tall grass.** Animals only place one-block flowers.
   Sunflower, Lilac, Rose Bush and Peony (the two-block tall flowers) are not
   used by animals. Animals never place tall grass or short grass.
4. **Cows walk to tall grass and eat it.** A cow looks for tall grass within
   12 blocks. The nearest few spots are picked from at random. If it finds
   tall grass, it first rolls the "not eating" chance: if that passes, the cow
   decides not to eat and the tall grass stays. Otherwise the cow walks to the
   tall grass, stops, lowers its head far down (25 ticks), chews with a clear
   up-and-down head bob (35 ticks), and the tall grass then disappears with
   grass break particles. Cows never eat short grass, and short grass is never
   touched by this mod.
5. **Chickens peck.** A chicken pecks the grass block it is standing on, or a
   grass block in its 5x5 area when the block under it cannot be pecked. The
   block turns to dirt with grass break particles and a grass sound, just like
   a sheep eating grass, but no sheep is there. No custom animation.
6. **Seed drops.** Animals drop one vanilla seed: wheat, beetroot, melon,
   pumpkin or pitcher seeds. Torchflower seeds are not dropped.
7. **Gamerule.** Cow eating and chicken pecking do not depend on
   `doMobGriefing`. They work with the gamerule on or off.
8. **Mushroom flushes near water.** See below.

## Mushroom flushes near water

Every 30 seconds each player rolls the mushroom flush chance. A flush can
happen only when:

- a river or ocean biome is within 50 blocks of the player, and
- there are grass blocks with air above them near the player.

The chance grows with the local difficulty of the area (the Minecraft value
that rises the longer you stay in one area and stops at about 6.75). At low
local difficulty the chance is 20% of the slider value; at local difficulty
6.0 and higher it is the full slider value (the cap). So the longer you stay
in the same area, the higher the chance, up to the cap.

When a flush happens, a natural patch of 2 to 64 red and brown mushrooms
appears on grass blocks near the player. Most flushes are 9 to 16 mushrooms,
some are small (2 to 8) and a few are big (17 to 64). Mushrooms never appear
in water. Red mushrooms are placed with a forced state so they stay in
daylight.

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
flower chance decides between A's own flower and the mixed flower of A + B.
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

## Changes in 1.0.6

- **Roll time is now 30 seconds** instead of 5 seconds (600 ticks).
- **Percent is frequency.** Higher percent = flowers, seeds, pecks and cow
  eating happen more often. The roll happens every 30 seconds.
- **How to set 0.03.** The slider moves in steps of 0.1, so 0.03 is set with
  the command: `/gardenconfig set flowerSpreadChance 0.03`. The command now
  takes up to two decimals and shows them (for example `0.03%`). The JSON file
  also saves 0.03.
- **Defaults rechecked for the 30 second roll** so the real-time rate stays
  about the same as 1.0.5: flower spread 6.0%, seed drop 3.0%, chicken peck
  12.0%, mixed flower 35.0%, cow eat 50.0%, cow not eating 25.0%, mushroom
  flush 6.0%. See the table below for what each default means in minutes.
- **Chickens** now peck the grass block they stand on first, like a sheep
  eating grass. If that block cannot be pecked, they pick another grass block
  in the 5x5 area. The block turns to dirt with grass break particles and a
  grass sound.
- **Cows** now walk to tall grass (within 12 blocks), stop, lower the head far
  down, chew with a clear head bob, then the tall grass is removed. The eating
  state is synced so the client shows the head-down animation.
- **Horse** spreads Brown Mushroom and Red Mushroom as its own flowers, and
  mixes with the other species like the others.
- **Two-block tall flowers removed** from the lists and from all mixed pairs:
  Sunflower, Lilac, Rose Bush and Peony. Only one-block flowers stay.
- **New feature: mushroom flushes near water.** A new slider,
  `mushroomFlushChance` (default 6.0%), controls flushes of 2 to 64 red and
  brown mushrooms on grass within 50 blocks of a river or ocean. The chance
  grows with the local difficulty of the area, up to the slider value.
- Everything from 1.0.5 that still applies is kept (0.1 slider steps, yellow
  default tick, snap to default, decimal saving, cow/chicken without a
  `doMobGriefing` check, no Cactus Flower or Torchflower).

## Changes in 1.0.5

- Every percent slider moves in steps of 0.1 from 0 to 100. Values show one
  decimal.
- Seed drop chance default was 0.5%. Flower spread chance default was 1.0%.
- Cow eating and chicken pecking used a full area scan.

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

All numbers are percent from 0 to 100. The slider moves in steps of 0.1; the
command takes up to two decimals (like `0.03`). Values are saved in
`config/animalgarden.json`. 0 turns a chance off. One roll happens every
30 seconds for each animal near a player.

| Key | What it controls | Default |
| --- | --- | --- |
| `flowerSpreadChance` | How often an animal on grass makes a flower appear | 6.0% |
| `mixedFlowerChance` | Chance that a flower is the mixed kind when another species is near | 35.0% |
| `chickenPeckChance` | How often a chicken pecks a grass block to dirt | 12.0% |
| `seedDropChance` | How often an animal drops a seed | 3.0% |
| `cowEatChance` | How often a cow looks for tall grass and starts walking to it | 50.0% |
| `cowRefuseChance` | Chance that a cow decides not to eat when it already found tall grass | 25.0% |
| `mushroomFlushChance` | Flush chance at the cap (near water, high local difficulty) | 6.0% |
| `goatTweaksEnabled` | On/off: goats jump one third as high and only ram goats | true |

### What the defaults mean in time (30 second roll)

One roll every 30 seconds = 2 rolls per minute.

| Setting | Default | Average time for one animal / one player |
| --- | --- | --- |
| Flower spread | 6.0% | about one flower per animal every 8 min 20 s |
| Seed drop | 3.0% | about one seed per animal every 16 min 40 s |
| Chicken peck | 12.0% | about one pecked block per chicken every 4 min 10 s |
| Cow eat | 50.0% | a cow looks for tall grass about every 1 minute (then walks and eats about 1 min 15 s) |
| Mushroom flush | 6.0% | at cap (high local difficulty): about one flush every 8 min 20 s. At low local difficulty: about every 42 min. |

Other examples:
- 0.3% flower spread: 333 rolls = 10,000 seconds = about 2 h 47 min per
  animal. Five animals near each other make it about once in 33 minutes.
- 0.1% (lowest slider step that is not 0): 1,000 rolls = 30,000 seconds =
  about 8 h 20 min per animal.
- 0.03% (command only): 3,333 rolls = 100,000 seconds = about 27 h 47 min per
  animal. Five animals: about 5 h 33 min.

### Open the slider screen

- Run `/animalgarden` in chat (or `/animalgarden config`). This is a
  client-side command, so it works in singleplayer and on servers with or
  without the mod.
- Or open Options -> Controls -> Key Binds and click the **Animal Garden...**
  button at the top right.
- Or (on any server, also dedicated) use the server commands below.

Every row has:
- a slider; **a yellow tick on the track marks the default value**, and the
  label also shows `(default X%)`;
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
/gardenconfig set <key> <value>   (0-100, up to two decimals like 0.03; true/false for a toggle)
/gardenconfig reset <key>     put one value back to default
/gardenconfig reset all       put all values back to default
```

## Build

```
gradle build
```

The jar is `build/libs/animalgarden-1.0.6.jar`. The GitHub workflow also builds
the jar and, for a tag like `v1.0.6`, makes a release with the jar and a
`.jar.txt` copy of it.

## Test list

1. Put the jar in `mods` on the client and the server (or singleplayer).
2. Sit near a cow next to tall grass (a few blocks away) for a minute or two.
   The cow should walk to the tall grass, stop, lower its head, chew with a
   clear head bob, and the tall grass should disappear with particles. Short
   grass should never be eaten. Raise `cowRefuseChance` to 100% and check that
   the tall grass stays. Also try with `/gamerule doMobGriefing false`: eating
   still works.
3. Put a chicken in a small pen on grass for a few minutes. The grass block
   it stands on should turn to dirt with grass particles and a grass sound.
   Raise `chickenPeckChance` to 100% to see it faster.
4. Stand with cows on grass for a while. Dandelions and Oxeye Daisies should
   appear. No tall grass, short grass or two-block tall flowers should be
   placed.
5. Put cows and pigs within 20 blocks of each other on grass. Over time
   Cornflowers (mixed) should appear next to the cow-only flowers. Put a
   horse near cows: Brown/Red Mushrooms (horse own) and Blue Orchid (mixed)
   should appear.
6. Stay near a river or ocean on grass. Over time a patch of red and brown
   mushrooms should appear on the grass, most often 9 to 16. Raise
   `mushroomFlushChance` to 100% and stand in the same spot for a while to see
   it faster. Check that no mushroom appears in water and none far from water.
7. Wait near animals and watch the ground for dropped seeds.
8. Open the slider screen with `/animalgarden` (or the Key Binds button). Move
   the Flower spread slider: the yellow tick stays at the default and the
   value shows `(default 6%)`. Press **Reset**: the slider goes back to 6%.
   Check `config/animalgarden.json` changed and stayed after a restart.
9. On a dedicated server try `/gardenconfig set flowerSpreadChance 0.03`,
   `/gardenconfig get flowerSpreadChance` (it should show 0.03%),
   `/gardenconfig reset all`.
