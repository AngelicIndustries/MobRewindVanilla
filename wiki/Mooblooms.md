# Mooblooms

Without extra data, every Moobloom is a Buttercup. Adults occasionally plant a buttercup (40%), dandelion (40%) or sunflower (20%) on grass.

With more than one variety loaded, adults plant their own flower. Tall flowers need two free blocks. Turning off `mobGriefing` stops planting. Right-click with a registered flower to change the variety. You keep the flower. Calves inherit one parent's variety with equal odds. Shearing an adult gives five of its flowers and leaves a regular cow.

## Add flowers to a pack

Save this example as `config/mobrewindvanilla/mooblooms.json` and restart. The server reads the file. For single-player, include it in the client pack.

```json
{
  "habitats": {
    "Flower Fields": [],
    "Poppy Fields": ["poppy"]
  },
  "variants": [
    {"id": "poppy", "flower": "minecraft:red_flower", "meta": 0, "color": "#EF4137"},
    {"id": "blue_orchid", "flower": "minecraft:red_flower", "meta": 1, "color": "#42C7E5"}
  ]
}
```

* Keep each `id` unique and stable across updates. Use lowercase letters, digits and underscores. The built-in `buttercup` is always available. Old saves and missing varieties fall back to Buttercup.
* Use the exact block registry name and its item metadata (default 0). Choose a ground flower derived from `BlockBush` with an item form, a crossed sprite and no tile entity. The vanilla double plant supports sunflower (0), lilac (1), rose bush (4) and peony (5). Missing blocks and duplicate entries produce warnings.
* Set `color` to a six-digit RGB hex value. It tints the golden parts of the Buttercup coat. The head and back show the flower's own sprite.
* A nonempty `habitats` map replaces the mod's default flower forest and meadow selection. Each biome lists the varieties to choose from. An empty list or a list with no available varieties allows all varieties, including Buttercup. Names ignore case and treat underscores as spaces. Biomic hosted islands use the last segment of their biome path. When using Just Another Spawner, also allow `mobrewindvanilla.moobloom` in the desired groups.
* Spawn eggs use the local list or the full selection elsewhere. For a particular variety, use `/summon mobrewindvanilla.moobloom ~ ~ ~ {Variant:"blue_orchid"}`.
