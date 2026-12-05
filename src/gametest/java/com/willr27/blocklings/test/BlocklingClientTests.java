package com.willr27.blocklings.test;

import com.willr27.blocklings.client.gui.control.controls.TabbedUIControl;
import com.willr27.blocklings.client.gui.screen.screens.EquipmentScreen;
import com.willr27.blocklings.client.gui.screen.screens.SkillsScreen;
import com.willr27.blocklings.client.gui.screen.screens.StatsScreen;
import com.willr27.blocklings.client.gui.screen.screens.TasksScreen;
import com.willr27.blocklings.entity.BlocklingsEntityTypes;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import com.willr27.blocklings.entity.blockling.attribute.BlocklingAttributes;
import com.willr27.blocklings.entity.blockling.skill.skills.FarmingSkills;
import com.willr27.blocklings.entity.blockling.skill.skills.MiningSkills;
import com.willr27.blocklings.entity.blockling.skill.skills.GeneralSkills;
import com.willr27.blocklings.entity.blockling.skill.skills.WoodcuttingSkills;
import com.willr27.blocklings.entity.blockling.task.BlocklingTasks;
import com.willr27.blocklings.entity.blockling.task.TaskType;
import com.willr27.blocklings.inventory.EquipmentInventory;
import com.willr27.blocklings.item.BlocklingsItems;
import com.willr27.blocklings.item.BlocklingWhistleItem;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public final class BlocklingClientTests implements FabricClientGameTest
{
    private static final BlockPos SPAWN_FLOOR = new BlockPos(0, 120, 3);
    private static final BlockPos RESOURCE = new BlockPos(2, 121, 3);

    @Override
    public void runTest(ClientGameTestContext context)
    {
        TestWorldSave save;
        UUID id;
        try (var world = context.worldBuilder().setUseConsistentSettings(true)
                .adjustSettings(settings -> settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE)).create())
        {
            save = world.getWorldSave();
            TestServerContext server = world.getServer();
            context.waitFor(client -> client.player != null);
            server.runCommand("fill -7 120 -4 8 120 10 minecraft:stone");
            server.runCommand("time set noon");
            server.runCommand("tp @p 0.5 121 0.5 0 0");
            id = spawnAndTame(context, server);
            exerciseMenus(context, server, id);
            exerciseTasks(context, server, id);
            exerciseCombat(context, server, id);
            exerciseWhistle(context, server, id);
            server.runOnServer(instance ->
            {
                BlocklingEntity blockling = find(instance, id);
                blockling.setCustomName(net.minecraft.network.chat.Component.literal("Port test"));
                blockling.getEquipment().setItem(EquipmentInventory.TOOL_MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                blockling.getTasks().createTask(BlocklingTasks.FOLLOW, UUID.randomUUID(), true);
            });
            server.runOnServer(instance -> instance.saveEverything(false, true, true));
        }

        try (var world = save.open())
        {
            world.getServer().waitFor(instance -> instance.overworld().getEntity(id) instanceof BlocklingEntity, 300);
            world.getServer().runOnServer(instance ->
            {
                BlocklingEntity entity = find(instance, id);
                require(entity.isTame(), "Owner state must persist");
                require(entity.getName().getString().equals("Port test"), "Name must persist");
                require(entity.getEquipment().getItem(EquipmentInventory.TOOL_MAIN_HAND).is(Items.IRON_SWORD), "Equipment must persist");
                require(entity.getStats().miningLevel.getValue() >= 5, "Level must persist");
                require(entity.getSkills().getSkill(MiningSkills.WHITELIST).isBought(), "Purchased skill must persist");
                require(entity.getTasks().getPrioritisedTasks().stream().anyMatch(task -> task.getType() == BlocklingTasks.FOLLOW),
                        "Task selection must persist");
            });
            context.waitFor(client -> client.level != null && client.level.getEntity(id) instanceof BlocklingEntity, 120);
            context.getInput().lookAt(SPAWN_FLOOR.above());
            context.waitTicks(6);
            context.takeScreenshot("blockling-reloaded");
            exercisePacking(context, world.getServer(), id);
        }
    }

    private static UUID spawnAndTame(ClientGameTestContext context, TestServerContext server)
    {
        server.runOnServer(instance ->
                instance.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND,
                        new ItemStack(BlocklingsItems.BLOCKLING_SPAWN_EGG)));
        context.waitFor(client -> client.player.getMainHandItem().is(BlocklingsItems.BLOCKLING_SPAWN_EGG));
        context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(SPAWN_FLOOR).add(0, 0.5, 0), Direction.UP, SPAWN_FLOOR, false)));
        context.waitFor(client -> client.level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(BlocklingEntity.class),
                new net.minecraft.world.phys.AABB(SPAWN_FLOOR).inflate(5), entity -> true).size() == 1);
        UUID id = server.computeOnServer(instance -> instance.overworld()
                .getEntities(BlocklingsEntityTypes.BLOCKLING, entity -> entity.distanceToSqr(Vec3.atCenterOf(SPAWN_FLOOR)) < 50)
                .getFirst().getUUID());
        server.runOnServer(instance ->
        {
            BlocklingEntity entity = find(instance, id);
            entity.setNaturalBlocklingType(BlocklingType.GRASS);
            entity.setBlocklingType(BlocklingType.GRASS);
            entity.setNoAi(true);
            instance.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRASS_BLOCK, 64));
        });
        context.waitFor(client -> client.player.getMainHandItem().is(Items.GRASS_BLOCK));
        for (int attempt = 0; attempt < 40 && !server.computeOnServer(instance -> find(instance, id).isTame()); attempt++)
        {
            interact(context, id);
            context.waitTicks(2);
        }
        context.waitFor(client -> ((BlocklingEntity) client.level.getEntity(id)).isTame(), 100);
        context.getInput().lookAt(SPAWN_FLOOR.above());
        context.waitTicks(25);
        context.takeScreenshot("blockling-tamed");
        return id;
    }

    private static void interact(ClientGameTestContext context, UUID id)
    {
        context.runOnClient(client ->
        {
            var entity = client.level.getEntity(id);
            client.gameMode.interact(client.player, entity, new EntityHitResult(entity), InteractionHand.MAIN_HAND);
        });
    }

    private static void exerciseMenus(ClientGameTestContext context, TestServerContext server, UUID id)
    {
        interact(context, id);
        context.waitForScreen(StatsScreen.class);
        context.getInput().setCursorPos(24, 24);
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.takeScreenshot("blockling-stats");

        for (TabbedUIControl.Tab tab : new TabbedUIControl.Tab[]{TabbedUIControl.Tab.TASKS, TabbedUIControl.Tab.EQUIPMENT,
                TabbedUIControl.Tab.GENERAL, TabbedUIControl.Tab.COMBAT, TabbedUIControl.Tab.MINING,
                TabbedUIControl.Tab.WOODCUTTING, TabbedUIControl.Tab.FARMING})
        {
            context.runOnClient(client -> ((BlocklingEntity) client.level.getEntity(id)).guiHandler.openGui(tab.guiId, client.player));
            switch (tab)
            {
                case TASKS -> context.waitForScreen(TasksScreen.class);
                case EQUIPMENT -> context.waitForScreen(EquipmentScreen.class);
                default -> context.waitFor(client -> client.gui.screen() instanceof SkillsScreen
                        && ((BlocklingEntity) client.level.getEntity(id)).guiHandler.getRecentGuiId() == tab.guiId);
            }
            context.waitTicks(3);
            if (tab == TabbedUIControl.Tab.EQUIPMENT)
            {
                server.runOnServer(instance -> instance.getPlayerList().getPlayers().getFirst()
                        .setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE)));
                context.waitFor(client -> client.player.getMainHandItem().is(Items.IRON_PICKAXE));
                context.runOnClient(client -> client.gameMode.handleContainerInput(client.player.containerMenu.containerId,
                        53 + client.player.getInventory().getSelectedSlot(), 0, ContainerInput.QUICK_MOVE, client.player));
                server.waitFor(instance -> find(instance, id).getEquipment().getItem(EquipmentInventory.TOOL_MAIN_HAND)
                        .is(Items.IRON_PICKAXE), 120);
            }
            context.getInput().setCursorPos(24, 24);
            context.runOnClient(client -> client.gui.toastManager().clear());
            context.takeScreenshot("blockling-" + tab.name().toLowerCase(java.util.Locale.ROOT));
            if (tab == TabbedUIControl.Tab.MINING)
            {
                var center = context.computeOnClient(client -> new org.joml.Vector2i(client.getWindow().getWidth() / 2,
                        client.getWindow().getHeight() / 2 + 10));
                context.getInput().setCursorPos(center.x(), center.y());
                context.waitTicks(2);
                context.takeScreenshot("blockling-mining-skill-detail");
            }
        }
        context.runOnClient(client ->
        {
            BlocklingEntity entity = (BlocklingEntity) client.level.getEntity(id);
            require(entity.getSkills().getSkill(MiningSkills.NOVICE_MINER).tryBuy(), "Mining skill purchase must be available");
            client.gui.screen().onClose();
        });
        server.waitFor(instance -> find(instance, id).getSkills().getSkill(MiningSkills.NOVICE_MINER).isBought(), 120);
    }

    private static void exerciseTasks(ClientGameTestContext context, TestServerContext server, UUID id)
    {
        server.runOnServer(instance ->
        {
            BlocklingEntity entity = find(instance, id);
            entity.getStats().miningLevel.setValue(4);
            entity.getStats().miningXp.setValue(BlocklingAttributes.getXpForLevel(4) - 1);
            instance.overworld().setBlockAndUpdate(RESOURCE, Blocks.COAL_ORE.defaultBlockState());
            prepareTask(entity, new ItemStack(Items.IRON_PICKAXE));
        });
        assignTask(context, server, id, BlocklingTasks.MINE);
        context.runOnClient(client -> ((BlocklingEntity) client.level.getEntity(id)).guiHandler.openGui(TabbedUIControl.Tab.TASKS.guiId, client.player));
        context.waitForScreen(TasksScreen.class);
        context.runOnClient(client ->
        {
            var screen = (TasksScreen) client.gui.screen();
            screen.openConfig(screen.blockling.getTasks().getPrioritisedTasks().getFirst());
        });
        context.takeScreenshot("blockling-mining-configuration");
        context.runOnClient(client -> client.gui.screen().onClose());
        server.waitFor(instance -> instance.overworld().getBlockState(RESOURCE).isAir(), 400);
        server.waitFor(instance -> find(instance, id).getStats().miningLevel.getValue() >= 5, 120);
        server.runOnServer(instance -> require(find(instance, id).getEquipment().count(new ItemStack(Items.COAL)) >= 1,
                "Mining must put coal in the Blockling inventory"));
        fixtureScreenshot(context, "blockling-mined");
        context.waitFor(client -> ((BlocklingEntity) client.level.getEntity(id)).getStats().miningLevel.getValue() >= 5);
        context.runOnClient(client ->
        {
            BlocklingEntity entity = (BlocklingEntity) client.level.getEntity(id);
            require(entity.getSkills().getSkill(MiningSkills.WHITELIST).tryBuy(), "Level five must allow purchasing the mining whitelist");
        });
        server.waitFor(instance -> find(instance, id).getSkills().getSkill(MiningSkills.WHITELIST).isBought(), 120);
        server.runOnServer(instance ->
        {
            BlocklingEntity entity = find(instance, id);
            require(entity.getSkills().getSkill(WoodcuttingSkills.NOVICE_LUMBERJACK).tryBuy(), "Woodcutting skill must be available");
            for (int y = 0; y < 3; y++)
            {
                instance.overworld().setBlockAndUpdate(RESOURCE.above(y), Blocks.OAK_LOG.defaultBlockState());
            }
            for (BlockPos pos : BlockPos.betweenClosed(RESOURCE.offset(-2, 3, -2), RESOURCE.offset(2, 4, 2)))
            {
                instance.overworld().setBlockAndUpdate(pos, Blocks.OAK_LEAVES.defaultBlockState());
            }
            prepareTask(entity, new ItemStack(Items.IRON_AXE));
        });
        assignTask(context, server, id, BlocklingTasks.WOODCUT);
        server.waitFor(instance -> instance.overworld().getBlockState(RESOURCE).isAir(), 600);
        server.runOnServer(instance -> require(find(instance, id).getEquipment().count(new ItemStack(Items.OAK_LOG)) >= 1,
                "Woodcutting must put oak logs in the Blockling inventory"));
        fixtureScreenshot(context, "blockling-chopped");
        server.runOnServer(instance ->
        {
            BlocklingEntity entity = find(instance, id);
            require(entity.getSkills().getSkill(FarmingSkills.NOVICE_FARMER).tryBuy(), "Farming skill must be available");
            instance.overworld().setBlockAndUpdate(RESOURCE.below(), Blocks.FARMLAND.defaultBlockState());
            instance.overworld().setBlockAndUpdate(RESOURCE, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
            prepareTask(entity, new ItemStack(Items.IRON_HOE));
        });
        assignTask(context, server, id, BlocklingTasks.FARM);
        server.waitFor(instance -> instance.overworld().getBlockState(RESOURCE).isAir(), 400);
        server.runOnServer(instance -> require(find(instance, id).getEquipment().count(new ItemStack(Items.WHEAT)) >= 1,
                "Farming must put harvested wheat in the Blockling inventory"));
        fixtureScreenshot(context, "blockling-harvested");
    }

    private static void fixtureScreenshot(ClientGameTestContext context, String name)
    {
        context.waitFor(client -> client.level.getBlockState(RESOURCE).isAir(), 120);
        context.getInput().lookAt(RESOURCE);
        context.waitTicks(8);
        context.takeScreenshot(name);
    }

    private static void prepareTask(BlocklingEntity blockling, ItemStack tool)
    {
        for (var task : java.util.List.copyOf(blockling.getTasks().getPrioritisedTasks()))
        {
            blockling.getTasks().removeTask(task);
        }
        blockling.getEquipment().setItem(EquipmentInventory.TOOL_MAIN_HAND, tool);
        blockling.snapTo(0.5, 121, 3.5);
        blockling.setNoAi(false);
    }

    private static void assignTask(ClientGameTestContext context, TestServerContext server, UUID id, TaskType type)
    {
        context.waitFor(client -> client.level.getEntity(id) instanceof BlocklingEntity entity && entity.getTasks().isUnlocked(type), 120);
        context.runOnClient(client -> ((BlocklingEntity) client.level.getEntity(id)).getTasks().createTask(type));
        server.waitFor(instance -> find(instance, id).getTasks().getPrioritisedTasks().stream()
                .anyMatch(task -> task.getType() == type), 120);
        context.waitFor(client -> client.level.getEntity(id) instanceof BlocklingEntity entity
                && entity.getTasks().getPrioritisedTasks().stream().anyMatch(task -> task.getType() == type), 120);
    }

    private static void exerciseCombat(ClientGameTestContext context, TestServerContext server, UUID id)
    {
        var startingProgress = server.computeOnServer(instance ->
        {
            BlocklingEntity blockling = find(instance, id);
            prepareTask(blockling, new ItemStack(Items.IRON_SWORD));
            return List.of(blockling.getStats().combatLevel.getValue(), blockling.getStats().combatXp.getValue());
        });
        assignTask(context, server, id, BlocklingTasks.MELEE_ATTACK_HURT_BY);
        UUID target = server.computeOnServer(instance ->
        {
            BlocklingEntity blockling = find(instance, id);
            var zombie = EntityTypes.ZOMBIE.create(instance.overworld(), EntitySpawnReason.COMMAND);
            zombie.setNoAi(true);
            zombie.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            zombie.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            zombie.snapTo(1.5, 121, 3.5);
            instance.overworld().addFreshEntity(zombie);
            blockling.hurtServer(instance.overworld(), instance.overworld().damageSources().mobAttack(zombie), 1);
            return zombie.getUUID();
        });
        server.waitFor(instance ->
        {
            BlocklingEntity blockling = find(instance, id);
            return blockling.getStats().combatLevel.getValue() > startingProgress.getFirst()
                    || blockling.getStats().combatXp.getValue() > startingProgress.getLast();
        }, 400);
        server.runOnServer(instance -> require(!(instance.overworld().getEntity(target) instanceof net.minecraft.world.entity.LivingEntity zombie)
                || zombie.getHealth() < zombie.getMaxHealth(), "Retaliating against a zombie must cause damage"));
        context.takeScreenshot("blockling-combat-task");
    }

    private static void exerciseWhistle(ClientGameTestContext context, TestServerContext server, UUID id)
    {
        server.runOnServer(instance ->
        {
            var input = CraftingInput.of(2, 2, List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT),
                    new ItemStack(Items.DANDELION), new ItemStack(Items.IRON_INGOT)));
            var recipe = instance.overworld().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, instance.overworld()).orElseThrow();
            ItemStack whistle = recipe.value().assemble(input);
            require(whistle.is(BlocklingsItems.BLOCKLING_WHISTLE), "The original recipe must craft a whistle");
            var blockling = find(instance, id);
            blockling.setNoAi(true);
            blockling.snapTo(0.5, 121, 3.5);
            instance.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, whistle);
        });
        context.waitFor(client -> client.player.getMainHandItem().is(BlocklingsItems.BLOCKLING_WHISTLE));
        interact(context, id);
        context.waitFor(client -> BlocklingWhistleItem.findBlockling(client.player.getMainHandItem(), client.level) != null);
        server.runCommand("gamemode survival @p");
        context.waitFor(client -> !client.player.getAbilities().instabuild);
        context.runOnClient(client -> client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND));
        server.waitFor(instance -> find(instance, id).distanceToSqr(instance.getPlayerList().getPlayers().getFirst()) < 1.0, 120);
        context.waitFor(client -> client.player.getMainHandItem().getDamageValue() == 1);
        server.runCommand("gamemode creative @p");
        server.runOnServer(instance -> find(instance, id).snapTo(0.5, 121, 3.5));
    }

    private static void exercisePacking(ClientGameTestContext context, TestServerContext server, UUID originalId)
    {
        server.runOnServer(instance ->
        {
            var blockling = find(instance, originalId);
            blockling.getStats().combatLevel.setValue(25);
            require(blockling.getSkills().getSkill(GeneralSkills.PACKLING).tryBuy(), "Packling must be purchasable");
            blockling.setNoAi(true);
            blockling.snapTo(0.5, 121, 3.5);
            instance.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRASS_BLOCK));
        });
        context.waitFor(client -> client.player != null && client.player.getMainHandItem().is(Items.GRASS_BLOCK));
        context.getInput().holdKey(options -> options.keyShift);
        context.waitTicks(4);
        interact(context, originalId);
        context.getInput().releaseKey(options -> options.keyShift);
        server.waitFor(instance -> instance.overworld().getEntity(originalId) == null, 120);
        server.runOnServer(instance ->
        {
            var player = instance.getPlayerList().getPlayers().getFirst();
            int slot = -1;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++)
            {
                if (player.getInventory().getItem(i).is(BlocklingsItems.BLOCKLING))
                {
                    slot = i;
                    break;
                }
            }
            require(slot >= 0, "Packing must place the portable Blockling in the player inventory");
            var packed = player.getInventory().removeItemNoUpdate(slot);
            player.setItemInHand(InteractionHand.MAIN_HAND, packed);
        });
        context.waitFor(client -> client.player.getMainHandItem().is(BlocklingsItems.BLOCKLING));
        context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(SPAWN_FLOOR).add(0, 0.5, 0), Direction.UP, SPAWN_FLOOR, false)));
        server.waitFor(instance -> instance.overworld().getEntities(BlocklingsEntityTypes.BLOCKLING,
                entity -> entity.getName().getString().equals("Port test") && entity.isTame()
                        && entity.getEquipment().getItem(EquipmentInventory.TOOL_MAIN_HAND).is(Items.IRON_SWORD)).size() == 1, 120);
        context.waitTicks(6);
        context.takeScreenshot("blockling-unpacked");
    }

    private static BlocklingEntity find(MinecraftServer server, UUID id)
    {
        return (BlocklingEntity) server.overworld().getEntity(id);
    }

    private static void require(boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message);
        }
    }
}
