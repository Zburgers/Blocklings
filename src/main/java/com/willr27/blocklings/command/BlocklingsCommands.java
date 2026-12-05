package com.willr27.blocklings.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.attribute.attributes.numbers.IntAttribute;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import com.willr27.blocklings.entity.blockling.attribute.BlocklingAttributes.Level;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.player.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * Handles the setup of blocklings commands.
 */
public class BlocklingsCommands
{
    /**
     * Whether to show blockling spawn debug information for each player.
     */
    public static HashMap<UUID, Boolean> debugSpawns = new HashMap<>();

    /**
     * Registers argument types.
     */
    public static void init()
    {
        ArgumentTypeRegistry.registerArgumentType(Blocklings.id("blockling_type"), BlocklingTypeArgument.class, SingletonArgumentInfo.contextFree(BlocklingTypeArgument::new));
        ArgumentTypeRegistry.registerArgumentType(Blocklings.id("level"), BlocklingLevelArgument.class, SingletonArgumentInfo.contextFree(BlocklingLevelArgument::new));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> onRegisterCommands(dispatcher));
    }

    /**
     * Registers the custom blocklings commands.
     */
    private static void onRegisterCommands(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(
                literal("blocklings").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(
                        literal("set").then(
                                literal("type").then(
                                        literal("primary").then(
                                                argument("type", new BlocklingTypeArgument())
                                                      .executes(context -> executeTypeCommand(context, false)))).then(
                                        literal("natural").then(
                                                argument("type", new BlocklingTypeArgument())
                                                      .executes(context -> executeTypeCommand(context, true))))).then(
                                literal("level").then(
                                        argument("level", new BlocklingLevelArgument()).then(
                                                argument("value", IntegerArgumentType.integer(Level.MIN, Level.MAX))
                                                        .executes(context -> executeLevelCommand(context))))).then(
                                literal("xp").then(
                                        argument("level", new BlocklingLevelArgument()).then(
                                                argument("value", IntegerArgumentType.integer(0))
                                                        .executes(context -> executeXpCommand(context)))))).then(
                        literal("debug").then(
                                literal("spawns").then(
                                        argument("value", BoolArgumentType.bool())
                                            .executes(context -> executeDebugSpawnsCommand(context))))));
    }

    /**
     * Executes the set blockling type commands.
     *
     * @param natural whether the type being set is the natural type or not.
     */
    private static int executeTypeCommand(CommandContext<CommandSourceStack> context, boolean natural)
    {
        BlocklingEntity blockling = findTarget(context.getSource());
        if (blockling == null)
        {
            return 0;
        }
        BlocklingType type = context.getArgument("type", BlocklingType.class);
        if (natural)
        {
            blockling.setNaturalBlocklingType(type);
        }
        else
        {
            blockling.setBlocklingType(type);
        }
        return 1;
    }

    private static int executeLevelCommand(CommandContext<CommandSourceStack> context)
    {
        return setProgress(context, false);
    }

    private static int executeXpCommand(CommandContext<CommandSourceStack> context)
    {
        return setProgress(context, true);
    }

    private static int setProgress(CommandContext<CommandSourceStack> context, boolean experience)
    {
        BlocklingEntity blockling = findTarget(context.getSource());
        if (blockling == null)
        {
            return 0;
        }
        Level selected = context.getArgument("level", Level.class);
        int value = context.getArgument("value", Integer.class);
        for (Level level : Level.values())
        {
            if (level != Level.TOTAL && (selected == Level.TOTAL || selected == level))
            {
                IntAttribute attribute = (IntAttribute) (experience
                        ? blockling.getStats().getLevelXpAttribute(level) : blockling.getStats().getLevelAttribute(level));
                attribute.setValue(value);
            }
        }
        return 1;
    }

    private static @Nullable BlocklingEntity findTarget(CommandSourceStack source)
    {
        if (!(source.getEntity() instanceof ServerPlayer player))
        {
            return null;
        }
        Vec3 start = player.getEyePosition();
        double range = player.entityInteractionRange();
        Vec3 reach = player.getViewVector(1.0F).scale(range);
        double occlusion = player.pick(range, 1.0F, false).getLocation().distanceToSqr(start);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, start.add(reach),
                player.getBoundingBox().expandTowards(reach).inflate(1.0), entity -> entity.isPickable(), occlusion);
        return hit != null && hit.getEntity() instanceof BlocklingEntity blockling ? blockling : null;
    }

    /**
     * Executes the debug spawns command.
     */
    private static int executeDebugSpawnsCommand(CommandContext<CommandSourceStack> context)
    {
        CommandSourceStack source = context.getSource();
        if (!(source.getEntity() instanceof ServerPlayer player))
        {
            return 1;
        }

        UUID playerId = player.getUUID();
        boolean enabled = context.getArgument("value", Boolean.class);

        debugSpawns.put(playerId, enabled);

        if (enabled)
        {
            player.sendSystemMessage(Blocklings.translate("command.debug.spawns.enabled"));
        }
        else
        {
            player.sendSystemMessage(Blocklings.translate("command.debug.spawns.disabled"));
        }

        return 0;
    }

    /**
     * Represents a command argument of a blockling type.
     */
    public static class BlocklingTypeArgument implements ArgumentType<BlocklingType>
    {
        /**
         * Examples of blockling types.
         */
        private static final Collection<String> EXAMPLES = Arrays.asList("oak_log", "stone", "diamond");

        @Override
        public BlocklingType parse(StringReader stringReader) throws CommandSyntaxException
        {
            String argString = stringReader.readUnquotedString();

            return BlocklingType.find(argString.toLowerCase());
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder suggestionsBuilder)
        {
            return SharedSuggestionProvider.suggest(BlocklingType.TYPES.stream().map(blocklingType -> blocklingType.key), suggestionsBuilder);
        }

        @Override
        public Collection<String> getExamples()
        {
            return EXAMPLES;
        }


    }

    /**
     * Represents a command argument of a blockling type.
     */
    public static class BlocklingLevelArgument implements ArgumentType<Level>
    {
        /**
         * The error to throw if the argument is invalid.
         */
        public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType((obj) -> Blocklings.translate("command.argument.level.invalid", obj));

        @Override
        public Level parse(StringReader stringReader) throws CommandSyntaxException
        {
            String argString = stringReader.readUnquotedString();

            try
            {
                if (argString.equalsIgnoreCase("all"))
                {
                    return Level.TOTAL;
                }

                Level level = Level.valueOf(argString.toUpperCase());

                if (level != Level.TOTAL)
                {
                    return level;
                }
            }
            catch (IllegalArgumentException e) { }

            throw ERROR_INVALID_VALUE.create(argString);
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder suggestionsBuilder)
        {
            List<String> levels = Arrays.stream(Level.values()).filter(level -> level != Level.TOTAL).map(level -> level.name().toLowerCase(Locale.ROOT)).collect(Collectors.toCollection(ArrayList::new));
            levels.add("all");

            return SharedSuggestionProvider.suggest(levels, suggestionsBuilder);
        }


    }
}
