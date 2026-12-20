<p align="center">
  <img src="https://lets-do.ch/assets/mod-logos/foundation.webp" alt="[Let's Do] Foundation" width="600">
</p>

Foundation holds the things every Let's Do mod needs but no single mod should own: HUD panels, tooltips, seats, storage
shelves, food with effects, particles, banners, claims and a handful of helpers.

---

## What's inside

| Area | Package | What it gives you | Guide |
|---|---|---|---|
| Ambience | `ambient` | Fireflies around lanterns at night | [Guide](https://lets-do.ch/wiki/foundation/ambience/) |
| Armor | `armor`, `client.armor` | Textured and dyeable armor items, custom 3D armor models, armor sets with set tooltips | [Guide](https://lets-do.ch/wiki/foundation/armor/) |
| Banner | `banner` | The Completionist Banner every mod gets | [Guide](https://lets-do.ch/wiki/foundation/banner/) |
| Blocks | `block` | Facing, line-connecting, stackable, cake, berry bush, sink, wardrobe, dresser, window, shutter … | [Guide](https://lets-do.ch/wiki/foundation/blocks/) |
| Claims | `claim`, `client.claim` | Protected territories from the map, friends, shared territories, loaded chunks, admin commands, Create compat | [Guide](https://lets-do.ch/wiki/foundation/claims/) |
| Compostables | `compostable` | Compostable items on Fabric and NeoForge | [Guide](https://lets-do.ch/wiki/foundation/compostables/) |
| Config | `client.gui` | Foundation's own tooltip config, Let's Do config start screen | [Guide](https://lets-do.ch/wiki/foundation/config/) |
| Creative tabs | `client.creative` | Categories as side tabs on the left of your creative tab, framed tab tooltips | [Guide](https://lets-do.ch/wiki/foundation/creative-tabs/) |
| Flammables | `flammable` | Make blocks burn like wood, wool, hay or plants, or with custom fire odds | [Guide](https://lets-do.ch/wiki/foundation/flammables/) |
| Fog | `client.fog` | Shared biome fog that blends between mods | [Guide](https://lets-do.ch/wiki/foundation/fog/) |
| Food | `food` | Food & drinks with effects, placeable dishes, ingredient effects | [Guide](https://lets-do.ch/wiki/foundation/food/) |
| HUD panels | `overlay` | "Look at a block or entity, see what to do" panels, notices | [Guide](https://lets-do.ch/wiki/foundation/hud-panels/) |
| Menus | `menu` | Filtered slots, result slots with XP | [Guide](https://lets-do.ch/wiki/foundation/menus/) |
| Mimic blocks | `block.mimic`, `client.mimic` | Blocks that take on the texture of an applied block or show a stored block | [Guide](https://lets-do.ch/wiki/foundation/mimic-blocks/) |
| Mob AI | `entity.ai` | Attack goal that waits for the animation, random idle actions | [Guide](https://lets-do.ch/wiki/foundation/mob-ai/) |
| Model templates | `assets/foundation/models` | Shared parent models for cabinets, drawers, tables and wall decorations | [Guide](https://lets-do.ch/wiki/foundation/model-templates/) |
| Particles | `particle`, `registry` | Soup, steam, water, dye splash, feather, firefly, fly, drifting leaves/needles/fluff | [Guide](https://lets-do.ch/wiki/foundation/particles/) |
| Rarity | `rarity` | Custom item rarities: solid, gradient and animated name colors, label line and tooltip frames | [Guide](https://lets-do.ch/wiki/foundation/rarity/) |
| Recipes | `recipe`, `compat` | Recipe unlock book, REI/JEI layout helpers | [Guide](https://lets-do.ch/wiki/foundation/recipes/) |
| Seats | `seat`, `block` | Chairs, benches, anything you can sit on | [Guide](https://lets-do.ch/wiki/foundation/seats/) |
| Storage | `storage` | Shelves / racks that show their items, ready-made wall shelf | [Guide](https://lets-do.ch/wiki/foundation/storage/) |
| Tooltips | `tooltip` | "Can be placed" + `[SHIFT]` details, coloured tooltip borders, attribute icons | [Guide](https://lets-do.ch/wiki/foundation/tooltips/) |
| Tutorials | `overlay` | Step-by-step tips with a progress bar, from code or JSON in a resource pack | [Guide](https://lets-do.ch/wiki/foundation/tutorials/) |
| Utilities | `util`, `render`, `text`, `advancement` | Registration, shapes, dyeing, item rendering, triggers … | [Guide](https://lets-do.ch/wiki/foundation/utilities/) |
| Villager trades | `trade` | Sell and buy trades for emeralds | [Guide](https://lets-do.ch/wiki/foundation/villager-trades/) |
| Villages | `village`, `poi` | Your own buildings in villages with a limit per village, villagers sleeping in modded beds | [Guide](https://lets-do.ch/wiki/foundation/villages/) |
| Woods | `wood`, `client.wood` | Signs, hanging signs, boats and chest boats for custom wood types | [Guide](https://lets-do.ch/wiki/foundation/woods/) |
| Zombie equipment | `entity.equipment` | Items for spawning zombies, without your own mixin | [Guide](https://lets-do.ch/wiki/foundation/zombie-equipment/) |

## Tags

| Tag | Use | Guide |
|---|---|---|
| `#foundation:cake_cutters` (item) | items that cut slices off a `SliceableCakeBlock` | [Blocks](https://lets-do.ch/wiki/foundation/blocks/#cake-cutters) |
| `#foundation:attracts_fireflies` (block) | blocks that get fireflies at night | [Ambience](https://lets-do.ch/wiki/foundation/ambience/) |
| `#foundation:claim_public` (block, entity) | blocks and entities everyone may use inside claims | [Claims](https://lets-do.ch/wiki/foundation/claims/) |

Coming from Farm & Charm's old helpers? See the [migration table](https://lets-do.ch/wiki/foundation/migration/).

---

## Add Foundation to a mod

**1. Publish Foundation locally** (once per Foundation change):

```bash
./gradlew publishToMavenLocal
```

**2. `gradle.properties`**

```properties
foundation_version=1.1.2
```

**3. Root `build.gradle`** – inside `allprojects { repositories { … } }`:

```groovy
mavenLocal()
```

**4. Dependencies** – `include(...)` embeds Foundation into your jar:

```groovy
// common/build.gradle
modCompileOnlyApi("net.satisfy.foundation:foundation-common:${rootProject.foundation_version}") { transitive = false }

// fabric/build.gradle
include(modImplementation("net.satisfy.foundation:foundation-fabric:${rootProject.foundation_version}") { transitive = false })

// neoforge/build.gradle
include(modImplementation("net.satisfy.foundation:foundation-neoforge:${rootProject.foundation_version}") { transitive = false })
```

**5. Declare the dependency**

```json
// fabric.mod.json → "depends"
"foundation": ">=1.1.2"
```

```toml
# neoforge.mods.toml
[[dependencies.your_mod_id]]
modId = "foundation"
type = "required"
versionRange = "[1.1.2,)"
ordering = "AFTER"
side = "BOTH"
```

That's it. Foundation initialises itself – you only register *your* content with it.

---

## Quick start

```java
// client init of your mod
BlockInfoOverlay.registerProvider(new MyInfoProvider());          // HUD panel for your blocks
InfoTooltip.of(MY_SHELF.get()).placeable().details(2).register(); // tooltip with [SHIFT] details
FireflyAmbience.init(MyConfig::fireflies);                        // fireflies, switchable by your config
```

```java
// a chair
public class StoolBlock extends ChairBlock {
    public StoolBlock(Properties properties) {
        super(properties);
    }
}
```

---

## Rules of thumb

Something belongs in Foundation when **all** of these are true:

1. At least two Let's Do mods would use it unchanged.
2. It adds no items, blocks or recipes for a single mod. Content that belongs to the whole collection, like the winter gifts or the Completionist Banner, is the exception.
3. It does not read any mod's config. Mods pass switches in (see `FireflyAmbience.init`, `InfoTooltip.when`).

Everything else stays in the mod. When in doubt, keep it in the mod and move it later.

## Project layout

- `common` – all shared code and resources
- `fabric` / `neoforge` – loader entrypoints only

## Versioning

Foundation follows semantic versioning. Mods declare a minimum version; because every mod embeds its own copy,
the loader picks the newest one. Never remove or rename public API in a minor version.
