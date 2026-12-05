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

## Changes from Forge

Tinkers' Construct and Mantle integration is excluded from the 26.2 Fabric port. The original integration supported TConstruct tool classification and tool-specific hit, damage, durability and harvesting hooks. The original also supports ordinary Minecraft tools independently of that integration.

## Fabric implementation

- Fabric registry entries preserve the Blockling, light block, spawn egg, packed item, and whistle IDs. Biome modifications use the vanilla creature cap. Forge 1.18 used a dedicated Blockling category with its own cap and despawn distance. Natural spawn frequency can differ.
- Entity fields persist through the 26.2 value input/output API. Existing Blocklings keys and skill/task IDs are retained. Inventory entries use the current item stack codec. A fixer handles the old embedded item stack format. A Forge world import still needs live verification.
- Typed Fabric payloads synchronize the entity, goals, equipment, skills, and owner interactions. The equipment screen uses a Fabric extended menu. Task selection in the world uses a temporary player attachment and client interaction callbacks.
- The original block model, held items, type textures, and mixed texture masks use the 26.2 render state and submission APIs. The spawn egg uses the vanilla 26.2 frog egg sprite in place of the two-tone 1.18 egg. Packed items use the original type-specific sprites.
- The original controls and eight owner-facing tabs use the 26.2 GUI extraction and input APIs. The rotating container preview uses projected face order labels and a hover marker. The development-only `TestScreen` and commented-out second model were retired. Client side entrypoints and screens are isolated from server registration. Shared skill and task classes still declare their UI builders in the main Gradle source set.
- The common and client settings are read from `config/blocklings-common.json` and `config/blocklings-client.json`. To migrate existing settings, copy the values from the old Forge TOML file into the generated JSON files.
- The whistle can be repaired in a crafting grid or anvil. The 1.18 item called `setNoRepair()`, which 26.2 no longer has; blocking repair would need mixins into vanilla repair and anvil code for a minor difference. The whistle is listed in the Tools & Utilities creative tab, and the spawn egg in Spawn Eggs.
- Owner-only Blockling packets check ownership but not distance, as in 1.18, so chest, container and patrol targets far from the player can still be chosen. The light block a glowstone Blockling places is removed only when the Blockling is killed or discarded, not when its chunk unloads, and only when the block there is still the Blockling light.
- Loot hooks restore the lapis looting bonus and the Hunt skill's inventory pickup. The 1.18 logic applies the two Hunter bonuses to leftover drops from an animal. It uses the same animal predicate for Monster Hunter.

## Runtime

Install the Blocklings jar and Fabric API `0.156.0+26.2` with Minecraft `26.2`, Fabric Loader `0.19.3` and Java `25`. The mod has no other required runtime jars.

## Verification

Use `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr` in the 26.2 port workspace.

| Check | Command and evidence |
| --- | --- |
| Compile and package | `flock /tmp/mcmods-game.lock ./gradlew clean build --offline --console plain` |
| Jar contents | `unzip -l build/libs/blocklings-7.0.0.5+26.2.jar` |
| Dedicated server | `flock /tmp/mcmods-game.lock timeout 300 ./gradlew runServer --offline --console plain`. The development server reached `Done`. Console commands summoned a Blockling in a loaded chunk, read its `blockling.type`, and stopped the server. The server log had zero Blocklings warnings or errors. |
| Client GameTest | `ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock timeout 600 xvfb-run -a ./gradlew runClientGameTest --offline --console plain` |

The client GameTest is `BlocklingClientTests`. Its stages check the following.

- `spawnAndTame` uses the spawn egg and feeds the Blockling its food to tame it. Screenshot `blockling-tamed` shows the world model.
- `exerciseMenus` opens Stats, Tasks, Equipment, and all five skill tabs. It shift-clicks an iron pickaxe into the equipment menu. The tab names identify their screenshots. The Mining skill detail screenshot also checks the hover panel.
- `exerciseTasks` sets up an ore, a valid oak tree, and a mature wheat plant. The corresponding tasks are selected via the client payload. Assertions check block removal and drops in the Blockling inventory. Mining XP advances the Blockling to level five and enables purchasing the Whitelist skill. Screenshots show the mining configuration and results for the three tasks.
- `exerciseCombat` triggers retaliation and checks that the zombie takes damage and combat progression advances.
- `exerciseWhistle` assembles the original recipe, binds the whistle to the Blockling, calls it to the player, and checks durability in survival mode.
- Save and reopen checks owner, name, equipment, level, purchased skill and task. `exercisePacking` then stores the companion as an item and checks that release restores its name, tame state, and equipment.

The client test runs in a local world under Xvfb. It uses client network actions for task and skill changes, vanilla menu packets for equipment, and controlled server fixtures for the targets and starting XP. Screenshots are written to `build/run/clientGameTest/screenshots/`.

Patrol and courier routing, the full whitelist editor and skill effects, type-specific passive and mixed-texture coverage, natural spawn distribution, legacy Forge world import, and third-party mod or dedicated multiplayer compatibility have no end-to-end playtest coverage. The actual Prism instance was outside this verification.
