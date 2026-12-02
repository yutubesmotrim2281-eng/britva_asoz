package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class LootCommand {
   public static final SuggestionProvider<CommandSourceStack> SUGGEST_LOOT_TABLE = (arg0_m531c5b01b71c3ccc, arg1_m531c5b01b71c3ccc) -> {
      ReloadableServerRegistries.Holder local2_1_m531c5b01b71c3ccc = arg0_m531c5b01b71c3ccc.getSource().getServer().reloadableRegistries();
      return SharedSuggestionProvider.suggestResource(local2_1_m531c5b01b71c3ccc.getKeys(Registries.LOOT_TABLE), arg1_m531c5b01b71c3ccc);
   };
   private static final DynamicCommandExceptionType ERROR_NO_HELD_ITEMS = new DynamicCommandExceptionType(
      arg0_m82d9b35d553aa2e9 -> Component.translatableEscape("commands.drop.no_held_items", arg0_m82d9b35d553aa2e9)
   );
   private static final DynamicCommandExceptionType ERROR_NO_ENTITY_LOOT_TABLE = new DynamicCommandExceptionType(
      arg0_m733535030bd14d45 -> Component.translatableEscape("commands.drop.no_loot_table.entity", arg0_m733535030bd14d45)
   );
   private static final DynamicCommandExceptionType ERROR_NO_BLOCK_LOOT_TABLE = new DynamicCommandExceptionType(
      arg0_m831118b5cc6c492f -> Component.translatableEscape("commands.drop.no_loot_table.block", arg0_m831118b5cc6c492f)
   );

   private static int dropFishingLoot(
      CommandContext<CommandSourceStack> arg0_m736956662f393b91,
      Holder<LootTable> arg1_m736956662f393b91,
      BlockPos arg2_m736956662f393b91,
      ItemStack arg3_m736956662f393b91,
      LootCommand.DropConsumer arg4_m736956662f393b91
   ) throws CommandSyntaxException {
      CommandSourceStack local5_1_m736956662f393b91 = arg0_m736956662f393b91.getSource();
      LootParams local6_2_m736956662f393b91 = new LootParams.Builder(local5_1_m736956662f393b91.getLevel())
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg2_m736956662f393b91))
         .withParameter(LootContextParams.TOOL, arg3_m736956662f393b91)
         .withOptionalParameter(LootContextParams.THIS_ENTITY, local5_1_m736956662f393b91.getEntity())
         .create(LootContextParamSets.FISHING);
      return drop(arg0_m736956662f393b91, arg1_m736956662f393b91, local6_2_m736956662f393b91, arg4_m736956662f393b91);
   }

   private static void callback(CommandSourceStack arg0_ma0f31f36caf99460, List<ItemStack> arg1_ma0f31f36caf99460) {
      if (arg1_ma0f31f36caf99460.size() == 1) {
         ItemStack local2_1_ma0f31f36caf99460 = arg1_ma0f31f36caf99460.get(0);
         arg0_ma0f31f36caf99460.sendSuccess(
            () -> Component.translatable("commands.drop.success.single", local2_1_ma0f31f36caf99460.getCount(), local2_1_ma0f31f36caf99460.getDisplayName()),
            false
         );
      } else {
         arg0_ma0f31f36caf99460.sendSuccess(() -> Component.translatable("commands.drop.success.multiple", arg1_ma0f31f36caf99460.size()), false);
      }
   }

   private static int entityReplace(
      Collection<? extends Entity> arg0_m17b10dba56b6fe04,
      int arg1_m17b10dba56b6fe04,
      int arg2_m17b10dba56b6fe04,
      List<ItemStack> arg3_m17b10dba56b6fe04,
      LootCommand.Callback arg4_m17b10dba56b6fe04
   ) throws CommandSyntaxException {
      List<ItemStack> local5_1_m17b10dba56b6fe04 = Lists.newArrayListWithCapacity(arg3_m17b10dba56b6fe04.size());

      for (Entity local7_3_m17b10dba56b6fe04 : arg0_m17b10dba56b6fe04) {
         if (local7_3_m17b10dba56b6fe04 instanceof ServerPlayer local8_4_m17b10dba56b6fe04) {
            setSlots(local7_3_m17b10dba56b6fe04, arg3_m17b10dba56b6fe04, arg1_m17b10dba56b6fe04, arg2_m17b10dba56b6fe04, local5_1_m17b10dba56b6fe04);
            local8_4_m17b10dba56b6fe04.containerMenu.broadcastChanges();
         } else {
            setSlots(local7_3_m17b10dba56b6fe04, arg3_m17b10dba56b6fe04, arg1_m17b10dba56b6fe04, arg2_m17b10dba56b6fe04, local5_1_m17b10dba56b6fe04);
         }
      }

      arg4_m17b10dba56b6fe04.accept(local5_1_m17b10dba56b6fe04);
      return local5_1_m17b10dba56b6fe04.size();
   }

   private static Container getContainer(CommandSourceStack arg0_m285afe9dd654d812, BlockPos arg1_m285afe9dd654d812) throws CommandSyntaxException {
      BlockEntity local2_1_m285afe9dd654d812 = arg0_m285afe9dd654d812.getLevel().getBlockEntity(arg1_m285afe9dd654d812);
      if (!(local2_1_m285afe9dd654d812 instanceof Container)) {
         throw ItemCommands.ERROR_TARGET_NOT_A_CONTAINER.create(arg1_m285afe9dd654d812.getX(), arg1_m285afe9dd654d812.getY(), arg1_m285afe9dd654d812.getZ());
      } else {
         return (Container)local2_1_m285afe9dd654d812;
      }
   }

   private static int dropBlockLoot(
      CommandContext<CommandSourceStack> arg0_mf8833f6270cd97f8,
      BlockPos arg1_mf8833f6270cd97f8,
      ItemStack arg2_mf8833f6270cd97f8,
      LootCommand.DropConsumer arg3_mf8833f6270cd97f8
   ) throws CommandSyntaxException {
      CommandSourceStack local4_1_mf8833f6270cd97f8 = arg0_mf8833f6270cd97f8.getSource();
      ServerLevel local5_2_mf8833f6270cd97f8 = local4_1_mf8833f6270cd97f8.getLevel();
      BlockState local6_3_mf8833f6270cd97f8 = local5_2_mf8833f6270cd97f8.getBlockState(arg1_mf8833f6270cd97f8);
      BlockEntity local7_4_mf8833f6270cd97f8 = local5_2_mf8833f6270cd97f8.getBlockEntity(arg1_mf8833f6270cd97f8);
      Optional<ResourceKey<LootTable>> local8_5_mf8833f6270cd97f8 = local6_3_mf8833f6270cd97f8.getBlock().getLootTable();
      if (local8_5_mf8833f6270cd97f8.isEmpty()) {
         throw ERROR_NO_BLOCK_LOOT_TABLE.create(local6_3_mf8833f6270cd97f8.getBlock().getName());
      }

      LootParams.Builder local9_7_mf8833f6270cd97f8 = new LootParams.Builder(local5_2_mf8833f6270cd97f8)
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg1_mf8833f6270cd97f8))
         .withParameter(LootContextParams.BLOCK_STATE, local6_3_mf8833f6270cd97f8)
         .withOptionalParameter(LootContextParams.BLOCK_ENTITY, local7_4_mf8833f6270cd97f8)
         .withOptionalParameter(LootContextParams.THIS_ENTITY, local4_1_mf8833f6270cd97f8.getEntity())
         .withParameter(LootContextParams.TOOL, arg2_mf8833f6270cd97f8);
      List<ItemStack> local10_8_mf8833f6270cd97f8 = local6_3_mf8833f6270cd97f8.getDrops(local9_7_mf8833f6270cd97f8);
      return arg3_mf8833f6270cd97f8.accept(
         arg0_mf8833f6270cd97f8,
         local10_8_mf8833f6270cd97f8,
         arg2_mc2cf3c8d177ea35f -> callback(local4_1_mf8833f6270cd97f8, arg2_mc2cf3c8d177ea35f, local8_5_mf8833f6270cd97f8.get())
      );
   }

   private static boolean distributeToContainer(Container arg0_m5ac9874e32fee750, ItemStack arg1_m5ac9874e32fee750) {
      boolean local2_1_m5ac9874e32fee750 = false;

      for (int local3_2_m5ac9874e32fee750 = 0;
         local3_2_m5ac9874e32fee750 < arg0_m5ac9874e32fee750.getContainerSize() && !arg1_m5ac9874e32fee750.isEmpty();
         local3_2_m5ac9874e32fee750++
      ) {
         ItemStack local4_3_m5ac9874e32fee750 = arg0_m5ac9874e32fee750.getItem(local3_2_m5ac9874e32fee750);
         if (arg0_m5ac9874e32fee750.canPlaceItem(local3_2_m5ac9874e32fee750, arg1_m5ac9874e32fee750)) {
            if (local4_3_m5ac9874e32fee750.isEmpty()) {
               arg0_m5ac9874e32fee750.setItem(local3_2_m5ac9874e32fee750, arg1_m5ac9874e32fee750);
               local2_1_m5ac9874e32fee750 = true;
               break;
            }

            if (canMergeItems(local4_3_m5ac9874e32fee750, arg1_m5ac9874e32fee750)) {
               int local5_5_m5ac9874e32fee750 = arg1_m5ac9874e32fee750.getMaxStackSize() - local4_3_m5ac9874e32fee750.getCount();
               int local6_6_m5ac9874e32fee750 = Math.min(arg1_m5ac9874e32fee750.getCount(), local5_5_m5ac9874e32fee750);
               arg1_m5ac9874e32fee750.shrink(local6_6_m5ac9874e32fee750);
               local4_3_m5ac9874e32fee750.grow(local6_6_m5ac9874e32fee750);
               local2_1_m5ac9874e32fee750 = true;
            }
         }
      }

      return local2_1_m5ac9874e32fee750;
   }

   private static int blockReplace(
      CommandSourceStack arg0_m03d1da189ae95d0c,
      BlockPos arg1_m03d1da189ae95d0c,
      int arg2_m03d1da189ae95d0c,
      int arg3_m03d1da189ae95d0c,
      List<ItemStack> arg4_m03d1da189ae95d0c,
      LootCommand.Callback arg5_m03d1da189ae95d0c
   ) throws CommandSyntaxException {
      Container local6_1_m03d1da189ae95d0c = getContainer(arg0_m03d1da189ae95d0c, arg1_m03d1da189ae95d0c);
      int local7_2_m03d1da189ae95d0c = local6_1_m03d1da189ae95d0c.getContainerSize();
      if (arg2_m03d1da189ae95d0c >= 0 && arg2_m03d1da189ae95d0c < local7_2_m03d1da189ae95d0c) {
         List<ItemStack> local8_3_m03d1da189ae95d0c = Lists.newArrayListWithCapacity(arg4_m03d1da189ae95d0c.size());

         for (int local9_4_m03d1da189ae95d0c = 0; local9_4_m03d1da189ae95d0c < arg3_m03d1da189ae95d0c; local9_4_m03d1da189ae95d0c++) {
            int local10_5_m03d1da189ae95d0c = arg2_m03d1da189ae95d0c + local9_4_m03d1da189ae95d0c;
            ItemStack local11_8_m03d1da189ae95d0c = local9_4_m03d1da189ae95d0c < arg4_m03d1da189ae95d0c.size()
               ? arg4_m03d1da189ae95d0c.get(local9_4_m03d1da189ae95d0c)
               : ItemStack.EMPTY;
            if (local6_1_m03d1da189ae95d0c.canPlaceItem(local10_5_m03d1da189ae95d0c, local11_8_m03d1da189ae95d0c)) {
               local6_1_m03d1da189ae95d0c.setItem(local10_5_m03d1da189ae95d0c, local11_8_m03d1da189ae95d0c);
               local8_3_m03d1da189ae95d0c.add(local11_8_m03d1da189ae95d0c);
            }
         }

         arg5_m03d1da189ae95d0c.accept(local8_3_m03d1da189ae95d0c);
         return local8_3_m03d1da189ae95d0c.size();
      } else {
         throw ItemCommands.ERROR_TARGET_INAPPLICABLE_SLOT.create(arg2_m03d1da189ae95d0c);
      }
   }

   private static int dropKillLoot(
      CommandContext<CommandSourceStack> arg0_m7c6dcdd590431e00, Entity arg1_m7c6dcdd590431e00, LootCommand.DropConsumer arg2_m7c6dcdd590431e00
   ) throws CommandSyntaxException {
      Optional<ResourceKey<LootTable>> local3_1_m7c6dcdd590431e00 = arg1_m7c6dcdd590431e00.getLootTable();
      if (local3_1_m7c6dcdd590431e00.isEmpty()) {
         throw ERROR_NO_ENTITY_LOOT_TABLE.create(arg1_m7c6dcdd590431e00.getDisplayName());
      }

      CommandSourceStack local4_3_m7c6dcdd590431e00 = arg0_m7c6dcdd590431e00.getSource();
      LootParams.Builder local5_4_m7c6dcdd590431e00 = new LootParams.Builder(local4_3_m7c6dcdd590431e00.getLevel());
      Entity local6_5_m7c6dcdd590431e00 = local4_3_m7c6dcdd590431e00.getEntity();
      if (local6_5_m7c6dcdd590431e00 instanceof Player local7_6_m7c6dcdd590431e00) {
         local5_4_m7c6dcdd590431e00.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, local7_6_m7c6dcdd590431e00);
      }

      local5_4_m7c6dcdd590431e00.withParameter(LootContextParams.DAMAGE_SOURCE, arg1_m7c6dcdd590431e00.damageSources().magic());
      local5_4_m7c6dcdd590431e00.withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, local6_5_m7c6dcdd590431e00);
      local5_4_m7c6dcdd590431e00.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, local6_5_m7c6dcdd590431e00);
      local5_4_m7c6dcdd590431e00.withParameter(LootContextParams.THIS_ENTITY, arg1_m7c6dcdd590431e00);
      local5_4_m7c6dcdd590431e00.withParameter(LootContextParams.ORIGIN, local4_3_m7c6dcdd590431e00.getPosition());
      LootParams local7_8_m7c6dcdd590431e00 = local5_4_m7c6dcdd590431e00.create(LootContextParamSets.ENTITY);
      LootTable local8_9_m7c6dcdd590431e00 = local4_3_m7c6dcdd590431e00.getServer().reloadableRegistries().getLootTable(local3_1_m7c6dcdd590431e00.get());
      List<ItemStack> local9_10_m7c6dcdd590431e00 = local8_9_m7c6dcdd590431e00.getRandomItems(local7_8_m7c6dcdd590431e00);
      return arg2_m7c6dcdd590431e00.accept(
         arg0_m7c6dcdd590431e00,
         local9_10_m7c6dcdd590431e00,
         arg2_m2c932703847614aa -> callback(local4_3_m7c6dcdd590431e00, arg2_m2c932703847614aa, local3_1_m7c6dcdd590431e00.get())
      );
   }

   private static void setSlots(
      Entity arg0_mb38a0bebbfb43870,
      List<ItemStack> arg1_mb38a0bebbfb43870,
      int arg2_mb38a0bebbfb43870,
      int arg3_mb38a0bebbfb43870,
      List<ItemStack> arg4_mb38a0bebbfb43870
   ) {
      for (int local5_1_mb38a0bebbfb43870 = 0; local5_1_mb38a0bebbfb43870 < arg3_mb38a0bebbfb43870; local5_1_mb38a0bebbfb43870++) {
         ItemStack local6_4_mb38a0bebbfb43870 = local5_1_mb38a0bebbfb43870 < arg1_mb38a0bebbfb43870.size()
            ? arg1_mb38a0bebbfb43870.get(local5_1_mb38a0bebbfb43870)
            : ItemStack.EMPTY;
         SlotAccess local7_5_mb38a0bebbfb43870 = arg0_mb38a0bebbfb43870.getSlot(arg2_mb38a0bebbfb43870 + local5_1_mb38a0bebbfb43870);
         if (local7_5_mb38a0bebbfb43870 != SlotAccess.NULL && local7_5_mb38a0bebbfb43870.set(local6_4_mb38a0bebbfb43870.copy())) {
            arg4_mb38a0bebbfb43870.add(local6_4_mb38a0bebbfb43870);
         }
      }
   }

   private static <T extends ArgumentBuilder<CommandSourceStack, T>> T addTargets(T arg0_m81ca59e740898409, LootCommand.TailProvider arg1_m81ca59e740898409) {
      return arg0_m81ca59e740898409.then(
            Commands.literal("replace")
               .then(
                  Commands.literal("entity")
                     .then(
                        Commands.argument("entities", EntityArgument.entities())
                           .then(
                              arg1_m81ca59e740898409.construct(
                                    Commands.argument("slot", SlotArgument.slot()),
                                    (arg0_m70850d36cc83e93b, arg1_m70850d36cc83e93b, arg2_m70850d36cc83e93b) -> entityReplace(
                                       EntityArgument.getEntities(arg0_m70850d36cc83e93b, "entities"),
                                       SlotArgument.getSlot(arg0_m70850d36cc83e93b, "slot"),
                                       arg1_m70850d36cc83e93b.size(),
                                       arg1_m70850d36cc83e93b,
                                       arg2_m70850d36cc83e93b
                                    )
                                 )
                                 .then(
                                    arg1_m81ca59e740898409.construct(
                                       Commands.argument("count", IntegerArgumentType.integer(0)),
                                       (arg0_m8b0c585b65575fb8, arg1_m8b0c585b65575fb8, arg2_m8b0c585b65575fb8) -> entityReplace(
                                          EntityArgument.getEntities(arg0_m8b0c585b65575fb8, "entities"),
                                          SlotArgument.getSlot(arg0_m8b0c585b65575fb8, "slot"),
                                          IntegerArgumentType.getInteger(arg0_m8b0c585b65575fb8, "count"),
                                          arg1_m8b0c585b65575fb8,
                                          arg2_m8b0c585b65575fb8
                                       )
                                    )
                                 )
                           )
                     )
               )
               .then(
                  Commands.literal("block")
                     .then(
                        Commands.argument("targetPos", BlockPosArgument.blockPos())
                           .then(
                              arg1_m81ca59e740898409.construct(
                                    Commands.argument("slot", SlotArgument.slot()),
                                    (arg0_md6acd6d204b2a4f9, arg1_md6acd6d204b2a4f9, arg2_md6acd6d204b2a4f9) -> blockReplace(
                                       arg0_md6acd6d204b2a4f9.getSource(),
                                       BlockPosArgument.getLoadedBlockPos(arg0_md6acd6d204b2a4f9, "targetPos"),
                                       SlotArgument.getSlot(arg0_md6acd6d204b2a4f9, "slot"),
                                       arg1_md6acd6d204b2a4f9.size(),
                                       arg1_md6acd6d204b2a4f9,
                                       arg2_md6acd6d204b2a4f9
                                    )
                                 )
                                 .then(
                                    arg1_m81ca59e740898409.construct(
                                       Commands.argument("count", IntegerArgumentType.integer(0)),
                                       (arg0_ma42b630ffef53e34, arg1_ma42b630ffef53e34, arg2_ma42b630ffef53e34) -> blockReplace(
                                          arg0_ma42b630ffef53e34.getSource(),
                                          BlockPosArgument.getLoadedBlockPos(arg0_ma42b630ffef53e34, "targetPos"),
                                          IntegerArgumentType.getInteger(arg0_ma42b630ffef53e34, "slot"),
                                          IntegerArgumentType.getInteger(arg0_ma42b630ffef53e34, "count"),
                                          arg1_ma42b630ffef53e34,
                                          arg2_ma42b630ffef53e34
                                       )
                                    )
                                 )
                           )
                     )
               )
         )
         .then(
            Commands.literal("insert")
               .then(
                  arg1_m81ca59e740898409.construct(
                     Commands.argument("targetPos", BlockPosArgument.blockPos()),
                     (arg0_mf31ec96efebfa3f9, arg1_mf31ec96efebfa3f9, arg2_mf31ec96efebfa3f9) -> blockDistribute(
                        arg0_mf31ec96efebfa3f9.getSource(),
                        BlockPosArgument.getLoadedBlockPos(arg0_mf31ec96efebfa3f9, "targetPos"),
                        arg1_mf31ec96efebfa3f9,
                        arg2_mf31ec96efebfa3f9
                     )
                  )
               )
         )
         .then(
            Commands.literal("give")
               .then(
                  arg1_m81ca59e740898409.construct(
                     Commands.argument("players", EntityArgument.players()),
                     (arg0_m6a130a46a6c43d0e, arg1_m6a130a46a6c43d0e, arg2_m6a130a46a6c43d0e) -> playerGive(
                        EntityArgument.getPlayers(arg0_m6a130a46a6c43d0e, "players"), arg1_m6a130a46a6c43d0e, arg2_m6a130a46a6c43d0e
                     )
                  )
               )
         )
         .then(
            Commands.literal("spawn")
               .then(
                  arg1_m81ca59e740898409.construct(
                     Commands.argument("targetPos", Vec3Argument.vec3()),
                     (arg0_md05b0ac6b7c09943, arg1_md05b0ac6b7c09943, arg2_md05b0ac6b7c09943) -> dropInWorld(
                        arg0_md05b0ac6b7c09943.getSource(),
                        Vec3Argument.getVec3(arg0_md05b0ac6b7c09943, "targetPos"),
                        arg1_md05b0ac6b7c09943,
                        arg2_md05b0ac6b7c09943
                     )
                  )
               )
         );
   }

   private static void callback(
      CommandSourceStack arg0_m9b42a179a7921538, List<ItemStack> arg1_m9b42a179a7921538, ResourceKey<LootTable> arg2_m9b42a179a7921538
   ) {
      if (arg1_m9b42a179a7921538.size() == 1) {
         ItemStack local3_1_m9b42a179a7921538 = arg1_m9b42a179a7921538.get(0);
         arg0_m9b42a179a7921538.sendSuccess(
            () -> Component.translatable(
               "commands.drop.success.single_with_table",
               local3_1_m9b42a179a7921538.getCount(),
               local3_1_m9b42a179a7921538.getDisplayName(),
               Component.translationArg(arg2_m9b42a179a7921538.location())
            ),
            false
         );
      } else {
         arg0_m9b42a179a7921538.sendSuccess(
            () -> Component.translatable(
               "commands.drop.success.multiple_with_table", arg1_m9b42a179a7921538.size(), Component.translationArg(arg2_m9b42a179a7921538.location())
            ),
            false
         );
      }
   }

   private static boolean canMergeItems(ItemStack arg0_m22cfc829eb223fd2, ItemStack arg1_m22cfc829eb223fd2) {
      return arg0_m22cfc829eb223fd2.getCount() <= arg0_m22cfc829eb223fd2.getMaxStackSize()
         && ItemStack.isSameItemSameComponents(arg0_m22cfc829eb223fd2, arg1_m22cfc829eb223fd2);
   }

   private static int dropChestLoot(
      CommandContext<CommandSourceStack> arg0_ma57a9db22287ef19, Holder<LootTable> arg1_ma57a9db22287ef19, LootCommand.DropConsumer arg2_ma57a9db22287ef19
   ) throws CommandSyntaxException {
      CommandSourceStack local3_1_ma57a9db22287ef19 = arg0_ma57a9db22287ef19.getSource();
      LootParams local4_2_ma57a9db22287ef19 = new LootParams.Builder(local3_1_ma57a9db22287ef19.getLevel())
         .withOptionalParameter(LootContextParams.THIS_ENTITY, local3_1_ma57a9db22287ef19.getEntity())
         .withParameter(LootContextParams.ORIGIN, local3_1_ma57a9db22287ef19.getPosition())
         .create(LootContextParamSets.CHEST);
      return drop(arg0_ma57a9db22287ef19, arg1_ma57a9db22287ef19, local4_2_ma57a9db22287ef19, arg2_ma57a9db22287ef19);
   }

   private static int blockDistribute(
      CommandSourceStack arg0_mf76c8c59e56d7683,
      BlockPos arg1_mf76c8c59e56d7683,
      List<ItemStack> arg2_mf76c8c59e56d7683,
      LootCommand.Callback arg3_mf76c8c59e56d7683
   ) throws CommandSyntaxException {
      Container local4_1_mf76c8c59e56d7683 = getContainer(arg0_mf76c8c59e56d7683, arg1_mf76c8c59e56d7683);
      List<ItemStack> local5_2_mf76c8c59e56d7683 = Lists.newArrayListWithCapacity(arg2_mf76c8c59e56d7683.size());

      for (ItemStack local7_4_mf76c8c59e56d7683 : arg2_mf76c8c59e56d7683) {
         if (distributeToContainer(local4_1_mf76c8c59e56d7683, local7_4_mf76c8c59e56d7683.copy())) {
            local4_1_mf76c8c59e56d7683.setChanged();
            local5_2_mf76c8c59e56d7683.add(local7_4_mf76c8c59e56d7683);
         }
      }

      arg3_mf76c8c59e56d7683.accept(local5_2_mf76c8c59e56d7683);
      return local5_2_mf76c8c59e56d7683.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mb0efe6c02549048d, CommandBuildContext arg1_mb0efe6c02549048d) {
      arg0_mb0efe6c02549048d.register(
         addTargets(
            Commands.literal("loot").requires(arg0_m5de3fbfa9062e3a8 -> arg0_m5de3fbfa9062e3a8.hasPermission(2)),
            (arg1_m756d1315124f8190, arg2_m756d1315124f8190) -> arg1_m756d1315124f8190.then(
                  Commands.literal("fish")
                     .then(
                        Commands.argument("loot_table", ResourceOrIdArgument.lootTable(arg1_mb0efe6c02549048d))
                           .suggests(SUGGEST_LOOT_TABLE)
                           .then(
                              Commands.argument("pos", BlockPosArgument.blockPos())
                                 .executes(
                                    arg1_m5526d24df399fafd -> dropFishingLoot(
                                       arg1_m5526d24df399fafd,
                                       ResourceOrIdArgument.getLootTable(arg1_m5526d24df399fafd, "loot_table"),
                                       BlockPosArgument.getLoadedBlockPos(arg1_m5526d24df399fafd, "pos"),
                                       ItemStack.EMPTY,
                                       arg2_m756d1315124f8190
                                    )
                                 )
                                 .then(
                                    Commands.argument("tool", ItemArgument.item(arg1_mb0efe6c02549048d))
                                       .executes(
                                          arg1_m842812abea8754d0 -> dropFishingLoot(
                                             arg1_m842812abea8754d0,
                                             ResourceOrIdArgument.getLootTable(arg1_m842812abea8754d0, "loot_table"),
                                             BlockPosArgument.getLoadedBlockPos(arg1_m842812abea8754d0, "pos"),
                                             ItemArgument.getItem(arg1_m842812abea8754d0, "tool").createItemStack(1, false),
                                             arg2_m756d1315124f8190
                                          )
                                       )
                                 )
                                 .then(
                                    Commands.literal("mainhand")
                                       .executes(
                                          arg1_mc596ca7ad18ed5d1 -> dropFishingLoot(
                                             arg1_mc596ca7ad18ed5d1,
                                             ResourceOrIdArgument.getLootTable(arg1_mc596ca7ad18ed5d1, "loot_table"),
                                             BlockPosArgument.getLoadedBlockPos(arg1_mc596ca7ad18ed5d1, "pos"),
                                             getSourceHandItem(arg1_mc596ca7ad18ed5d1.getSource(), EquipmentSlot.MAINHAND),
                                             arg2_m756d1315124f8190
                                          )
                                       )
                                 )
                                 .then(
                                    Commands.literal("offhand")
                                       .executes(
                                          arg1_mcd51535cd221b5b2 -> dropFishingLoot(
                                             arg1_mcd51535cd221b5b2,
                                             ResourceOrIdArgument.getLootTable(arg1_mcd51535cd221b5b2, "loot_table"),
                                             BlockPosArgument.getLoadedBlockPos(arg1_mcd51535cd221b5b2, "pos"),
                                             getSourceHandItem(arg1_mcd51535cd221b5b2.getSource(), EquipmentSlot.OFFHAND),
                                             arg2_m756d1315124f8190
                                          )
                                       )
                                 )
                           )
                     )
               )
               .then(
                  Commands.literal("loot")
                     .then(
                        Commands.argument("loot_table", ResourceOrIdArgument.lootTable(arg1_mb0efe6c02549048d))
                           .suggests(SUGGEST_LOOT_TABLE)
                           .executes(
                              arg1_m14a04ff96cf78bbe -> dropChestLoot(
                                 arg1_m14a04ff96cf78bbe, ResourceOrIdArgument.getLootTable(arg1_m14a04ff96cf78bbe, "loot_table"), arg2_m756d1315124f8190
                              )
                           )
                     )
               )
               .then(
                  Commands.literal("kill")
                     .then(
                        Commands.argument("target", EntityArgument.entity())
                           .executes(
                              arg1_m1263f273ff633cbc -> dropKillLoot(
                                 arg1_m1263f273ff633cbc, EntityArgument.getEntity(arg1_m1263f273ff633cbc, "target"), arg2_m756d1315124f8190
                              )
                           )
                     )
               )
               .then(
                  Commands.literal("mine")
                     .then(
                        Commands.argument("pos", BlockPosArgument.blockPos())
                           .executes(
                              arg1_mb070d02ef3340c55 -> dropBlockLoot(
                                 arg1_mb070d02ef3340c55,
                                 BlockPosArgument.getLoadedBlockPos(arg1_mb070d02ef3340c55, "pos"),
                                 ItemStack.EMPTY,
                                 arg2_m756d1315124f8190
                              )
                           )
                           .then(
                              Commands.argument("tool", ItemArgument.item(arg1_mb0efe6c02549048d))
                                 .executes(
                                    arg1_m84044778cf23d4c0 -> dropBlockLoot(
                                       arg1_m84044778cf23d4c0,
                                       BlockPosArgument.getLoadedBlockPos(arg1_m84044778cf23d4c0, "pos"),
                                       ItemArgument.getItem(arg1_m84044778cf23d4c0, "tool").createItemStack(1, false),
                                       arg2_m756d1315124f8190
                                    )
                                 )
                           )
                           .then(
                              Commands.literal("mainhand")
                                 .executes(
                                    arg1_maaa834318cd33be5 -> dropBlockLoot(
                                       arg1_maaa834318cd33be5,
                                       BlockPosArgument.getLoadedBlockPos(arg1_maaa834318cd33be5, "pos"),
                                       getSourceHandItem(arg1_maaa834318cd33be5.getSource(), EquipmentSlot.MAINHAND),
                                       arg2_m756d1315124f8190
                                    )
                                 )
                           )
                           .then(
                              Commands.literal("offhand")
                                 .executes(
                                    arg1_m969970e5f847dd1b -> dropBlockLoot(
                                       arg1_m969970e5f847dd1b,
                                       BlockPosArgument.getLoadedBlockPos(arg1_m969970e5f847dd1b, "pos"),
                                       getSourceHandItem(arg1_m969970e5f847dd1b.getSource(), EquipmentSlot.OFFHAND),
                                       arg2_m756d1315124f8190
                                    )
                                 )
                           )
                     )
               )
         )
      );
   }

   private static int drop(
      CommandContext<CommandSourceStack> arg0_mb3ebb3ee509f1b4f,
      Holder<LootTable> arg1_mb3ebb3ee509f1b4f,
      LootParams arg2_mb3ebb3ee509f1b4f,
      LootCommand.DropConsumer arg3_mb3ebb3ee509f1b4f
   ) throws CommandSyntaxException {
      CommandSourceStack local4_1_mb3ebb3ee509f1b4f = arg0_mb3ebb3ee509f1b4f.getSource();
      List<ItemStack> local5_2_mb3ebb3ee509f1b4f = arg1_mb3ebb3ee509f1b4f.value().getRandomItems(arg2_mb3ebb3ee509f1b4f);
      return arg3_mb3ebb3ee509f1b4f.accept(
         arg0_mb3ebb3ee509f1b4f, local5_2_mb3ebb3ee509f1b4f, arg1_m72f54fccae477efe -> callback(local4_1_mb3ebb3ee509f1b4f, arg1_m72f54fccae477efe)
      );
   }

   private static int dropInWorld(
      CommandSourceStack arg0_mdd1f8d8a689ee995,
      Vec3 arg1_mdd1f8d8a689ee995,
      List<ItemStack> arg2_mdd1f8d8a689ee995,
      LootCommand.Callback arg3_mdd1f8d8a689ee995
   ) throws CommandSyntaxException {
      ServerLevel local4_1_mdd1f8d8a689ee995 = arg0_mdd1f8d8a689ee995.getLevel();
      arg2_mdd1f8d8a689ee995.forEach(
         arg2_m4625055f2a802224 -> {
            ItemEntity local3_1_m4625055f2a802224 = new ItemEntity(
               local4_1_mdd1f8d8a689ee995, arg1_mdd1f8d8a689ee995.x, arg1_mdd1f8d8a689ee995.y, arg1_mdd1f8d8a689ee995.z, arg2_m4625055f2a802224.copy()
            );
            local3_1_m4625055f2a802224.setDefaultPickUpDelay();
            local4_1_mdd1f8d8a689ee995.addFreshEntity(local3_1_m4625055f2a802224);
         }
      );
      arg3_mdd1f8d8a689ee995.accept(arg2_mdd1f8d8a689ee995);
      return arg2_mdd1f8d8a689ee995.size();
   }

   private static ItemStack getSourceHandItem(CommandSourceStack arg0_ma774f5f01ebb5fea, EquipmentSlot arg1_ma774f5f01ebb5fea) throws CommandSyntaxException {
      Entity local2_1_ma774f5f01ebb5fea = arg0_ma774f5f01ebb5fea.getEntityOrException();
      if (local2_1_ma774f5f01ebb5fea instanceof LivingEntity) {
         return ((LivingEntity)local2_1_ma774f5f01ebb5fea).getItemBySlot(arg1_ma774f5f01ebb5fea);
      } else {
         throw ERROR_NO_HELD_ITEMS.create(local2_1_ma774f5f01ebb5fea.getDisplayName());
      }
   }

   private static int playerGive(
      Collection<ServerPlayer> arg0_m7fb47237cb862edd, List<ItemStack> arg1_m7fb47237cb862edd, LootCommand.Callback arg2_m7fb47237cb862edd
   ) throws CommandSyntaxException {
      List<ItemStack> local3_1_m7fb47237cb862edd = Lists.newArrayListWithCapacity(arg1_m7fb47237cb862edd.size());

      for (ItemStack local5_3_m7fb47237cb862edd : arg1_m7fb47237cb862edd) {
         for (ServerPlayer local7_5_m7fb47237cb862edd : arg0_m7fb47237cb862edd) {
            if (local7_5_m7fb47237cb862edd.getInventory().add(local5_3_m7fb47237cb862edd.copy())) {
               local3_1_m7fb47237cb862edd.add(local5_3_m7fb47237cb862edd);
            }
         }
      }

      arg2_m7fb47237cb862edd.accept(local3_1_m7fb47237cb862edd);
      return local3_1_m7fb47237cb862edd.size();
   }

   @FunctionalInterface
   interface Callback {
      void accept(List<ItemStack> var1) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface DropConsumer {
      int accept(CommandContext<CommandSourceStack> var1, List<ItemStack> var2, LootCommand.Callback var3) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface TailProvider {
      ArgumentBuilder<CommandSourceStack, ?> construct(ArgumentBuilder<CommandSourceStack, ?> var1, LootCommand.DropConsumer var2);
   }
}
