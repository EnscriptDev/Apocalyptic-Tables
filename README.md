# Apocalyptic Tables

Find loaded guns, ammo, medicine and tools in fresh chests. Hostile mobs killed by players and fishing catches can also drop supplies. Existing loot stays in place.

## Install

Put the matching jar in `mods` on your Forge server or single-player instance. Use Java 17. Content mods are optional.

| Minecraft | Tested Forge | Tested TaCZ | Guns Without Roses |
| --- | --- | --- | --- |
| 1.18.2 | 40.3.0 | 1.1.4-hotfix2 | 1.0.14 |
| 1.19.2 | 43.5.0 | 1.1.4-hotfix2 | 1.1.1 |
| 1.20.1 | 47.4.32 | 1.2.0-hotfix2 | 2.6.3 |

Open **Mods > Apocalyptic Tables > Config** to choose how much loot to add. Servers use [the same tiers](docs/configuration.md) in their config.

**Abundant** is the default. Each eligible chest rolls for medicine, ammo and a tool or weapon, with an 80% chance of a firearm. **Surplus** raises that to two different guns and three ammo types when space and variety allow.

[TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) guns come loaded with matching ammo. The mod reads installed gun packs and rolls another caliber separately. Other mods use item names and tags. Empty categories fall back to vanilla items.

## Build

Use JDK 17. Replace `1.20.1` with another supported version as needed.

```sh
./gradlew -Pmc=1.20.1 build runGameTestServer
./gradlew -Pmc=1.20.1 -PwithTacz runGameTestServer
./gradlew -Pmc=1.20.1 -PwithGear runGameTestServer
```

Upload each jar from `build/<version>/libs/` separately on CurseForge or Modrinth. Select Forge and the exact Minecraft version. Use the [icon](src/main/resources/icon.png) and [BSD 3-Clause license](LICENSE).
