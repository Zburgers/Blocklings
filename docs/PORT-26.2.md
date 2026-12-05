# Blocklings 26.2 port

The behavior baseline is WillR27's Forge 1.18.2 branch at `67e1399` (Blocklings 7.0.0.5, 253 Java files). The mod ID and resource namespace are `blocklings`. The project license is GPL-3.0.

## Original feature inventory

| Feature | Forge 1.18.2 behavior and implementation | Port and verification target |
| --- | --- | --- |
| Spawn and taming | Natural biome spawns and variants chosen by local conditions, standard spawn egg, owner recorded after a one-in-three success roll with the type's food. Taming replaces default wander with follow. | Preserve spawn rules and the survival item interaction. Test natural spawn rules separately from egg spawning and taming. |
| Types and appearance | Grass, dirt, six log species, stone, iron, quartz, lapis, gold, emerald, diamond, netherite, obsidian and glowstone. Natural and current types have separate identities, type stats and mixed textures. Owners may change the current type by crouch-feeding appropriate food. Multiple sizes affect model and hitbox. | Preserve IDs, native textures, combined textures and scale. Inspect entity screenshots and exercise type and save paths. |
| Passive abilities | Type-dependent ability logic in `BlocklingEntity`, including log-type behavior, glowstone lighting, lapis loot and fire immunity. The temporary light block has no obtainable block item. | Preserve passive effects and cleanup. Check light placement and removal and type-specific effects. |
| Owner interactions | Name, healing skill, Packling portable entity item, release of portable item with owner/state, and bound whistle. Whistle records identity/location, returns the loaded Blockling to its owner in the same dimension, and has tooltip/sound feedback. | Keep item IDs and state, add current item model definitions, test inventory/ownership and whistle recipe and behavior. |
| Attributes and progression | Separate combat, mining, woodcutting and farming XP and level counters, aggregate level, hand selection, equipment/type/level/skill modifiers, health, damage, attack speed, armor, toughness, knockback resistance, speed and gathering ranges/speeds. Command paths set primary or natural type, level or XP, and toggle spawn debugging. | Preserve calculation order and XP thresholds. Test XP gain, leveling and command paths. |
| Combat tasks | Retaliate, defend owner, assist owner attacks and independently hunt. Whitelists, attack actions, skill effects, loot collection, equipment wear and XP. | Exercise retaliation and hunting with hostile mobs and verify attack damage and XP. |
| Gathering tasks | Mine ores with ore filters and range. Detect valid trees, chop logs and optionally handle leaves/replant. Harvest crops and replant when unlocked, with separate crop and seed filters. Each uses path/search ranges, item drops and XP. | Run each task on a real small fixture and assert world and inventory changes. |
| Other tasks | Follow, wander, sit, find other Blocklings, patrol with ordered waypoints, deposit/take items from configured containers with side selection, filters and quantities. The task list supports creation, removal, priority reorder, renaming, and configuration. | Preserve goal selection, existing task IDs and configuration. Verify outcomes and UI controls. |
| Equipment | Custom inventory and equipment screen with player inventory, specialized tool slots, main/off-hand selection and auto-switching. Stacks are stored with the entity and synced. | Test moving items through the menu, using equipped tools, and saving/reopening. |
| Owner GUI | Stats, Tasks, Equipment, General, Combat, Mining, Woodcutting and Farming tabs. Nested task settings include item search, container and face selection in world, patrol points, ranges and whitelist editing. Original controls include panels, scrolling, text editing, tooltips, drag/reorder, and zoomable skill trees with icon connections. `TestScreen` is a development harness. | Keep the control layout and task/skill interactions. Open all eight tabs and their relevant nested screens and inspect screenshots. |
| Saving and synchronization | Entity stores types, scale, attributes, inventory, tasks, skills and owner data. Packed items carry entity data, and spawn/menu/state packets synchronize replicas and send owner changes. Forge player capability captures a world block selection for task setup. | Preserve the existing entity data format where possible. Test save/reload, item release and multiplayer-authoritative GUI changes. |
| Configuration | Additional/excluded ores, additional/excluded crops, custom log, leaf and sapling groups, default minimum leaves-to-log ratio, and mixed-texture toggle. | Preserve every setting with Fabric-compatible storage and document the path. |
| Resources | Whistle recipe, 3 registered items, 1 registered block, 18 base type textures, a whistle sound, and five translation files. | Validate the recipe and resource reload in game. |

### Original skill tree nodes

- General (12) — Heal, Packling, Armadillo, Speed I–III, Autoswitch, Find Blocklings, Patrol, Courier, Advanced Courier, First Class.
- Combat (15) — Novice Guard, Whitelist, Sharpness, Berserker, Momentum, Wreckless, Photophile, Regeneration I–III, Hunter, Animal Hunter, Monster Hunter, Poison Attacks, Wither Attacks.
- Mining (9) — Novice Miner, Whitelist, Efficiency, Adrenaline, Momentum, Hasty, Night Owl, Hot Hands, Hammer.
- Woodcutting (11) — Novice Lumberjack, Whitelist, Efficiency, Adrenaline, Momentum, Hasty, Night Owl, Leaf Blower, Tree Surgeon, Replanter, Lumber Axe.
- Farming (10) — Novice Farmer, Crop Whitelist, Efficiency, Replanter, Seed Whitelist, Adrenaline, Momentum, Hasty, Night Owl, Scythe.

## Scope and verification status

Tinkers' Construct and Mantle integration is excluded from the 26.2 Fabric port. The original integration supported TConstruct tool classification and tool-specific hit, damage, durability and harvesting hooks. The original also supports ordinary Minecraft tools independently of that integration.

The Fabric build produces `blocklings-7.0.0.5+26.2.jar`. Dedicated-server and client runtime checks are pending at this milestone.

- Natural spawning uses Fabric biome modifications with the vanilla creature cap. The Forge build had a separate Blockling spawning category with its own cap and distance.
- The spawn egg currently uses a 26.2 vanilla egg texture. Packed Blockling item models still use the original type-specific sprites.
- The common and client settings use `config/blocklings-common.json` and `config/blocklings-client.json`. Forge TOML files are not imported automatically.
- Task container selection uses a rotating 3D preview. Its face order labels and hover marker use projected GUI overlays.
- The original development-only `TestScreen` and commented-out second model are retired. The original owner-facing screens are retained.
- Lapis mob looting and the Hunter loot capture and bonus require the new loot hook. They are pending at this milestone.

## Target runtime

Minecraft 26.2, Java 25, Fabric Loader 0.19.3, and Fabric API 0.156.0+26.2.

## Target verification commands

Run with `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr`.

- `flock /tmp/mcmods-game.lock ./gradlew clean build --console plain`
- `unzip -l build/libs/blocklings-7.0.0.5+26.2.jar`
- `timeout 300 flock /tmp/mcmods-game.lock ./gradlew runServer --console plain`
- `ALSOFT_DRIVERS=null timeout 600 flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew runClientGameTest --console plain`
