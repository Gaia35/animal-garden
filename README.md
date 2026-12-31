# Animal Garden

A Fabric mod for Minecraft 1.21.11. Animals shape the land around them:
cows eat tall grass, chickens peck grass, animals drop seeds, and animals that
stand on grass make vanilla Minecraft flowers grow. Different species near
each other can grow a different vanilla flower (a mixed flower).

Needs Fabric Loader 0.17.3+, Fabric API 0.141.3+1.21.11 and Java 21.
Put the mod on the server and on the client.

## What animals do

All animals in this list do their roll once every 5 seconds (100 ticks). Only
animals within 24 blocks of a player are checked.

Covered animals: cow, pig, chicken, horse, goat.

1. **Flowers on grass.** An animal that stands on grass has a chance to make a
   vanilla flower appear on a nearby grass block (up to 20 blocks away). The
   spot is picked uniformly at random in that 20 block radius. The flower is
   from the animal's own family.
2. **Mixed flowers.** If an animal of a different covered species is within
   20 blocks, a flower that appears has the mixed flower chance to be the mixed
   flower of the two species instead. More species nearby gives more pairs to
   pick from, so more mixed kinds can appear.
3. **No tall grass is made by animals.** Animals never place tall grass or
   short grass.
4. **Cows eat tall grass only.** A cow looks for tall grass within 3 blocks.
   If it finds some, it first rolls the "not eating" chance: if that passes,
   the cow decides not to eat and the tall grass stays. Otherwise the cow
   lowers its head (25 ticks), chews (35 ticks, head bobbing) and the tall
   grass then disappears. Cows never eat short grass, and short grass is never
   touched by this mod.
5. **Chickens peck.** Very rarely a chicken pecks a nearby grass block. The
   block turns to dirt with grass break particles, just like a sheep eating
   grass, but no sheep is there. No custom animation.
6. **Seed drops.** Animals rarely drop one vanilla seed: wheat, beetroot,
   melon, pumpkin or pitcher seeds. Torchflower seeds are not dropped.
7. **Gamerule.** Cow eating and chicken pecking do not depend on
   `doMobGriefing`. They work with the gamerule on or off.

## Flower families (vanilla flowers)

| Animal | Flowers |
| --- | --- |
| Cow | Dandelion, Oxeye Daisy |
| Pig | Pink Petals, Pink Tulip |
| Chicken | Azure Bluet, Orange Tulip |
| Horse | Blue Orchid, Cornflower |
| Goat | Lily of the Valley, Allium |

## Mixing rules (mixed vanilla flowers)

When a flower grows for species A and species B is within 20 blocks, the mixed
flower chance decides between A's own flower and the mixed flower of A + B.

| Pair | Mixed flower |
| --- | --- |
| Cow + Pig | Peony (tall, 2 blocks) |
| Cow + Chicken | Poppy |
| Cow + Horse | Rose Bush (tall, 2 blocks) |
| Pig + Chicken | Red Tulip |
| Pig + Horse | Lilac (tall, 2 blocks) |
| Pig + Goat | Open Eyeblossom |
| Chicken + Horse | Sunflower (tall, 2 blocks) |
| Chicken + Goat | White Tulip |
| Horse + Goat | Closed Eyeblossom |

Cow + Goat has no mixed flower: only the cow's own flower can grow there.

Every flower is a real vanilla block placed directly in the world. The mod adds
no new blocks, items or textures. All 19 slots use a different vanilla flower,
so no flower is repeated.

Tall flowers (peony, rose bush, lilac, sunflower) need two free blocks: the
lower half on grass and air above. If there is no room, the mod tries another
spot. Vanilla handles breaking tall flowers (both halves drop as one item).

Notes:
- Pink Petals are placed as one petal cluster. You can bonemeal them in vanilla
  to get more petals.
- Eyeblossoms change between open and closed with the day and night cycle, as
  in vanilla. So a placed Open Eyeblossom looks closed at day, and a placed
  Closed Eyeblossom can open at night.
- Torchflower is not used, because that block needs farmland. Cactus Flower
  and Wither Rose are skipped as requested.

## Changes in 1.0.5

- Every percent slider now moves in steps of 0.1 from 0 to 100, so values
  like 0.4% are possible. 0 still turns a chance off. Values show one decimal
  (for example "0.4%"). The yellow default tick and the snap to the default
  are unchanged.
- Seed drop chance default is now 0.5% instead of 2%.
- Flower spread chance default stays 1%. At the slowest slow setting, 0.1%,
  one animal makes a flower about once in 83 minutes (1 h 23 min). Five
  animals near each other make it about once in 17 minutes.
- Cow eating fixed: the cow now checks every block within 3 blocks for tall
  grass. Before, it only tried 24 random spots and could miss the grass.
- Chicken pecking fixed: the chicken now checks every grass block in its 5x5
  area. Before, it only tried 10 random spots and could miss the block.
- Cactus Flower and Torchflower are still not used (same as 1.0.4).

## Changes in 1.0.4

- Cactus Flower and Torchflower no longer spread from animals. Cow + Goat
  has no mixed flower, so only the cow's own flower can grow there.
  Torchflower seeds are no longer in the seed drop list.
- Chicken pecking fixed: the mod now looks at the grass under the chicken, so
  a grass block really turns to dirt.
- Cow eating and chicken pecking no longer depend on the `doMobGriefing`
  gamerule. They work with the gamerule on or off.
- Flower spread chance default is now 1% instead of 4%. The other defaults
  and all config keys are the same as in 1.0.3.

## Changes in 1.0.3

- A new flower can appear up to 20 blocks from the animal instead of 3.
  The spot is picked uniformly at random in that 20 block radius. The other
  rules are the same: grass below, air above, room above for tall flowers,
  up to 6 attempts per roll.
