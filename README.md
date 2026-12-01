# Exact Armor Texture (Fabric, Minecraft 1.21.4)

Client-side mod. Worn armor is drawn with exactly the texture from your active resource pack:
no armor trim overlay, no enchantment glint, no dye tint on leather armor.

- Toggle in game: **J** (rebind under Controls > Exact Armor Texture)
- Config: `config/exactarmortexture.json` (`enabled`, `hideTrims`, `hideGlint`, `ignoreDye`)
- Needs: Fabric Loader 0.16.9+, Fabric API, Java 21

## Build

Needs JDK 21 and Gradle 8.11 or newer, with internet access.

    gradle wrapper --gradle-version 8.12   # once
    ./gradlew build

The jar is `build/libs/exact-armor-texture-1.0.0.jar`. Put it in `.minecraft/mods`.

## How it works

In 1.21.4 all worn armor goes through `EquipmentRenderer.render`. The mixin swaps the item
for a copy without the trim and glint data before rendering, and forces the dye color to
white. The base layer texture still comes from your pack
(`assets/<namespace>/equipment/*.json` and `textures/entity/equipment/...`).

## Not covered

The inventory icon of an armor piece is an item model, not the worn texture, so it is
unchanged. Packs that swap armor with OptiFine CIT need a CIT-capable mod such as
Continuity or Citresewn, which this mod does not replace.
