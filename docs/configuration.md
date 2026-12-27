# Loot settings

For single-player, open **Mods > Apocalyptic Tables > Config**. Choose a tier and click **Done**. On a dedicated server, set `abundance` in `config/apocalyptictables-common.toml` and restart. The host controls loot for everyone.

| Tier | Containers | Hostile kills | Fishing | Rounds per stack |
| --- | ---: | ---: | ---: | ---: |
| `OFF` | 0% | 0% | 0% | 0 |
| `SCARCE` | 25% | 6% | 5% | 8–16 |
| `STOCKED` | 60% | 15% | 12% | 16–32 |
| `ABUNDANT` | 100% | 25% | 20% | 32–64 |
| `SURPLUS` | 100% | 50% | 40% | 64–128 |

These are the default chances of a bonus. Stacks respect each item’s limit. Only fresh loot rolls change. Reopening a container never restocks it.

## Per-world settings

Edit `serverconfig/apocalyptictables-server.toml` in the world folder and restart. The selected tier scales the base percentages by 0%, 25%, 60%, 100% or 200%, capped at a 100% chance.

| Setting | Effect |
| --- | --- |
| `containerChance`, `firearmChance` | Base chances of bonus supplies and a gun in a boosted container |
| `hostileChance`, `fishingChance` | Base chances of one bonus stack |
| `autoDetect` | Recognize common item names and shared tags |
| `tacz` | Include TaCZ and its gun packs |
| `excludedTaczVariants` | Skip specific guns or ammo. Excluding ammo also skips guns that require it. |
| `extraTables` | Treat additional loot table IDs as containers |
| `excludedTables` | Skip these tables even if listed in `extraTables` |

Default paths include `chests/`, `chest/`, `containers/`, `barrels/`, `crates/`, `supply_drops/`, `airdrops/` and `loot_bags/` in any namespace. Scripts that bypass Forge loot generation won’t receive bonuses.

To skip starter chests and rocket ammunition, edit the existing entries.

```toml
excludedTables = ["minecraft:chests/spawn_bonus_chest"]
excludedTaczVariants = ["tacz:rpg_rocket"]
```

## Item tags

Add files under `data/apocalyptictables/tags/items/` in a data pack. Choose `firearms.json`, `ammo.json`, `medicine.json`, `weapons.json` or `tools.json`. Use `excluded.json` to override all categories.

For example, this `medicine.json` adds ghast tears to the medicine pool.

```json
{ "values": ["minecraft:ghast_tear"] }
```

Use `/reload` after editing tags. Choose items that work with their default data. Guns from other mods get ammunition from the same namespace when available. Only TaCZ gets exact caliber matching.
