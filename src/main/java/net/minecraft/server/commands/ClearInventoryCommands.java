package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ClearInventoryCommands {
   private static final DynamicCommandExceptionType ERROR_SINGLE = new DynamicCommandExceptionType(
      arg0_m08a4a911e5efccda -> Component.translatableEscape("clear.failed.single", arg0_m08a4a911e5efccda)
   );
   private static final DynamicCommandExceptionType ERROR_MULTIPLE = new DynamicCommandExceptionType(
      arg0_mb32ea8301c5bb6f7 -> Component.translatableEscape("clear.failed.multiple", arg0_mb32ea8301c5bb6f7)
   );

   private static int clearUnlimited(
      CommandSourceStack arg0_m278575c12801383c, Collection<ServerPlayer> arg1_m278575c12801383c, Predicate<ItemStack> arg2_m278575c12801383c
   ) throws CommandSyntaxException {
      return clearInventory(arg0_m278575c12801383c, arg1_m278575c12801383c, arg2_m278575c12801383c, -1);
   }

   private static int clearInventory(
      CommandSourceStack arg0_m13d0d0c85c89cc6e,
      Collection<ServerPlayer> arg1_m13d0d0c85c89cc6e,
      Predicate<ItemStack> arg2_m13d0d0c85c89cc6e,
      int arg3_m13d0d0c85c89cc6e
   ) throws CommandSyntaxException {
      int local4_1_m13d0d0c85c89cc6e = 0;

      for (ServerPlayer local6_3_m13d0d0c85c89cc6e : arg1_m13d0d0c85c89cc6e) {
         local4_1_m13d0d0c85c89cc6e += local6_3_m13d0d0c85c89cc6e.getInventory()
            .clearOrCountMatchingItems(arg2_m13d0d0c85c89cc6e, arg3_m13d0d0c85c89cc6e, local6_3_m13d0d0c85c89cc6e.inventoryMenu.getCraftSlots());
         local6_3_m13d0d0c85c89cc6e.containerMenu.broadcastChanges();
         local6_3_m13d0d0c85c89cc6e.inventoryMenu.slotsChanged(local6_3_m13d0d0c85c89cc6e.getInventory());
      }

      if (local4_1_m13d0d0c85c89cc6e == 0) {
         if (arg1_m13d0d0c85c89cc6e.size() == 1) {
            throw ERROR_SINGLE.create(arg1_m13d0d0c85c89cc6e.iterator().next().getName());
         } else {
            throw ERROR_MULTIPLE.create(arg1_m13d0d0c85c89cc6e.size());
         }
      } else {
         int local5_8_m13d0d0c85c89cc6e = local4_1_m13d0d0c85c89cc6e;
         if (arg3_m13d0d0c85c89cc6e == 0) {
            if (arg1_m13d0d0c85c89cc6e.size() == 1) {
               arg0_m13d0d0c85c89cc6e.sendSuccess(
                  () -> Component.translatable(
                     "commands.clear.test.single", local5_8_m13d0d0c85c89cc6e, arg1_m13d0d0c85c89cc6e.iterator().next().getDisplayName()
                  ),
                  true
               );
            } else {
               arg0_m13d0d0c85c89cc6e.sendSuccess(
                  () -> Component.translatable("commands.clear.test.multiple", local5_8_m13d0d0c85c89cc6e, arg1_m13d0d0c85c89cc6e.size()), true
               );
            }
         } else if (arg1_m13d0d0c85c89cc6e.size() == 1) {
            arg0_m13d0d0c85c89cc6e.sendSuccess(
               () -> Component.translatable(
                  "commands.clear.success.single", local5_8_m13d0d0c85c89cc6e, arg1_m13d0d0c85c89cc6e.iterator().next().getDisplayName()
               ),
               true
            );
         } else {
            arg0_m13d0d0c85c89cc6e.sendSuccess(
               () -> Component.translatable("commands.clear.success.multiple", local5_8_m13d0d0c85c89cc6e, arg1_m13d0d0c85c89cc6e.size()), true
            );
         }

         return local4_1_m13d0d0c85c89cc6e;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m844ae9e8599a4d36, CommandBuildContext arg1_m844ae9e8599a4d36) {
      arg0_m844ae9e8599a4d36.register(
         Commands.literal("clear")
            .requires(arg0_mb5bf9f9a5cbac0e6 -> arg0_mb5bf9f9a5cbac0e6.hasPermission(2))
            .executes(
               arg0_m8a5dec8447eef615 -> clearUnlimited(
                  arg0_m8a5dec8447eef615.getSource(),
                  Collections.singleton(arg0_m8a5dec8447eef615.getSource().getPlayerOrException()),
                  arg0_mf7abf76b6720cfd8 -> true
               )
            )
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .executes(
                     arg0_mddd137b5343e3e07 -> clearUnlimited(
                        arg0_mddd137b5343e3e07.getSource(), EntityArgument.getPlayers(arg0_mddd137b5343e3e07, "targets"), arg0_m88e42e055ecd23ca -> true
                     )
                  )
                  .then(
                     Commands.argument("item", ItemPredicateArgument.itemPredicate(arg1_m844ae9e8599a4d36))
                        .executes(
                           arg0_m3c785dbac12c88ee -> clearUnlimited(
                              arg0_m3c785dbac12c88ee.getSource(),
                              EntityArgument.getPlayers(arg0_m3c785dbac12c88ee, "targets"),
                              ItemPredicateArgument.getItemPredicate(arg0_m3c785dbac12c88ee, "item")
                           )
                        )
                        .then(
                           Commands.argument("maxCount", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_me3d03b2b857ea4f3 -> clearInventory(
                                    arg0_me3d03b2b857ea4f3.getSource(),
                                    EntityArgument.getPlayers(arg0_me3d03b2b857ea4f3, "targets"),
                                    ItemPredicateArgument.getItemPredicate(arg0_me3d03b2b857ea4f3, "item"),
                                    IntegerArgumentType.getInteger(arg0_me3d03b2b857ea4f3, "maxCount")
                                 )
                              )
                        )
                  )
            )
      );
   }
}
