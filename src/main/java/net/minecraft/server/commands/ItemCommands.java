package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class ItemCommands {
   static final Dynamic3CommandExceptionType ERROR_TARGET_NOT_A_CONTAINER = new Dynamic3CommandExceptionType(
      (arg0_mfcc7381feafbd610, arg1_mfcc7381feafbd610, arg2_mfcc7381feafbd610) -> Component.translatableEscape(
         "commands.item.target.not_a_container", arg0_mfcc7381feafbd610, arg1_mfcc7381feafbd610, arg2_mfcc7381feafbd610
      )
   );
   static final Dynamic3CommandExceptionType ERROR_SOURCE_NOT_A_CONTAINER = new Dynamic3CommandExceptionType(
      (arg0_m8268c28b36ce67d9, arg1_m8268c28b36ce67d9, arg2_m8268c28b36ce67d9) -> Component.translatableEscape(
         "commands.item.source.not_a_container", arg0_m8268c28b36ce67d9, arg1_m8268c28b36ce67d9, arg2_m8268c28b36ce67d9
      )
   );
   static final DynamicCommandExceptionType ERROR_TARGET_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(
      arg0_m7d123fed296c03e6 -> Component.translatableEscape("commands.item.target.no_such_slot", arg0_m7d123fed296c03e6)
   );
   private static final DynamicCommandExceptionType ERROR_SOURCE_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(
      arg0_m2e92f13f9bc871a1 -> Component.translatableEscape("commands.item.source.no_such_slot", arg0_m2e92f13f9bc871a1)
   );
   private static final DynamicCommandExceptionType ERROR_TARGET_NO_CHANGES = new DynamicCommandExceptionType(
      arg0_mbeeea2783242bae8 -> Component.translatableEscape("commands.item.target.no_changes", arg0_mbeeea2783242bae8)
   );
   private static final Dynamic2CommandExceptionType ERROR_TARGET_NO_CHANGES_KNOWN_ITEM = new Dynamic2CommandExceptionType(
      (arg0_mba1cac4268a39493, arg1_mba1cac4268a39493) -> Component.translatableEscape(
         "commands.item.target.no_changed.known_item", arg0_mba1cac4268a39493, arg1_mba1cac4268a39493
      )
   );
   private static final SuggestionProvider<CommandSourceStack> SUGGEST_MODIFIER = (arg0_mb2ab8c462869cf16, arg1_mb2ab8c462869cf16) -> {
      ReloadableServerRegistries.Holder local2_1_mb2ab8c462869cf16 = arg0_mb2ab8c462869cf16.getSource().getServer().reloadableRegistries();
      return SharedSuggestionProvider.suggestResource(local2_1_mb2ab8c462869cf16.getKeys(Registries.ITEM_MODIFIER), arg1_mb2ab8c462869cf16);
   };

   private static int setEntityItem(
      CommandSourceStack arg0_mffe54d26a844d1cb,
      Collection<? extends Entity> arg1_mffe54d26a844d1cb,
      int arg2_mffe54d26a844d1cb,
      ItemStack arg3_mffe54d26a844d1cb
   ) throws CommandSyntaxException {
      List<Entity> local4_1_mffe54d26a844d1cb = Lists.newArrayListWithCapacity(arg1_mffe54d26a844d1cb.size());

      for (Entity local6_3_mffe54d26a844d1cb : arg1_mffe54d26a844d1cb) {
         SlotAccess local7_4_mffe54d26a844d1cb = local6_3_mffe54d26a844d1cb.getSlot(arg2_mffe54d26a844d1cb);
         if (local7_4_mffe54d26a844d1cb != SlotAccess.NULL && local7_4_mffe54d26a844d1cb.set(arg3_mffe54d26a844d1cb.copy())) {
            local4_1_mffe54d26a844d1cb.add(local6_3_mffe54d26a844d1cb);
            if (local6_3_mffe54d26a844d1cb instanceof ServerPlayer) {
               ((ServerPlayer)local6_3_mffe54d26a844d1cb).containerMenu.broadcastChanges();
            }
         }
      }

      if (local4_1_mffe54d26a844d1cb.isEmpty()) {
         throw ERROR_TARGET_NO_CHANGES_KNOWN_ITEM.create(arg3_mffe54d26a844d1cb.getDisplayName(), arg2_mffe54d26a844d1cb);
      }

      if (local4_1_mffe54d26a844d1cb.size() == 1) {
         arg0_mffe54d26a844d1cb.sendSuccess(
            () -> Component.translatable(
               "commands.item.entity.set.success.single",
               local4_1_mffe54d26a844d1cb.iterator().next().getDisplayName(),
               arg3_mffe54d26a844d1cb.getDisplayName()
            ),
            true
         );
      } else {
         arg0_mffe54d26a844d1cb.sendSuccess(
            () -> Component.translatable(
               "commands.item.entity.set.success.multiple", local4_1_mffe54d26a844d1cb.size(), arg3_mffe54d26a844d1cb.getDisplayName()
            ),
            true
         );
      }

      return local4_1_mffe54d26a844d1cb.size();
   }

   private static int modifyBlockItem(
      CommandSourceStack arg0_m22f7e19c427ebdcd, BlockPos arg1_m22f7e19c427ebdcd, int arg2_m22f7e19c427ebdcd, Holder<LootItemFunction> arg3_m22f7e19c427ebdcd
   ) throws CommandSyntaxException {
      Container local4_1_m22f7e19c427ebdcd = getContainer(arg0_m22f7e19c427ebdcd, arg1_m22f7e19c427ebdcd, ERROR_TARGET_NOT_A_CONTAINER);
      if (arg2_m22f7e19c427ebdcd >= 0 && arg2_m22f7e19c427ebdcd < local4_1_m22f7e19c427ebdcd.getContainerSize()) {
         ItemStack local5_2_m22f7e19c427ebdcd = applyModifier(
            arg0_m22f7e19c427ebdcd, arg3_m22f7e19c427ebdcd, local4_1_m22f7e19c427ebdcd.getItem(arg2_m22f7e19c427ebdcd)
         );
         local4_1_m22f7e19c427ebdcd.setItem(arg2_m22f7e19c427ebdcd, local5_2_m22f7e19c427ebdcd);
         arg0_m22f7e19c427ebdcd.sendSuccess(
            () -> Component.translatable(
               "commands.item.block.set.success",
               arg1_m22f7e19c427ebdcd.getX(),
               arg1_m22f7e19c427ebdcd.getY(),
               arg1_m22f7e19c427ebdcd.getZ(),
               local5_2_m22f7e19c427ebdcd.getDisplayName()
            ),
            true
         );
         return 1;
      } else {
         throw ERROR_TARGET_INAPPLICABLE_SLOT.create(arg2_m22f7e19c427ebdcd);
      }
   }

   private static ItemStack applyModifier(
      CommandSourceStack arg0_m58df1cf9c94bf07a, Holder<LootItemFunction> arg1_m58df1cf9c94bf07a, ItemStack arg2_m58df1cf9c94bf07a
   ) {
      ServerLevel local3_1_m58df1cf9c94bf07a = arg0_m58df1cf9c94bf07a.getLevel();
      LootParams local4_2_m58df1cf9c94bf07a = new LootParams.Builder(local3_1_m58df1cf9c94bf07a)
         .withParameter(LootContextParams.ORIGIN, arg0_m58df1cf9c94bf07a.getPosition())
         .withOptionalParameter(LootContextParams.THIS_ENTITY, arg0_m58df1cf9c94bf07a.getEntity())
         .create(LootContextParamSets.COMMAND);
      LootContext local5_3_m58df1cf9c94bf07a = new LootContext.Builder(local4_2_m58df1cf9c94bf07a).create(Optional.empty());
      local5_3_m58df1cf9c94bf07a.pushVisitedElement(LootContext.createVisitedEntry(arg1_m58df1cf9c94bf07a.value()));
      ItemStack local6_4_m58df1cf9c94bf07a = arg1_m58df1cf9c94bf07a.value().apply(arg2_m58df1cf9c94bf07a, local5_3_m58df1cf9c94bf07a);
      local6_4_m58df1cf9c94bf07a.limitSize(local6_4_m58df1cf9c94bf07a.getMaxStackSize());
      return local6_4_m58df1cf9c94bf07a;
   }

   private static int blockToBlock(
      CommandSourceStack arg0_m887ce1b5cbe3147f,
      BlockPos arg1_m887ce1b5cbe3147f,
      int arg2_m887ce1b5cbe3147f,
      BlockPos arg3_m887ce1b5cbe3147f,
      int arg4_m887ce1b5cbe3147f,
      Holder<LootItemFunction> arg5_m887ce1b5cbe3147f
   ) throws CommandSyntaxException {
      return setBlockItem(
         arg0_m887ce1b5cbe3147f,
         arg3_m887ce1b5cbe3147f,
         arg4_m887ce1b5cbe3147f,
         applyModifier(arg0_m887ce1b5cbe3147f, arg5_m887ce1b5cbe3147f, getBlockItem(arg0_m887ce1b5cbe3147f, arg1_m887ce1b5cbe3147f, arg2_m887ce1b5cbe3147f))
      );
   }

   private static int entityToBlock(
      CommandSourceStack arg0_m55223c55ca4adc62,
      Entity arg1_m55223c55ca4adc62,
      int arg2_m55223c55ca4adc62,
      BlockPos arg3_m55223c55ca4adc62,
      int arg4_m55223c55ca4adc62
   ) throws CommandSyntaxException {
      return setBlockItem(arg0_m55223c55ca4adc62, arg3_m55223c55ca4adc62, arg4_m55223c55ca4adc62, getEntityItem(arg1_m55223c55ca4adc62, arg2_m55223c55ca4adc62));
   }

   private static int blockToEntities(
      CommandSourceStack arg0_m46b6c1c264de5798,
      BlockPos arg1_m46b6c1c264de5798,
      int arg2_m46b6c1c264de5798,
      Collection<? extends Entity> arg3_m46b6c1c264de5798,
      int arg4_m46b6c1c264de5798,
      Holder<LootItemFunction> arg5_m46b6c1c264de5798
   ) throws CommandSyntaxException {
      return setEntityItem(
         arg0_m46b6c1c264de5798,
         arg3_m46b6c1c264de5798,
         arg4_m46b6c1c264de5798,
         applyModifier(arg0_m46b6c1c264de5798, arg5_m46b6c1c264de5798, getBlockItem(arg0_m46b6c1c264de5798, arg1_m46b6c1c264de5798, arg2_m46b6c1c264de5798))
      );
   }

   private static ItemStack getBlockItem(CommandSourceStack arg0_m1fdb9447da2deeb8, BlockPos arg1_m1fdb9447da2deeb8, int arg2_m1fdb9447da2deeb8) throws CommandSyntaxException {
      Container local3_1_m1fdb9447da2deeb8 = getContainer(arg0_m1fdb9447da2deeb8, arg1_m1fdb9447da2deeb8, ERROR_SOURCE_NOT_A_CONTAINER);
      if (arg2_m1fdb9447da2deeb8 >= 0 && arg2_m1fdb9447da2deeb8 < local3_1_m1fdb9447da2deeb8.getContainerSize()) {
         return local3_1_m1fdb9447da2deeb8.getItem(arg2_m1fdb9447da2deeb8).copy();
      } else {
         throw ERROR_SOURCE_INAPPLICABLE_SLOT.create(arg2_m1fdb9447da2deeb8);
      }
   }

   static Container getContainer(
      CommandSourceStack arg0_me3bc879ec741d20a, BlockPos arg1_me3bc879ec741d20a, Dynamic3CommandExceptionType arg2_me3bc879ec741d20a
   ) throws CommandSyntaxException {
      BlockEntity local3_1_me3bc879ec741d20a = arg0_me3bc879ec741d20a.getLevel().getBlockEntity(arg1_me3bc879ec741d20a);
      if (!(local3_1_me3bc879ec741d20a instanceof Container)) {
         throw arg2_me3bc879ec741d20a.create(arg1_me3bc879ec741d20a.getX(), arg1_me3bc879ec741d20a.getY(), arg1_me3bc879ec741d20a.getZ());
      } else {
         return (Container)local3_1_me3bc879ec741d20a;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mda91b5a9be1e6108, CommandBuildContext arg1_mda91b5a9be1e6108) {
      arg0_mda91b5a9be1e6108.register(
         Commands.literal("item")
            .requires(arg0_mbfbd871438899e51 -> arg0_mbfbd871438899e51.hasPermission(2))
            .then(
               Commands.literal("replace")
                  .then(
                     Commands.literal("block")
                        .then(
                           Commands.argument("pos", BlockPosArgument.blockPos())
                              .then(
                                 Commands.argument("slot", SlotArgument.slot())
                                    .then(
                                       Commands.literal("with")
                                          .then(
                                             Commands.argument("item", ItemArgument.item(arg1_mda91b5a9be1e6108))
                                                .executes(
                                                   arg0_mfff0c64892331bb0 -> setBlockItem(
                                                      arg0_mfff0c64892331bb0.getSource(),
                                                      BlockPosArgument.getLoadedBlockPos(arg0_mfff0c64892331bb0, "pos"),
                                                      SlotArgument.getSlot(arg0_mfff0c64892331bb0, "slot"),
                                                      ItemArgument.getItem(arg0_mfff0c64892331bb0, "item").createItemStack(1, false)
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("count", IntegerArgumentType.integer(1, 99))
                                                      .executes(
                                                         arg0_m974932eafefeec23 -> setBlockItem(
                                                            arg0_m974932eafefeec23.getSource(),
                                                            BlockPosArgument.getLoadedBlockPos(arg0_m974932eafefeec23, "pos"),
                                                            SlotArgument.getSlot(arg0_m974932eafefeec23, "slot"),
                                                            ItemArgument.getItem(arg0_m974932eafefeec23, "item")
                                                               .createItemStack(IntegerArgumentType.getInteger(arg0_m974932eafefeec23, "count"), true)
                                                         )
                                                      )
                                                )
                                          )
                                    )
                                    .then(
                                       Commands.literal("from")
                                          .then(
                                             Commands.literal("block")
                                                .then(
                                                   Commands.argument("source", BlockPosArgument.blockPos())
                                                      .then(
                                                         Commands.argument("sourceSlot", SlotArgument.slot())
                                                            .executes(
                                                               arg0_m89772ee8ba9da44f -> blockToBlock(
                                                                  arg0_m89772ee8ba9da44f.getSource(),
                                                                  BlockPosArgument.getLoadedBlockPos(arg0_m89772ee8ba9da44f, "source"),
                                                                  SlotArgument.getSlot(arg0_m89772ee8ba9da44f, "sourceSlot"),
                                                                  BlockPosArgument.getLoadedBlockPos(arg0_m89772ee8ba9da44f, "pos"),
                                                                  SlotArgument.getSlot(arg0_m89772ee8ba9da44f, "slot")
                                                               )
                                                            )
                                                            .then(
                                                               Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                                                  .suggests(SUGGEST_MODIFIER)
                                                                  .executes(
                                                                     arg0_me113f185a7a80ef0 -> blockToBlock(
                                                                        (CommandSourceStack)arg0_me113f185a7a80ef0.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(arg0_me113f185a7a80ef0, "source"),
                                                                        SlotArgument.getSlot(arg0_me113f185a7a80ef0, "sourceSlot"),
                                                                        BlockPosArgument.getLoadedBlockPos(arg0_me113f185a7a80ef0, "pos"),
                                                                        SlotArgument.getSlot(arg0_me113f185a7a80ef0, "slot"),
                                                                        ResourceOrIdArgument.getLootModifier(arg0_me113f185a7a80ef0, "modifier")
                                                                     )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                          .then(
                                             Commands.literal("entity")
                                                .then(
                                                   Commands.argument("source", EntityArgument.entity())
                                                      .then(
                                                         Commands.argument("sourceSlot", SlotArgument.slot())
                                                            .executes(
                                                               arg0_mdc86f9d1670f4349 -> entityToBlock(
                                                                  arg0_mdc86f9d1670f4349.getSource(),
                                                                  EntityArgument.getEntity(arg0_mdc86f9d1670f4349, "source"),
                                                                  SlotArgument.getSlot(arg0_mdc86f9d1670f4349, "sourceSlot"),
                                                                  BlockPosArgument.getLoadedBlockPos(arg0_mdc86f9d1670f4349, "pos"),
                                                                  SlotArgument.getSlot(arg0_mdc86f9d1670f4349, "slot")
                                                               )
                                                            )
                                                            .then(
                                                               Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                                                  .suggests(SUGGEST_MODIFIER)
                                                                  .executes(
                                                                     arg0_m024e204ad4fb77fe -> entityToBlock(
                                                                        (CommandSourceStack)arg0_m024e204ad4fb77fe.getSource(),
                                                                        EntityArgument.getEntity(arg0_m024e204ad4fb77fe, "source"),
                                                                        SlotArgument.getSlot(arg0_m024e204ad4fb77fe, "sourceSlot"),
                                                                        BlockPosArgument.getLoadedBlockPos(arg0_m024e204ad4fb77fe, "pos"),
                                                                        SlotArgument.getSlot(arg0_m024e204ad4fb77fe, "slot"),
                                                                        ResourceOrIdArgument.getLootModifier(arg0_m024e204ad4fb77fe, "modifier")
                                                                     )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("entity")
                        .then(
                           Commands.argument("targets", EntityArgument.entities())
                              .then(
                                 Commands.argument("slot", SlotArgument.slot())
                                    .then(
                                       Commands.literal("with")
                                          .then(
                                             Commands.argument("item", ItemArgument.item(arg1_mda91b5a9be1e6108))
                                                .executes(
                                                   arg0_m7dcb6e39a5006bda -> setEntityItem(
                                                      arg0_m7dcb6e39a5006bda.getSource(),
                                                      EntityArgument.getEntities(arg0_m7dcb6e39a5006bda, "targets"),
                                                      SlotArgument.getSlot(arg0_m7dcb6e39a5006bda, "slot"),
                                                      ItemArgument.getItem(arg0_m7dcb6e39a5006bda, "item").createItemStack(1, false)
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("count", IntegerArgumentType.integer(1, 99))
                                                      .executes(
                                                         arg0_m691ebb75bffd5474 -> setEntityItem(
                                                            arg0_m691ebb75bffd5474.getSource(),
                                                            EntityArgument.getEntities(arg0_m691ebb75bffd5474, "targets"),
                                                            SlotArgument.getSlot(arg0_m691ebb75bffd5474, "slot"),
                                                            ItemArgument.getItem(arg0_m691ebb75bffd5474, "item")
                                                               .createItemStack(IntegerArgumentType.getInteger(arg0_m691ebb75bffd5474, "count"), true)
                                                         )
                                                      )
                                                )
                                          )
                                    )
                                    .then(
                                       Commands.literal("from")
                                          .then(
                                             Commands.literal("block")
                                                .then(
                                                   Commands.argument("source", BlockPosArgument.blockPos())
                                                      .then(
                                                         Commands.argument("sourceSlot", SlotArgument.slot())
                                                            .executes(
                                                               arg0_m08a6dae604214a23 -> blockToEntities(
                                                                  arg0_m08a6dae604214a23.getSource(),
                                                                  BlockPosArgument.getLoadedBlockPos(arg0_m08a6dae604214a23, "source"),
                                                                  SlotArgument.getSlot(arg0_m08a6dae604214a23, "sourceSlot"),
                                                                  EntityArgument.getEntities(arg0_m08a6dae604214a23, "targets"),
                                                                  SlotArgument.getSlot(arg0_m08a6dae604214a23, "slot")
                                                               )
                                                            )
                                                            .then(
                                                               Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                                                  .suggests(SUGGEST_MODIFIER)
                                                                  .executes(
                                                                     arg0_mbaca54be9e41984d -> blockToEntities(
                                                                        (CommandSourceStack)arg0_mbaca54be9e41984d.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(arg0_mbaca54be9e41984d, "source"),
                                                                        SlotArgument.getSlot(arg0_mbaca54be9e41984d, "sourceSlot"),
                                                                        EntityArgument.getEntities(arg0_mbaca54be9e41984d, "targets"),
                                                                        SlotArgument.getSlot(arg0_mbaca54be9e41984d, "slot"),
                                                                        ResourceOrIdArgument.getLootModifier(arg0_mbaca54be9e41984d, "modifier")
                                                                     )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                          .then(
                                             Commands.literal("entity")
                                                .then(
                                                   Commands.argument("source", EntityArgument.entity())
                                                      .then(
                                                         Commands.argument("sourceSlot", SlotArgument.slot())
                                                            .executes(
                                                               arg0_m7b1a24fe5bbf3a2c -> entityToEntities(
                                                                  arg0_m7b1a24fe5bbf3a2c.getSource(),
                                                                  EntityArgument.getEntity(arg0_m7b1a24fe5bbf3a2c, "source"),
                                                                  SlotArgument.getSlot(arg0_m7b1a24fe5bbf3a2c, "sourceSlot"),
                                                                  EntityArgument.getEntities(arg0_m7b1a24fe5bbf3a2c, "targets"),
                                                                  SlotArgument.getSlot(arg0_m7b1a24fe5bbf3a2c, "slot")
                                                               )
                                                            )
                                                            .then(
                                                               Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                                                  .suggests(SUGGEST_MODIFIER)
                                                                  .executes(
                                                                     arg0_m06fa432fe4a817bc -> entityToEntities(
                                                                        (CommandSourceStack)arg0_m06fa432fe4a817bc.getSource(),
                                                                        EntityArgument.getEntity(arg0_m06fa432fe4a817bc, "source"),
                                                                        SlotArgument.getSlot(arg0_m06fa432fe4a817bc, "sourceSlot"),
                                                                        EntityArgument.getEntities(arg0_m06fa432fe4a817bc, "targets"),
                                                                        SlotArgument.getSlot(arg0_m06fa432fe4a817bc, "slot"),
                                                                        ResourceOrIdArgument.getLootModifier(arg0_m06fa432fe4a817bc, "modifier")
                                                                     )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("modify")
                  .then(
                     Commands.literal("block")
                        .then(
                           Commands.argument("pos", BlockPosArgument.blockPos())
                              .then(
                                 Commands.argument("slot", SlotArgument.slot())
                                    .then(
                                       Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                          .suggests(SUGGEST_MODIFIER)
                                          .executes(
                                             arg0_mc076fab5edf15e5c -> modifyBlockItem(
                                                (CommandSourceStack)arg0_mc076fab5edf15e5c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(arg0_mc076fab5edf15e5c, "pos"),
                                                SlotArgument.getSlot(arg0_mc076fab5edf15e5c, "slot"),
                                                ResourceOrIdArgument.getLootModifier(arg0_mc076fab5edf15e5c, "modifier")
                                             )
                                          )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("entity")
                        .then(
                           Commands.argument("targets", EntityArgument.entities())
                              .then(
                                 Commands.argument("slot", SlotArgument.slot())
                                    .then(
                                       Commands.argument("modifier", ResourceOrIdArgument.lootModifier(arg1_mda91b5a9be1e6108))
                                          .suggests(SUGGEST_MODIFIER)
                                          .executes(
                                             arg0_mc471bbb6003d0de6 -> modifyEntityItem(
                                                (CommandSourceStack)arg0_mc471bbb6003d0de6.getSource(),
                                                EntityArgument.getEntities(arg0_mc471bbb6003d0de6, "targets"),
                                                SlotArgument.getSlot(arg0_mc471bbb6003d0de6, "slot"),
                                                ResourceOrIdArgument.getLootModifier(arg0_mc471bbb6003d0de6, "modifier")
                                             )
                                          )
                                    )
                              )
                        )
                  )
            )
      );
   }

   private static ItemStack getEntityItem(Entity arg0_mad42714ed8d2cbd5, int arg1_mad42714ed8d2cbd5) throws CommandSyntaxException {
      SlotAccess local2_1_mad42714ed8d2cbd5 = arg0_mad42714ed8d2cbd5.getSlot(arg1_mad42714ed8d2cbd5);
      if (local2_1_mad42714ed8d2cbd5 == SlotAccess.NULL) {
         throw ERROR_SOURCE_INAPPLICABLE_SLOT.create(arg1_mad42714ed8d2cbd5);
      } else {
         return local2_1_mad42714ed8d2cbd5.get().copy();
      }
   }

   private static int modifyEntityItem(
      CommandSourceStack arg0_m83ee7ba4c9b836c1,
      Collection<? extends Entity> arg1_m83ee7ba4c9b836c1,
      int arg2_m83ee7ba4c9b836c1,
      Holder<LootItemFunction> arg3_m83ee7ba4c9b836c1
   ) throws CommandSyntaxException {
      Map<Entity, ItemStack> local4_1_m83ee7ba4c9b836c1 = Maps.newHashMapWithExpectedSize(arg1_m83ee7ba4c9b836c1.size());

      for (Entity local6_3_m83ee7ba4c9b836c1 : arg1_m83ee7ba4c9b836c1) {
         SlotAccess local7_4_m83ee7ba4c9b836c1 = local6_3_m83ee7ba4c9b836c1.getSlot(arg2_m83ee7ba4c9b836c1);
         if (local7_4_m83ee7ba4c9b836c1 != SlotAccess.NULL) {
            ItemStack local8_5_m83ee7ba4c9b836c1 = applyModifier(arg0_m83ee7ba4c9b836c1, arg3_m83ee7ba4c9b836c1, local7_4_m83ee7ba4c9b836c1.get().copy());
            if (local7_4_m83ee7ba4c9b836c1.set(local8_5_m83ee7ba4c9b836c1)) {
               local4_1_m83ee7ba4c9b836c1.put(local6_3_m83ee7ba4c9b836c1, local8_5_m83ee7ba4c9b836c1);
               if (local6_3_m83ee7ba4c9b836c1 instanceof ServerPlayer) {
                  ((ServerPlayer)local6_3_m83ee7ba4c9b836c1).containerMenu.broadcastChanges();
               }
            }
         }
      }

      if (local4_1_m83ee7ba4c9b836c1.isEmpty()) {
         throw ERROR_TARGET_NO_CHANGES.create(arg2_m83ee7ba4c9b836c1);
      }

      if (local4_1_m83ee7ba4c9b836c1.size() == 1) {
         Entry<Entity, ItemStack> local5_9_m83ee7ba4c9b836c1 = local4_1_m83ee7ba4c9b836c1.entrySet().iterator().next();
         arg0_m83ee7ba4c9b836c1.sendSuccess(
            () -> Component.translatable(
               "commands.item.entity.set.success.single",
               local5_9_m83ee7ba4c9b836c1.getKey().getDisplayName(),
               local5_9_m83ee7ba4c9b836c1.getValue().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m83ee7ba4c9b836c1.sendSuccess(() -> Component.translatable("commands.item.entity.set.success.multiple", local4_1_m83ee7ba4c9b836c1.size()), true);
      }

      return local4_1_m83ee7ba4c9b836c1.size();
   }

   private static int blockToEntities(
      CommandSourceStack arg0_m936713274894a167,
      BlockPos arg1_m936713274894a167,
      int arg2_m936713274894a167,
      Collection<? extends Entity> arg3_m936713274894a167,
      int arg4_m936713274894a167
   ) throws CommandSyntaxException {
      return setEntityItem(
         arg0_m936713274894a167,
         arg3_m936713274894a167,
         arg4_m936713274894a167,
         getBlockItem(arg0_m936713274894a167, arg1_m936713274894a167, arg2_m936713274894a167)
      );
   }

   private static int blockToBlock(
      CommandSourceStack arg0_m00a0e3a51ad5eae9,
      BlockPos arg1_m00a0e3a51ad5eae9,
      int arg2_m00a0e3a51ad5eae9,
      BlockPos arg3_m00a0e3a51ad5eae9,
      int arg4_m00a0e3a51ad5eae9
   ) throws CommandSyntaxException {
      return setBlockItem(
         arg0_m00a0e3a51ad5eae9,
         arg3_m00a0e3a51ad5eae9,
         arg4_m00a0e3a51ad5eae9,
         getBlockItem(arg0_m00a0e3a51ad5eae9, arg1_m00a0e3a51ad5eae9, arg2_m00a0e3a51ad5eae9)
      );
   }

   private static int setBlockItem(
      CommandSourceStack arg0_mdf6d6899355a40c8, BlockPos arg1_mdf6d6899355a40c8, int arg2_mdf6d6899355a40c8, ItemStack arg3_mdf6d6899355a40c8
   ) throws CommandSyntaxException {
      Container local4_1_mdf6d6899355a40c8 = getContainer(arg0_mdf6d6899355a40c8, arg1_mdf6d6899355a40c8, ERROR_TARGET_NOT_A_CONTAINER);
      if (arg2_mdf6d6899355a40c8 >= 0 && arg2_mdf6d6899355a40c8 < local4_1_mdf6d6899355a40c8.getContainerSize()) {
         local4_1_mdf6d6899355a40c8.setItem(arg2_mdf6d6899355a40c8, arg3_mdf6d6899355a40c8);
         arg0_mdf6d6899355a40c8.sendSuccess(
            () -> Component.translatable(
               "commands.item.block.set.success",
               arg1_mdf6d6899355a40c8.getX(),
               arg1_mdf6d6899355a40c8.getY(),
               arg1_mdf6d6899355a40c8.getZ(),
               arg3_mdf6d6899355a40c8.getDisplayName()
            ),
            true
         );
         return 1;
      } else {
         throw ERROR_TARGET_INAPPLICABLE_SLOT.create(arg2_mdf6d6899355a40c8);
      }
   }

   private static int entityToEntities(
      CommandSourceStack arg0_mf3e176cb378e3c73,
      Entity arg1_mf3e176cb378e3c73,
      int arg2_mf3e176cb378e3c73,
      Collection<? extends Entity> arg3_mf3e176cb378e3c73,
      int arg4_mf3e176cb378e3c73
   ) throws CommandSyntaxException {
      return setEntityItem(
         arg0_mf3e176cb378e3c73, arg3_mf3e176cb378e3c73, arg4_mf3e176cb378e3c73, getEntityItem(arg1_mf3e176cb378e3c73, arg2_mf3e176cb378e3c73)
      );
   }

   private static int entityToEntities(
      CommandSourceStack arg0_m475c6bba140e5c4e,
      Entity arg1_m475c6bba140e5c4e,
      int arg2_m475c6bba140e5c4e,
      Collection<? extends Entity> arg3_m475c6bba140e5c4e,
      int arg4_m475c6bba140e5c4e,
      Holder<LootItemFunction> arg5_m475c6bba140e5c4e
   ) throws CommandSyntaxException {
      return setEntityItem(
         arg0_m475c6bba140e5c4e,
         arg3_m475c6bba140e5c4e,
         arg4_m475c6bba140e5c4e,
         applyModifier(arg0_m475c6bba140e5c4e, arg5_m475c6bba140e5c4e, getEntityItem(arg1_m475c6bba140e5c4e, arg2_m475c6bba140e5c4e))
      );
   }

   private static int entityToBlock(
      CommandSourceStack arg0_mdf9c0c793688ad26,
      Entity arg1_mdf9c0c793688ad26,
      int arg2_mdf9c0c793688ad26,
      BlockPos arg3_mdf9c0c793688ad26,
      int arg4_mdf9c0c793688ad26,
      Holder<LootItemFunction> arg5_mdf9c0c793688ad26
   ) throws CommandSyntaxException {
      return setBlockItem(
         arg0_mdf9c0c793688ad26,
         arg3_mdf9c0c793688ad26,
         arg4_mdf9c0c793688ad26,
         applyModifier(arg0_mdf9c0c793688ad26, arg5_mdf9c0c793688ad26, getEntityItem(arg1_mdf9c0c793688ad26, arg2_mdf9c0c793688ad26))
      );
   }
}
