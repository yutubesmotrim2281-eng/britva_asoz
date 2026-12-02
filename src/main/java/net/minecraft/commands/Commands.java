package net.minecraft.commands;

import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.gametest.framework.TestCommand;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.AdvancementCommands;
import net.minecraft.server.commands.AttributeCommand;
import net.minecraft.server.commands.BanIpCommands;
import net.minecraft.server.commands.BanListCommands;
import net.minecraft.server.commands.BanPlayerCommands;
import net.minecraft.server.commands.BossBarCommands;
import net.minecraft.server.commands.ClearInventoryCommands;
import net.minecraft.server.commands.CloneCommands;
import net.minecraft.server.commands.DamageCommand;
import net.minecraft.server.commands.DataPackCommand;
import net.minecraft.server.commands.DeOpCommands;
import net.minecraft.server.commands.DebugCommand;
import net.minecraft.server.commands.DebugConfigCommand;
import net.minecraft.server.commands.DebugMobSpawningCommand;
import net.minecraft.server.commands.DebugPathCommand;
import net.minecraft.server.commands.DefaultGameModeCommands;
import net.minecraft.server.commands.DifficultyCommand;
import net.minecraft.server.commands.EffectCommands;
import net.minecraft.server.commands.EmoteCommands;
import net.minecraft.server.commands.EnchantCommand;
import net.minecraft.server.commands.ExecuteCommand;
import net.minecraft.server.commands.ExperienceCommand;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.commands.FillCommand;
import net.minecraft.server.commands.ForceLoadCommand;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.commands.GameRuleCommand;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.commands.HelpCommand;
import net.minecraft.server.commands.ItemCommands;
import net.minecraft.server.commands.JfrCommand;
import net.minecraft.server.commands.KickCommand;
import net.minecraft.server.commands.KillCommand;
import net.minecraft.server.commands.ListPlayersCommand;
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.server.commands.LootCommand;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.commands.OpCommand;
import net.minecraft.server.commands.PardonCommand;
import net.minecraft.server.commands.PardonIpCommand;
import net.minecraft.server.commands.ParticleCommand;
import net.minecraft.server.commands.PerfCommand;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.server.commands.PlaySoundCommand;
import net.minecraft.server.commands.PublishCommand;
import net.minecraft.server.commands.RaidCommand;
import net.minecraft.server.commands.RandomCommand;
import net.minecraft.server.commands.RecipeCommand;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.server.commands.ReturnCommand;
import net.minecraft.server.commands.RideCommand;
import net.minecraft.server.commands.RotateCommand;
import net.minecraft.server.commands.SaveAllCommand;
import net.minecraft.server.commands.SaveOffCommand;
import net.minecraft.server.commands.SaveOnCommand;
import net.minecraft.server.commands.SayCommand;
import net.minecraft.server.commands.ScheduleCommand;
import net.minecraft.server.commands.ScoreboardCommand;
import net.minecraft.server.commands.SeedCommand;
import net.minecraft.server.commands.ServerPackCommand;
import net.minecraft.server.commands.SetBlockCommand;
import net.minecraft.server.commands.SetPlayerIdleTimeoutCommand;
import net.minecraft.server.commands.SetSpawnCommand;
import net.minecraft.server.commands.SetWorldSpawnCommand;
import net.minecraft.server.commands.SpawnArmorTrimsCommand;
import net.minecraft.server.commands.SpectateCommand;
import net.minecraft.server.commands.SpreadPlayersCommand;
import net.minecraft.server.commands.StopCommand;
import net.minecraft.server.commands.StopSoundCommand;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.commands.TagCommand;
import net.minecraft.server.commands.TeamCommand;
import net.minecraft.server.commands.TeamMsgCommand;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.commands.TellRawCommand;
import net.minecraft.server.commands.TickCommand;
import net.minecraft.server.commands.TimeCommand;
import net.minecraft.server.commands.TitleCommand;
import net.minecraft.server.commands.TransferCommand;
import net.minecraft.server.commands.TriggerCommand;
import net.minecraft.server.commands.WardenSpawnTrackerCommand;
import net.minecraft.server.commands.WeatherCommand;
import net.minecraft.server.commands.WhitelistCommand;
import net.minecraft.server.commands.WorldBorderCommand;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameRules;
import org.slf4j.Logger;

