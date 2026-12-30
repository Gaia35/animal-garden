# Animal Garden

A Fabric mod for Minecraft 1.21.11. Animals shape the land around them:
cows eat tall grass, chickens peck grass, animals drop seeds, and animals that
stand on grass make flowers grow. Different species near each other can grow
new mixed flowers.

Needs Fabric Loader 0.17.3+, Fabric API 0.141.3+1.21.11 and Java 21.
Put the mod on the server and on the client (the flowers are new blocks, so
the client needs the mod to see them).

## What animals do

All animals in this list do their roll once every 5 seconds (100 ticks). Only
animals within 24 blocks of a player are checked.

Covered animals: cow, pig, chicken, horse, goat.

1. **Flowers on grass.** An animal that stands on grass has a chance to make a
   flower appear on a nearby grass block (up to 3 blocks away). The flower is
   from the animal's own family.
2. **Mixed flowers.** If an animal of a different covered species is within
   8 blocks, a flower that appears has the mixed flower chance to be the mixed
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
   melon, pumpkin, torchflower or pitcher seeds.
7. **Gamerule.** Cow eating and chicken pecking respect `doMobGriefing`. With
   `doMobGriefing false` they do nothing. Flowers and seeds still happen.

## Flower families (normal flowers)

| Animal | Flowers |
| --- | --- |
| Cow | Buttercup, Meadow Clover |
| Pig | Pinkbell, Sweet Daisy |
| Chicken | Chickweed, Goldspire |
| Horse | Blue Flax, Wild Oat |
| Goat | Snowdrop, Mountain Thistle |

## Mixing rules (mixed flowers)

When a flower grows for species A and species B is within 8 blocks, the mixed
flower chance decides between A's own flower and the mixed flower of A + B.

| Pair | Mixed flower |
| --- | --- |
| Cow + Pig | Moo Rose |
| Cow + Chicken | Yolk Lily |
| Cow + Horse | Meadowbell |
| Cow + Goat | Alpine Poppy |
| Pig + Chicken | Pecker Peony |
| Pig + Horse | Dusty Dahlia |
| Pig + Goat | Bramble Rose |
| Chicken + Horse | Sunny Aster |
| Chicken + Goat | Peak Crocus |
| Horse + Goat | Summit Iris |

Every flower is a real flower block. It has an item, a 16x16 texture, a block
model, a loot table (it drops itself), a name, and it is in the `NATURAL`
creative tab and in the vanilla `flowers` and `small_flowers` block tags.
Flowers can also be used in suspicious stew like other small flowers.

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

All numbers are percent (0 to 100) and are saved in `config/animalgarden.json`.

| Key | What it controls | Default |
| --- | --- | --- |
| `flowerSpreadChance` | Chance per roll that an animal on grass makes a flower appear | 4% |
| `mixedFlowerChance` | Chance that a flower is the mixed kind when another species is near | 35% |
| `chickenPeckChance` | Chance per roll that a chicken pecks a grass block to dirt | 2% |
| `seedDropChance` | Chance per roll that an animal drops a seed | 2% |
| `cowEatChance` | Chance per roll that a cow looks for tall grass and starts eating | 50% |
| `cowRefuseChance` | Chance that a cow decides not to eat when it already found tall grass | 25% |
| `goatTweaksEnabled` | On/off: goats jump one third as high and only ram goats | true |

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
/gardenconfig set <key> <value>   (0-100 for a slider, true/false for a toggle)
/gardenconfig reset <key>     put one value back to default
/gardenconfig reset all       put all values back to default
```

## Build

```
gradle build
```

The jar is `build/libs/animalgarden-1.0.1.jar`. The GitHub workflow also builds
the jar and, for a tag like `v1.0.1`, makes a release with the jar and a
`.jar.txt` copy of it.

The blockstate, block model, item model and loot table of every flower are
generated at build time from `tools/flowers.json`, so a flower swap only needs
one line in that list, the 16x16 texture in
`src/main/resources/assets/animalgarden/textures/block/`, and the name in the
lang file and `FlowerCatalog.java`.

## Test list

1. Put the jar in `mods` on the client and the server (or singleplayer).
2. Sit near a cow next to tall grass for a minute or two. The cow should stop,
   lower its head, chew, and the tall grass should disappear. Short grass
   should never be eaten. Raise `cowRefuseChance` to 100% and check that the
   tall grass stays.
3. Stand with cows on grass for a few minutes. Buttercups and Meadow Clovers
   should appear. No tall grass or short grass should be placed.
4. Put cows and pigs within 8 blocks of each other on grass. Over time Moo
   Roses should appear next to the cow-only flowers.
5. Put chickens on grass for several minutes. Every now and then one grass
   block turns to dirt with particles. Raise `chickenPeckChance` to 100% to see
   it faster.
6. Wait near animals and watch the ground for dropped seeds.
7. Open the slider screen with `/animalgarden` (or the Key Binds button). Move
   the Flower spread slider: the yellow tick stays at the default and the
   value shows `(default 4%)`. Press **Reset**: the slider goes back to 4%.
   Check `config/animalgarden.json` changed and stayed after a restart.
8. On a dedicated server try `/gardenconfig set flowerSpreadChance 10`,
   `/gardenconfig get`, `/gardenconfig reset all`.

### Test list for 1.0.1

1. Open the slider screen with `/animalgarden`. Drag the Flower spread slider
   past 4%: the handle should catch and hold on the yellow tick for a moment,
   then move on as you keep dragging. Check the label still shows
   `(default 4%)` and Reset still puts it back to 4%.
2. Watch a goat make a long jump. It should jump about one third as high as
   before.
3. Put a goat near a cow, pig or sheep. The goat should not ram it. Put two
   goats together: they still ram each other. A player can still be rammed as
   in vanilla.
4. Set `goatTweaksEnabled` to `false` (toggle in the screen or
   `/gardenconfig set goatTweaksEnabled false`). Goats should behave like
   vanilla again. Set it back to `true` (default).
