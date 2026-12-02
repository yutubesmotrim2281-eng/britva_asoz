package net.minecraft.server.commands;

import com.google.common.base.Stopwatch;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

public class LocateCommand {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final DynamicCommandExceptionType ERROR_STRUCTURE_NOT_FOUND = new DynamicCommandExceptionType(
      arg0_m3ae9ffee5f556ab1 -> Component.translatableEscape("commands.locate.structure.not_found", arg0_m3ae9ffee5f556ab1)
   );
   private static final DynamicCommandExceptionType ERROR_STRUCTURE_INVALID = new DynamicCommandExceptionType(
      arg0_mef5b18e726b74513 -> Component.translatableEscape("commands.locate.structure.invalid", arg0_mef5b18e726b74513)
   );
   private static final DynamicCommandExceptionType ERROR_BIOME_NOT_FOUND = new DynamicCommandExceptionType(
      arg0_m2c2eef8813d0271b -> Component.translatableEscape("commands.locate.biome.not_found", arg0_m2c2eef8813d0271b)
   );
   private static final DynamicCommandExceptionType ERROR_POI_NOT_FOUND = new DynamicCommandExceptionType(
      arg0_m1aa554169fbf73eb -> Component.translatableEscape("commands.locate.poi.not_found", arg0_m1aa554169fbf73eb)
   );
   private static final int MAX_STRUCTURE_SEARCH_RADIUS = 100;
   private static final int MAX_BIOME_SEARCH_RADIUS = 6400;
   private static final int BIOME_SAMPLE_RESOLUTION_HORIZONTAL = 32;
   private static final int BIOME_SAMPLE_RESOLUTION_VERTICAL = 64;
   private static final int POI_SEARCH_RADIUS = 256;

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m9a1f418f24633322, CommandBuildContext arg1_m9a1f418f24633322) {
      arg0_m9a1f418f24633322.register(
         Commands.literal("locate")
            .requires(arg0_mc63e9e9f498b9212 -> arg0_mc63e9e9f498b9212.hasPermission(2))
            .then(
               Commands.literal("structure")
                  .then(
                     Commands.argument("structure", ResourceOrTagKeyArgument.resourceOrTagKey(Registries.STRUCTURE))
                        .executes(
                           arg0_mf5284e602d6b3b89 -> locateStructure(
                              arg0_mf5284e602d6b3b89.getSource(),
                              ResourceOrTagKeyArgument.getResourceOrTagKey(arg0_mf5284e602d6b3b89, "structure", Registries.STRUCTURE, ERROR_STRUCTURE_INVALID)
                           )
                        )
                  )
            )
            .then(
               Commands.literal("biome")
                  .then(
                     Commands.argument("biome", ResourceOrTagArgument.resourceOrTag(arg1_m9a1f418f24633322, Registries.BIOME))
                        .executes(
                           arg0_m7de718b124024792 -> locateBiome(
                              arg0_m7de718b124024792.getSource(), ResourceOrTagArgument.getResourceOrTag(arg0_m7de718b124024792, "biome", Registries.BIOME)
                           )
                        )
                  )
            )
            .then(
               Commands.literal("poi")
                  .then(
                     Commands.argument("poi", ResourceOrTagArgument.resourceOrTag(arg1_m9a1f418f24633322, Registries.POINT_OF_INTEREST_TYPE))
                        .executes(
                           arg0_mc4d9aed8a4c892a7 -> locatePoi(
                              arg0_mc4d9aed8a4c892a7.getSource(),
                              ResourceOrTagArgument.getResourceOrTag(arg0_mc4d9aed8a4c892a7, "poi", Registries.POINT_OF_INTEREST_TYPE)
                           )
                        )
                  )
            )
      );
   }

   private static float dist(int arg0_m343c87f36611e363, int arg1_m343c87f36611e363, int arg2_m343c87f36611e363, int arg3_m343c87f36611e363) {
      int local4_1_m343c87f36611e363 = arg2_m343c87f36611e363 - arg0_m343c87f36611e363;
      int local5_2_m343c87f36611e363 = arg3_m343c87f36611e363 - arg1_m343c87f36611e363;
      return Mth.sqrt(local4_1_m343c87f36611e363 * local4_1_m343c87f36611e363 + local5_2_m343c87f36611e363 * local5_2_m343c87f36611e363);
   }

   private static int showLocateResult(
      CommandSourceStack arg0_mda43e0d8c7f53718,
      BlockPos arg1_mda43e0d8c7f53718,
      Pair<BlockPos, ? extends Holder<?>> arg2_mda43e0d8c7f53718,
      String arg3_mda43e0d8c7f53718,
      boolean arg4_mda43e0d8c7f53718,
      String arg5_mda43e0d8c7f53718,
      Duration arg6_mda43e0d8c7f53718
   ) {
      BlockPos local7_1_mda43e0d8c7f53718 = arg2_mda43e0d8c7f53718.getFirst();
      int local8_4_mda43e0d8c7f53718 = arg4_mda43e0d8c7f53718
         ? Mth.floor(Mth.sqrt((float)arg1_mda43e0d8c7f53718.distSqr(local7_1_mda43e0d8c7f53718)))
         : Mth.floor(dist(arg1_mda43e0d8c7f53718.getX(), arg1_mda43e0d8c7f53718.getZ(), local7_1_mda43e0d8c7f53718.getX(), local7_1_mda43e0d8c7f53718.getZ()));
      String local9_7_mda43e0d8c7f53718 = arg4_mda43e0d8c7f53718 ? String.valueOf(local7_1_mda43e0d8c7f53718.getY()) : "~";
      Component local10_8_mda43e0d8c7f53718 = ComponentUtils.wrapInSquareBrackets(
            Component.translatable("chat.coordinates", local7_1_mda43e0d8c7f53718.getX(), local9_7_mda43e0d8c7f53718, local7_1_mda43e0d8c7f53718.getZ())
         )
         .withStyle(
            arg2_ma8cd0bac89bdca2a -> arg2_ma8cd0bac89bdca2a.withColor(ChatFormatting.GREEN)
               .withClickEvent(
                  new ClickEvent(
                     ClickEvent.Action.SUGGEST_COMMAND,
                     "/tp @s " + local7_1_mda43e0d8c7f53718.getX() + " " + local9_7_mda43e0d8c7f53718 + " " + local7_1_mda43e0d8c7f53718.getZ()
                  )
               )
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.coordinates.tooltip")))
         );
      arg0_mda43e0d8c7f53718.sendSuccess(
         () -> Component.translatable(arg3_mda43e0d8c7f53718, arg5_mda43e0d8c7f53718, local10_8_mda43e0d8c7f53718, local8_4_mda43e0d8c7f53718), false
      );
      LOGGER.info("Locating element " + arg5_mda43e0d8c7f53718 + " took " + arg6_mda43e0d8c7f53718.toMillis() + " ms");
      return local8_4_mda43e0d8c7f53718;
   }

   private static int locateStructure(CommandSourceStack arg0_m90565e3717022936, ResourceOrTagKeyArgument.Result<Structure> arg1_m90565e3717022936) throws CommandSyntaxException {
      Registry<Structure> local2_1_m90565e3717022936 = arg0_m90565e3717022936.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
      HolderSet<Structure> local3_2_m90565e3717022936 = (HolderSet<Structure>)getHolders(arg1_m90565e3717022936, local2_1_m90565e3717022936)
         .orElseThrow(() -> ERROR_STRUCTURE_INVALID.create(arg1_m90565e3717022936.asPrintable()));
      BlockPos local4_3_m90565e3717022936 = BlockPos.containing(arg0_m90565e3717022936.getPosition());
      ServerLevel local5_4_m90565e3717022936 = arg0_m90565e3717022936.getLevel();
      Stopwatch local6_5_m90565e3717022936 = Stopwatch.createStarted(Util.TICKER);
      Pair<BlockPos, Holder<Structure>> local7_6_m90565e3717022936 = local5_4_m90565e3717022936.getChunkSource()
         .getGenerator()
         .findNearestMapStructure(local5_4_m90565e3717022936, local3_2_m90565e3717022936, local4_3_m90565e3717022936, 100, false);
      local6_5_m90565e3717022936.stop();
      if (local7_6_m90565e3717022936 == null) {
         throw ERROR_STRUCTURE_NOT_FOUND.create(arg1_m90565e3717022936.asPrintable());
      } else {
         return showLocateResult(
            arg0_m90565e3717022936,
            arg1_m90565e3717022936,
            local4_3_m90565e3717022936,
            local7_6_m90565e3717022936,
            "commands.locate.structure.success",
            false,
            local6_5_m90565e3717022936.elapsed()
         );
      }
   }

   public static int showLocateResult(
      CommandSourceStack arg0_m12202b8703344d3a,
      ResourceOrTagKeyArgument.Result<?> arg1_m12202b8703344d3a,
      BlockPos arg2_m12202b8703344d3a,
      Pair<BlockPos, ? extends Holder<?>> arg3_m12202b8703344d3a,
      String arg4_m12202b8703344d3a,
      boolean arg5_m12202b8703344d3a,
      Duration arg6_m12202b8703344d3a
   ) {
      String local7_1_m12202b8703344d3a = arg1_m12202b8703344d3a.unwrap()
         .map(
            arg0_m66e1f134322f8e1d -> arg0_m66e1f134322f8e1d.location().toString(),
            arg1_mdced3716ebb0ea76 -> "#" + arg1_mdced3716ebb0ea76.location() + " (" + arg3_m12202b8703344d3a.getSecond().getRegisteredName() + ")"
         );
      return showLocateResult(
         arg0_m12202b8703344d3a,
         arg2_m12202b8703344d3a,
         arg3_m12202b8703344d3a,
         arg4_m12202b8703344d3a,
         arg5_m12202b8703344d3a,
         local7_1_m12202b8703344d3a,
         arg6_m12202b8703344d3a
      );
   }

   public static int showLocateResult(
      CommandSourceStack arg0_m7725618457f1052e,
      ResourceOrTagArgument.Result<?> arg1_m7725618457f1052e,
      BlockPos arg2_m7725618457f1052e,
      Pair<BlockPos, ? extends Holder<?>> arg3_m7725618457f1052e,
      String arg4_m7725618457f1052e,
      boolean arg5_m7725618457f1052e,
      Duration arg6_m7725618457f1052e
   ) {
      String local7_1_m7725618457f1052e = arg1_m7725618457f1052e.unwrap()
         .map(
            arg1_m16c1c9393232a390 -> arg1_m7725618457f1052e.asPrintable(),
            arg2_m026dc40c17e23f40 -> arg1_m7725618457f1052e.asPrintable() + " (" + arg3_m7725618457f1052e.getSecond().getRegisteredName() + ")"
         );
      return showLocateResult(
         arg0_m7725618457f1052e,
         arg2_m7725618457f1052e,
         arg3_m7725618457f1052e,
         arg4_m7725618457f1052e,
         arg5_m7725618457f1052e,
         local7_1_m7725618457f1052e,
         arg6_m7725618457f1052e
      );
   }

   private static int locatePoi(CommandSourceStack arg0_mc7a78170a9b1c426, ResourceOrTagArgument.Result<PoiType> arg1_mc7a78170a9b1c426) throws CommandSyntaxException {
      BlockPos local2_1_mc7a78170a9b1c426 = BlockPos.containing(arg0_mc7a78170a9b1c426.getPosition());
      ServerLevel local3_2_mc7a78170a9b1c426 = arg0_mc7a78170a9b1c426.getLevel();
      Stopwatch local4_3_mc7a78170a9b1c426 = Stopwatch.createStarted(Util.TICKER);
      Optional<Pair<Holder<PoiType>, BlockPos>> local5_4_mc7a78170a9b1c426 = local3_2_mc7a78170a9b1c426.getPoiManager()
         .findClosestWithType(arg1_mc7a78170a9b1c426, local2_1_mc7a78170a9b1c426, 256, PoiManager.Occupancy.ANY);
      local4_3_mc7a78170a9b1c426.stop();
      if (local5_4_mc7a78170a9b1c426.isEmpty()) {
         throw ERROR_POI_NOT_FOUND.create(arg1_mc7a78170a9b1c426.asPrintable());
      } else {
         return showLocateResult(
            arg0_mc7a78170a9b1c426,
            arg1_mc7a78170a9b1c426,
            local2_1_mc7a78170a9b1c426,
            local5_4_mc7a78170a9b1c426.get().swap(),
            "commands.locate.poi.success",
            false,
            local4_3_mc7a78170a9b1c426.elapsed()
         );
      }
   }

   private static int locateBiome(CommandSourceStack arg0_mde2c9723c1f4cc9b, ResourceOrTagArgument.Result<Biome> arg1_mde2c9723c1f4cc9b) throws CommandSyntaxException {
      BlockPos local2_1_mde2c9723c1f4cc9b = BlockPos.containing(arg0_mde2c9723c1f4cc9b.getPosition());
      Stopwatch local3_2_mde2c9723c1f4cc9b = Stopwatch.createStarted(Util.TICKER);
      Pair<BlockPos, Holder<Biome>> local4_3_mde2c9723c1f4cc9b = arg0_mde2c9723c1f4cc9b.getLevel()
         .findClosestBiome3d(arg1_mde2c9723c1f4cc9b, local2_1_mde2c9723c1f4cc9b, 6400, 32, 64);
      local3_2_mde2c9723c1f4cc9b.stop();
      if (local4_3_mde2c9723c1f4cc9b == null) {
         throw ERROR_BIOME_NOT_FOUND.create(arg1_mde2c9723c1f4cc9b.asPrintable());
      } else {
         return showLocateResult(
            arg0_mde2c9723c1f4cc9b,
            arg1_mde2c9723c1f4cc9b,
            local2_1_mde2c9723c1f4cc9b,
            local4_3_mde2c9723c1f4cc9b,
            "commands.locate.biome.success",
            true,
            local3_2_mde2c9723c1f4cc9b.elapsed()
         );
      }
   }

   private static Optional<? extends HolderSet.ListBacked<Structure>> getHolders(
      ResourceOrTagKeyArgument.Result<Structure> arg0_mc5a05fc5a5c7f4ea, Registry<Structure> arg1_mc5a05fc5a5c7f4ea
   ) {
      return arg0_mc5a05fc5a5c7f4ea.unwrap()
         .map(
            arg1_m863e7c4a90a60cbe -> arg1_mc5a05fc5a5c7f4ea.get((ResourceKey<Structure>)arg1_m863e7c4a90a60cbe)
               .map(arg0_m8583ef5350b280cc -> HolderSet.direct(arg0_m8583ef5350b280cc)),
            arg1_mc5a05fc5a5c7f4ea::get
         );
   }
}