public class Commands {
   private static final ThreadLocal<ExecutionContext<CommandSourceStack>> CURRENT_EXECUTION_CONTEXT = new ThreadLocal<>();
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int LEVEL_ALL = 0;
   public static final int LEVEL_MODERATORS = 1;
   public static final int LEVEL_GAMEMASTERS = 2;
   public static final int LEVEL_ADMINS = 3;
   public static final int LEVEL_OWNERS = 4;
   private final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

   public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String arg0_m13551896b51e9735, ArgumentType<T> arg1_m13551896b51e9735) {
      return RequiredArgumentBuilder.argument(arg0_m13551896b51e9735, arg1_m13551896b51e9735);
   }

   public void sendCommands(ServerPlayer arg0_ma6f5b9de6e1535b0) {
      Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>> local2_1_ma6f5b9de6e1535b0 = Maps.newHashMap();
      RootCommandNode<SharedSuggestionProvider> local3_2_ma6f5b9de6e1535b0 = new RootCommandNode<>();
      local2_1_ma6f5b9de6e1535b0.put(this.dispatcher.getRoot(), local3_2_ma6f5b9de6e1535b0);
      this.fillUsableCommands(
         this.dispatcher.getRoot(), local3_2_ma6f5b9de6e1535b0, arg0_ma6f5b9de6e1535b0.createCommandSourceStack(), local2_1_ma6f5b9de6e1535b0
      );
      arg0_ma6f5b9de6e1535b0.connection.send(new ClientboundCommandsPacket(local3_2_ma6f5b9de6e1535b0));
   }

   @Nullable
   private static ContextChain<CommandSourceStack> finishParsing(
      ParseResults<CommandSourceStack> arg0_m0ef0b08529a45eb0, String arg1_m0ef0b08529a45eb0, CommandSourceStack arg2_m0ef0b08529a45eb0
   ) {
      try {
         validateParseResults(arg0_m0ef0b08529a45eb0);
         return ContextChain.tryFlatten(arg0_m0ef0b08529a45eb0.getContext().build(arg1_m0ef0b08529a45eb0))
            .orElseThrow(() -> CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(arg0_m0ef0b08529a45eb0.getReader()));
      } catch (CommandSyntaxException local3_3_m0ef0b08529a45eb0) {
         arg2_m0ef0b08529a45eb0.sendFailure(ComponentUtils.fromMessage(local3_3_m0ef0b08529a45eb0.getRawMessage()));
         if (local3_3_m0ef0b08529a45eb0.getInput() != null && local3_3_m0ef0b08529a45eb0.getCursor() >= 0) {
            int local4_4_m0ef0b08529a45eb0 = Math.min(local3_3_m0ef0b08529a45eb0.getInput().length(), local3_3_m0ef0b08529a45eb0.getCursor());
            MutableComponent local5_5_m0ef0b08529a45eb0 = Component.empty()
               .withStyle(ChatFormatting.GRAY)
               .withStyle(
                  arg1_mf91bb1e6ce07c5df -> arg1_mf91bb1e6ce07c5df.withClickEvent(
                     new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + arg1_m0ef0b08529a45eb0)
                  )
               );
            if (local4_4_m0ef0b08529a45eb0 > 10) {
               local5_5_m0ef0b08529a45eb0.append(CommonComponents.ELLIPSIS);
            }

            local5_5_m0ef0b08529a45eb0.append(
               local3_3_m0ef0b08529a45eb0.getInput().substring(Math.max(0, local4_4_m0ef0b08529a45eb0 - 10), local4_4_m0ef0b08529a45eb0)
            );
            if (local4_4_m0ef0b08529a45eb0 < local3_3_m0ef0b08529a45eb0.getInput().length()) {
               Component local6_7_m0ef0b08529a45eb0 = Component.literal(local3_3_m0ef0b08529a45eb0.getInput().substring(local4_4_m0ef0b08529a45eb0))
                  .withStyle(ChatFormatting.RED, ChatFormatting.UNDERLINE);
               local5_5_m0ef0b08529a45eb0.append(local6_7_m0ef0b08529a45eb0);
            }

            local5_5_m0ef0b08529a45eb0.append(Component.translatable("command.context.here").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
            arg2_m0ef0b08529a45eb0.sendFailure(local5_5_m0ef0b08529a45eb0);
         }

         return null;
      }
   }

   public CommandDispatcher<CommandSourceStack> getDispatcher() {
      return this.dispatcher;
   }

   public static <S> ParseResults<S> mapSource(ParseResults<S> arg0_m9631e749e79a736f, UnaryOperator<S> arg1_m9631e749e79a736f) {
      CommandContextBuilder<S> local2_1_m9631e749e79a736f = arg0_m9631e749e79a736f.getContext();
      CommandContextBuilder<S> local3_2_m9631e749e79a736f = local2_1_m9631e749e79a736f.withSource(
         arg1_m9631e749e79a736f.apply(local2_1_m9631e749e79a736f.getSource())
      );
      return new ParseResults<>(local3_2_m9631e749e79a736f, arg0_m9631e749e79a736f.getReader(), arg0_m9631e749e79a736f.getExceptions());
   }

   public static <S> void validateParseResults(ParseResults<S> arg0_mffa597c4a7365aa8) throws CommandSyntaxException {
      CommandSyntaxException local1_1_mffa597c4a7365aa8 = getParseException(arg0_mffa597c4a7365aa8);
      if (local1_1_mffa597c4a7365aa8 != null) {
         throw local1_1_mffa597c4a7365aa8;
      }
   }

   private void fillUsableCommands(
      CommandNode<CommandSourceStack> arg0_m8e21c71063ef933d,
      CommandNode<SharedSuggestionProvider> arg1_m8e21c71063ef933d,
      CommandSourceStack arg2_m8e21c71063ef933d,
      Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>> arg3_m8e21c71063ef933d
   ) {
      for (CommandNode<CommandSourceStack> local6_2_m8e21c71063ef933d : arg0_m8e21c71063ef933d.getChildren()) {
         if (local6_2_m8e21c71063ef933d.canUse(arg2_m8e21c71063ef933d)) {
            ArgumentBuilder<SharedSuggestionProvider, ?> local7_3_m8e21c71063ef933d = (ArgumentBuilder<SharedSuggestionProvider, ?>)(ArgumentBuilder<?, ?>)local6_2_m8e21c71063ef933d.createBuilder();
            local7_3_m8e21c71063ef933d.requires(arg0_m66f675a1a3f7c6b9 -> true);
            if (local7_3_m8e21c71063ef933d.getCommand() != null) {
               local7_3_m8e21c71063ef933d.executes(arg0_m84a2cf80b0fabf49 -> 0);
            }

            if (local7_3_m8e21c71063ef933d instanceof RequiredArgumentBuilder<?, ?>) {
               RequiredArgumentBuilder<SharedSuggestionProvider, ?> local8_5_m8e21c71063ef933d = (RequiredArgumentBuilder<SharedSuggestionProvider, ?>)local7_3_m8e21c71063ef933d;
               if (local8_5_m8e21c71063ef933d.getSuggestionsProvider() != null) {
                  local8_5_m8e21c71063ef933d.suggests(SuggestionProviders.safelySwap(local8_5_m8e21c71063ef933d.getSuggestionsProvider()));
               }
            }

            if (local7_3_m8e21c71063ef933d.getRedirect() != null) {
               local7_3_m8e21c71063ef933d.redirect(arg3_m8e21c71063ef933d.get(local7_3_m8e21c71063ef933d.getRedirect()));
            }

            CommandNode<SharedSuggestionProvider> local8_8_m8e21c71063ef933d = local7_3_m8e21c71063ef933d.build();
            arg3_m8e21c71063ef933d.put(local6_2_m8e21c71063ef933d, local8_8_m8e21c71063ef933d);
            arg1_m8e21c71063ef933d.addChild(local8_8_m8e21c71063ef933d);
            if (!local6_2_m8e21c71063ef933d.getChildren().isEmpty()) {
               this.fillUsableCommands(local6_2_m8e21c71063ef933d, local8_8_m8e21c71063ef933d, arg2_m8e21c71063ef933d, arg3_m8e21c71063ef933d);
            }
         }
      }
   }

   public static Predicate<String> createValidator(Commands.ParseFunction arg0_m3049e5222035b63e) {
      return arg1_m793b3a4a9bfbae0b -> {
         try {
            arg0_m3049e5222035b63e.parse(new StringReader(arg1_m793b3a4a9bfbae0b));
            return true;
         } catch (CommandSyntaxException local2_3_m793b3a4a9bfbae0b) {
            return false;
         }
      };
   }

   public static LiteralArgumentBuilder<CommandSourceStack> literal(String arg0_md32cde0b82b60657) {
      return LiteralArgumentBuilder.literal(arg0_md32cde0b82b60657);
   }

   public static void validate() {
      CommandBuildContext local0_0_m7527cfd100d3e783 = createValidationContext(VanillaRegistries.createLookup());
      CommandDispatcher<CommandSourceStack> local1_1_m7527cfd100d3e783 = new Commands(Commands.CommandSelection.ALL, local0_0_m7527cfd100d3e783)
         .getDispatcher();
      RootCommandNode<CommandSourceStack> local2_2_m7527cfd100d3e783 = local1_1_m7527cfd100d3e783.getRoot();
      local1_1_m7527cfd100d3e783.findAmbiguities(
         (arg1_mcce77af3398e7d95, arg2_mcce77af3398e7d95, arg3_mcce77af3398e7d95, arg4_mcce77af3398e7d95) -> LOGGER.warn(
            "Ambiguity between arguments {} and {} with inputs: {}",
            local1_1_m7527cfd100d3e783.getPath(arg2_mcce77af3398e7d95),
            local1_1_m7527cfd100d3e783.getPath(arg3_mcce77af3398e7d95),
            arg4_mcce77af3398e7d95
         )
      );
      Set<ArgumentType<?>> local3_3_m7527cfd100d3e783 = ArgumentUtils.findUsedArgumentTypes(local2_2_m7527cfd100d3e783);
      Set<ArgumentType<?>> local4_4_m7527cfd100d3e783 = local3_3_m7527cfd100d3e783.stream()
         .filter(arg0_m673710b8901f40d0 -> !ArgumentTypeInfos.isClassRecognized(arg0_m673710b8901f40d0.getClass()))
         .collect(Collectors.toSet());
      if (!local4_4_m7527cfd100d3e783.isEmpty()) {
         LOGGER.warn(
            "Missing type registration for following arguments:\n {}",
            local4_4_m7527cfd100d3e783.stream().map(arg0_ma727a88f21a21a57 -> "\t" + arg0_ma727a88f21a21a57).collect(Collectors.joining(",\n"))
         );
         throw new IllegalStateException("Unregistered argument types");
      }
   }

   @Nullable
   public static <S> CommandSyntaxException getParseException(ParseResults<S> arg0_m8d699b1035d70343) {
      if (!arg0_m8d699b1035d70343.getReader().canRead()) {
         return null;
      } else if (arg0_m8d699b1035d70343.getExceptions().size() == 1) {
         return arg0_m8d699b1035d70343.getExceptions().values().iterator().next();
      } else {
         return arg0_m8d699b1035d70343.getContext().getRange().isEmpty()
            ? CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(arg0_m8d699b1035d70343.getReader())
            : CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(arg0_m8d699b1035d70343.getReader());
      }
   }

   public Commands(Commands.CommandSelection arg0_m23bf9ca6ab6bc375, CommandBuildContext arg1_m23bf9ca6ab6bc375) {
      AdvancementCommands.register(this.dispatcher);
      AttributeCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      ExecuteCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      BossBarCommands.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      ClearInventoryCommands.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      CloneCommands.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      DamageCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      DataCommands.register(this.dispatcher);
      DataPackCommand.register(this.dispatcher);
      DebugCommand.register(this.dispatcher);
      DefaultGameModeCommands.register(this.dispatcher);
      DifficultyCommand.register(this.dispatcher);
      EffectCommands.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      EmoteCommands.register(this.dispatcher);
      EnchantCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      ExperienceCommand.register(this.dispatcher);
      FillCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      FillBiomeCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      ForceLoadCommand.register(this.dispatcher);
      FunctionCommand.register(this.dispatcher);
      GameModeCommand.register(this.dispatcher);
      GameRuleCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      GiveCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      HelpCommand.register(this.dispatcher);
      ItemCommands.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      KickCommand.register(this.dispatcher);
      KillCommand.register(this.dispatcher);
      ListPlayersCommand.register(this.dispatcher);
      LocateCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      LootCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      MsgCommand.register(this.dispatcher);
      ParticleCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      PlaceCommand.register(this.dispatcher);
      PlaySoundCommand.register(this.dispatcher);
      RandomCommand.register(this.dispatcher);
      ReloadCommand.register(this.dispatcher);
      RecipeCommand.register(this.dispatcher);
      ReturnCommand.register(this.dispatcher);
      RideCommand.register(this.dispatcher);
      RotateCommand.register(this.dispatcher);
      SayCommand.register(this.dispatcher);
      ScheduleCommand.register(this.dispatcher);
      ScoreboardCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      SeedCommand.register(this.dispatcher, arg0_m23bf9ca6ab6bc375 != Commands.CommandSelection.INTEGRATED);
      SetBlockCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      SetSpawnCommand.register(this.dispatcher);
      SetWorldSpawnCommand.register(this.dispatcher);
      SpectateCommand.register(this.dispatcher);
      SpreadPlayersCommand.register(this.dispatcher);
      StopSoundCommand.register(this.dispatcher);
      SummonCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      TagCommand.register(this.dispatcher);
      TeamCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      TeamMsgCommand.register(this.dispatcher);
      TeleportCommand.register(this.dispatcher);
      TellRawCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      TickCommand.register(this.dispatcher);
      TimeCommand.register(this.dispatcher);
      TitleCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
      TriggerCommand.register(this.dispatcher);
      WeatherCommand.register(this.dispatcher);
      WorldBorderCommand.register(this.dispatcher);
      if (JvmProfiler.INSTANCE.isAvailable()) {
         JfrCommand.register(this.dispatcher);
      }

      if (SharedConstants.IS_RUNNING_IN_IDE) {
         TestCommand.register(this.dispatcher);
         RaidCommand.register(this.dispatcher, arg1_m23bf9ca6ab6bc375);
         DebugPathCommand.register(this.dispatcher);
         DebugMobSpawningCommand.register(this.dispatcher);
         WardenSpawnTrackerCommand.register(this.dispatcher);
         SpawnArmorTrimsCommand.register(this.dispatcher);
         ServerPackCommand.register(this.dispatcher);
         if (arg0_m23bf9ca6ab6bc375.includeDedicated) {
            DebugConfigCommand.register(this.dispatcher);
         }
      }

      if (arg0_m23bf9ca6ab6bc375.includeDedicated) {
         BanIpCommands.register(this.dispatcher);
         BanListCommands.register(this.dispatcher);
         BanPlayerCommands.register(this.dispatcher);
         DeOpCommands.register(this.dispatcher);
         OpCommand.register(this.dispatcher);
         PardonCommand.register(this.dispatcher);
         PardonIpCommand.register(this.dispatcher);
         PerfCommand.register(this.dispatcher);
         SaveAllCommand.register(this.dispatcher);
         SaveOffCommand.register(this.dispatcher);
         SaveOnCommand.register(this.dispatcher);
         SetPlayerIdleTimeoutCommand.register(this.dispatcher);
         StopCommand.register(this.dispatcher);
         TransferCommand.register(this.dispatcher);
         WhitelistCommand.register(this.dispatcher);
      }

      if (arg0_m23bf9ca6ab6bc375.includeIntegrated) {
         PublishCommand.register(this.dispatcher);
      }

      this.dispatcher.setConsumer(ExecutionCommandSource.resultConsumer());
   }

   public static CommandBuildContext createValidationContext(final HolderLookup.Provider arg0_ma31e99c71aea5f60) {
      return new CommandBuildContext() {
         private <T> HolderLookup.RegistryLookup.Delegate<T> createLookup(final HolderLookup.RegistryLookup<T> var1) {
            return new HolderLookup.RegistryLookup.Delegate<T>() {
               @Override
               public HolderLookup.RegistryLookup<T> parent() {
                  return var1;
               }

               @Override
               public HolderSet.Named<T> getOrThrow(TagKey<T> var1x) {
                  java.util.Optional<net.minecraft.core.HolderSet.Named<T>> var2 = this.parent().get(var1x);
                  return var2.orElseGet(() -> HolderSet.emptyNamed(this.parent(), var1x));
               }

               @Override
               public Optional<HolderSet.Named<T>> get(TagKey<T> var1x) {
                  return Optional.of(this.getOrThrow(var1x));
               }
            };
         }

         @Override
         public FeatureFlagSet enabledFeatures() {
            return FeatureFlags.REGISTRY.allFlags();
         }

         @Override
         public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1) {
            return arg0_ma31e99c71aea5f60.<T>lookup(var1).map(this::createLookup);
         }

         @Override
         public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
            return arg0_ma31e99c71aea5f60.listRegistryKeys();
         }
      };
   }

   public void performPrefixedCommand(CommandSourceStack arg0_m090126fe6122cd41, String arg1_m090126fe6122cd41) {
      arg1_m090126fe6122cd41 = arg1_m090126fe6122cd41.startsWith("/") ? arg1_m090126fe6122cd41.substring(1) : arg1_m090126fe6122cd41;
      this.performCommand(this.dispatcher.parse(arg1_m090126fe6122cd41, arg0_m090126fe6122cd41), arg1_m090126fe6122cd41);
   }

   public void performCommand(ParseResults<CommandSourceStack> arg0_m5524ebb3d5373eef, String arg1_m5524ebb3d5373eef) {
      CommandSourceStack local3_1_m5524ebb3d5373eef = arg0_m5524ebb3d5373eef.getContext().getSource();
      Profiler.get().push(() -> "/" + arg1_m5524ebb3d5373eef);
      ContextChain<CommandSourceStack> local4_2_m5524ebb3d5373eef = finishParsing(arg0_m5524ebb3d5373eef, arg1_m5524ebb3d5373eef, local3_1_m5524ebb3d5373eef);

      try {
         if (local4_2_m5524ebb3d5373eef != null) {
            executeCommandInContext(
               local3_1_m5524ebb3d5373eef,
               arg3_mfcfade3d0f0216fa -> ExecutionContext.queueInitialCommandExecution(
                  arg3_mfcfade3d0f0216fa, arg1_m5524ebb3d5373eef, local4_2_m5524ebb3d5373eef, local3_1_m5524ebb3d5373eef, CommandResultCallback.EMPTY
               )
            );
         }
      } catch (Exception local5_5_m5524ebb3d5373eef) {
         MutableComponent local6_8_m5524ebb3d5373eef = Component.literal(
            local5_5_m5524ebb3d5373eef.getMessage() == null ? local5_5_m5524ebb3d5373eef.getClass().getName() : local5_5_m5524ebb3d5373eef.getMessage()
         );
         if (LOGGER.isDebugEnabled()) {
            LOGGER.error("Command exception: /{}", arg1_m5524ebb3d5373eef, local5_5_m5524ebb3d5373eef);
            StackTraceElement[] local7_9_m5524ebb3d5373eef = local5_5_m5524ebb3d5373eef.getStackTrace();

            for (int local8_10_m5524ebb3d5373eef = 0;
               local8_10_m5524ebb3d5373eef < Math.min(local7_9_m5524ebb3d5373eef.length, 3);
               local8_10_m5524ebb3d5373eef++
            ) {
               local6_8_m5524ebb3d5373eef.append("\n\n")
                  .append(local7_9_m5524ebb3d5373eef[local8_10_m5524ebb3d5373eef].getMethodName())
                  .append("\n ")
                  .append(local7_9_m5524ebb3d5373eef[local8_10_m5524ebb3d5373eef].getFileName())
                  .append(":")
                  .append(String.valueOf(local7_9_m5524ebb3d5373eef[local8_10_m5524ebb3d5373eef].getLineNumber()));
            }
         }

         local3_1_m5524ebb3d5373eef.sendFailure(
            Component.translatable("command.failed")
               .withStyle(
                  arg1_mcc4426eb504d7d77 -> arg1_mcc4426eb504d7d77.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, local6_8_m5524ebb3d5373eef))
               )
         );
         if (SharedConstants.IS_RUNNING_IN_IDE) {
            local3_1_m5524ebb3d5373eef.sendFailure(Component.literal(Util.describeError(local5_5_m5524ebb3d5373eef)));
            LOGGER.error("'/{}' threw an exception", arg1_m5524ebb3d5373eef, local5_5_m5524ebb3d5373eef);
         }
      } finally {
         Profiler.get().pop();
      }
   }

   public static void executeCommandInContext(CommandSourceStack arg0_mb2eaa92921633980, Consumer<ExecutionContext<CommandSourceStack>> arg1_mb2eaa92921633980) {
      MinecraftServer local2_1_mb2eaa92921633980 = arg0_mb2eaa92921633980.getServer();
      ExecutionContext<CommandSourceStack> local3_2_mb2eaa92921633980 = CURRENT_EXECUTION_CONTEXT.get();
      boolean local4_5_mb2eaa92921633980 = local3_2_mb2eaa92921633980 == null;
      if (local4_5_mb2eaa92921633980) {
         int local5_6_mb2eaa92921633980 = Math.max(1, local2_1_mb2eaa92921633980.getGameRules().getInt(GameRules.RULE_MAX_COMMAND_CHAIN_LENGTH));
         int local6_7_mb2eaa92921633980 = local2_1_mb2eaa92921633980.getGameRules().getInt(GameRules.RULE_MAX_COMMAND_FORK_COUNT);

         try (ExecutionContext<CommandSourceStack> local7_8_mb2eaa92921633980 = new ExecutionContext<>(
               local5_6_mb2eaa92921633980, local6_7_mb2eaa92921633980, Profiler.get()
            )) {
            CURRENT_EXECUTION_CONTEXT.set(local7_8_mb2eaa92921633980);
            arg1_mb2eaa92921633980.accept(local7_8_mb2eaa92921633980);
            local7_8_mb2eaa92921633980.runCommandQueue();
         } finally {
            CURRENT_EXECUTION_CONTEXT.set(null);
         }
      } else {
         arg1_mb2eaa92921633980.accept(local3_2_mb2eaa92921633980);
      }
   }

   public enum CommandSelection {
      ALL(true, true),
      DEDICATED(false, true),
      INTEGRATED(true, false);

      final boolean includeIntegrated;
      final boolean includeDedicated;

      CommandSelection(boolean arg2_m0806d27cc43a3b49, boolean arg3_m0806d27cc43a3b49) {
         this.includeIntegrated = arg2_m0806d27cc43a3b49;
         this.includeDedicated = arg3_m0806d27cc43a3b49;
      }
   }

   @FunctionalInterface
   public interface ParseFunction {
      void parse(StringReader var1) throws CommandSyntaxException;
   }
}