- The mixed flower check uses 20 blocks instead of 8. When two animals of
  different species are within 20 blocks, their radii overlap and the mixed
  flower chance applies.
- Sliders, the goat option, the config keys and the defaults are the same as
  in 1.0.2.

## Changes in 1.0.2

- The 20 invented flower blocks are gone: blocks, items, textures, models,
  loot tables, creative tab entries and block tags are removed.
- Families and mixed pairs now point at real vanilla flowers (see the tables
  above). Four mixed flowers are tall vanilla flowers.
- Sliders, snapping, the goat option, the config keys and the defaults are the
  same as in 1.0.1.

## Changes in 1.0.1

- **Slider snap.** As you drag a slider past its default value, the handle
  catches and holds on the default for a moment (like the FOV slider catches on
  Normal), then moves on if you keep dragging. The yellow tick, the
  `(default X%)` label and the Reset buttons are unchanged.
- **Goat jump.** A goat's long jump goes one third as high as vanilla.
  Horizontal speed is not changed.
- **Goat ram.** A goat only rams other goats. It never rams another kind of
  animal. Players and armor stands keep the vanilla rule. Off switch:
  `goatTweaksEnabled` (default `true`); set it to `false` to get vanilla goats
  back. With `true`, both goat changes are active.

## Sliders and defaults

All numbers are percent from 0 to 100, in steps of 0.1 (so 0.4% is possible),
and are saved in `config/animalgarden.json`. 0 turns a chance off.

| Key | What it controls | Default |
| --- | --- | --- |
| `flowerSpreadChance` | Chance per roll that an animal on grass makes a flower appear | 1.0% |
| `mixedFlowerChance` | Chance that a flower is the mixed kind when another species is near | 35.0% |
| `chickenPeckChance` | Chance per roll that a chicken pecks a grass block to dirt | 2.0% |
| `seedDropChance` | Chance per roll that an animal drops a seed | 0.5% |
| `cowEatChance` | Chance per roll that a cow looks for tall grass and starts eating | 50.0% |
| `cowRefuseChance` | Chance that a cow decides not to eat when it already found tall grass | 25.0% |
| `goatTweaksEnabled` | On/off: goats jump one third as high and only ram goats | true |

How slow is slow? Every animal rolls once per 5 seconds. At the lowest
non-zero setting, 0.1%, a roll passes about once in 1000 rolls. That is about
once in 83 minutes (1 h 23 min) for one animal, and about once in 17 minutes
for five animals near each other. The lowest seed drop (0.1%) is the same:
about once in 83 minutes per animal.

### Open the slider screen

- Run `/animalgarden` in chat (or `/animalgarden config`). This is a
  client-side command, so it works in singleplayer and on servers with or
  without the mod.
- Or open Options -> Controls -> Key Binds and click the **Animal Garden...**
  button at the top right.
- Or (on any server, also dedicated) use the server commands below.

Every row has:
- a slider; **a yellow tick on the track marks the default value**, so the
  default is always visible, and the label also shows `(default X%)`;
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
/gardenconfig set <key> <value>   (0-100, step 0.1 for a slider; true/false for a toggle)
/gardenconfig reset <key>     put one value back to default
/gardenconfig reset all       put all values back to default
```

## Build

```
gradle build
```

The jar is `build/libs/animalgarden-1.0.5.jar`. The GitHub workflow also builds
the jar and, for a tag like `v1.0.5`, makes a release with the jar and a
`.jar.txt` copy of it.

## Test list

1. Put the jar in `mods` on the client and the server (or singleplayer).
2. Sit near a cow next to tall grass for a minute or two. The cow should stop,
   lower its head, chew, and the tall grass should disappear. Short grass
   should never be eaten. Raise `cowRefuseChance` to 100% and check that the
   tall grass stays. Also try with `/gamerule doMobGriefing false`: eating
   still works.
3. Stand with cows on grass for a few minutes. Dandelions and Oxeye Daisies
   should appear. No tall grass or short grass should be placed.
4. Put cows and pigs within 20 blocks of each other on grass. Over time
   Peonies should appear next to the cow-only flowers. Move one animal more
   than 20 blocks away, and only the cow-only (or pig-only) flowers should
   appear again.
5. Put chickens on grass for several minutes. Every now and then one grass
   block turns to dirt with particles. Raise `chickenPeckChance` to 100% to see
   it faster.
6. Wait near animals and watch the ground for dropped seeds.
7. Open the slider screen with `/animalgarden` (or the Key Binds button). Move
   the Flower spread slider: the yellow tick stays at the default and the
   value shows `(default 1%)`. Press **Reset**: the slider goes back to 1%.
   Check `config/animalgarden.json` changed and stayed after a restart.
8. On a dedicated server try `/gardenconfig set flowerSpreadChance 0.4`,
   `/gardenconfig get flowerSpreadChance` (it should show 0.4%),
   `/gardenconfig reset all`.

### Test list for 1.0.2

1. Walk near cows on grass and wait. Only vanilla flowers should appear
   (Dandelion, Oxeye Daisy). Check that the mod adds no new flower item in the
   creative menu or the recipe book.
2. Put two species near each other on grass (for example cow and pig). A mixed
   vanilla flower should appear (for cow and pig: Peony, a tall flower).
3. Check a tall mixed flower (Peony, Rose Bush, Lilac or Sunflower): it should
   be two blocks tall, and breaking it should drop one flower and remove both
   halves.
4. Put a goat near a cow, pig or sheep: the goat should not ram it. Two goats
   still ram each other. Set `goatTweaksEnabled` to `false`: goats act vanilla
   again.
