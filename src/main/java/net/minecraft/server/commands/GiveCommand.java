package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class GiveCommand {
   public static final int MAX_ALLOWED_ITEMSTACKS = 100;

   private static int giveItem(
      CommandSourceStack arg0_m5e218aa1e82663e7, ItemInput arg1_m5e218aa1e82663e7, Collection<ServerPlayer> arg2_m5e218aa1e82663e7, int arg3_m5e218aa1e82663e7
   ) throws CommandSyntaxException {
      ItemStack local4_1_m5e218aa1e82663e7 = arg1_m5e218aa1e82663e7.createItemStack(1, false);
      int local5_2_m5e218aa1e82663e7 = local4_1_m5e218aa1e82663e7.getMaxStackSize();
      int local6_3_m5e218aa1e82663e7 = local5_2_m5e218aa1e82663e7 * 100;
      if (arg3_m5e218aa1e82663e7 > local6_3_m5e218aa1e82663e7) {
         arg0_m5e218aa1e82663e7.sendFailure(
            Component.translatable("commands.give.failed.toomanyitems", local6_3_m5e218aa1e82663e7, local4_1_m5e218aa1e82663e7.getDisplayName())
         );
         return 0;
      }

      for (ServerPlayer local8_6_m5e218aa1e82663e7 : arg2_m5e218aa1e82663e7) {
         int local9_7_m5e218aa1e82663e7 = arg3_m5e218aa1e82663e7;

         while (local9_7_m5e218aa1e82663e7 > 0) {
            int local10_8_m5e218aa1e82663e7 = Math.min(local5_2_m5e218aa1e82663e7, local9_7_m5e218aa1e82663e7);
            local9_7_m5e218aa1e82663e7 -= local10_8_m5e218aa1e82663e7;
            ItemStack local11_9_m5e218aa1e82663e7 = arg1_m5e218aa1e82663e7.createItemStack(local10_8_m5e218aa1e82663e7, false);
            boolean local12_10_m5e218aa1e82663e7 = local8_6_m5e218aa1e82663e7.getInventory().add(local11_9_m5e218aa1e82663e7);
            if (local12_10_m5e218aa1e82663e7 && local11_9_m5e218aa1e82663e7.isEmpty()) {
               ItemEntity local13_11_m5e218aa1e82663e7 = local8_6_m5e218aa1e82663e7.drop(local4_1_m5e218aa1e82663e7, false);
               if (local13_11_m5e218aa1e82663e7 != null) {
                  local13_11_m5e218aa1e82663e7.makeFakeItem();
               }

               local8_6_m5e218aa1e82663e7.level()
                  .playSound(
                     null,
                     local8_6_m5e218aa1e82663e7.getX(),
                     local8_6_m5e218aa1e82663e7.getY(),
                     local8_6_m5e218aa1e82663e7.getZ(),
                     SoundEvents.ITEM_PICKUP,
                     SoundSource.PLAYERS,
                     0.2F,
                     ((local8_6_m5e218aa1e82663e7.getRandom().nextFloat() - local8_6_m5e218aa1e82663e7.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                  );
               local8_6_m5e218aa1e82663e7.containerMenu.broadcastChanges();
            } else {
               ItemEntity local13_15_m5e218aa1e82663e7 = local8_6_m5e218aa1e82663e7.drop(local11_9_m5e218aa1e82663e7, false);
               if (local13_15_m5e218aa1e82663e7 != null) {
                  local13_15_m5e218aa1e82663e7.setNoPickUpDelay();
                  local13_15_m5e218aa1e82663e7.setTarget(local8_6_m5e218aa1e82663e7.getUUID());
               }
            }
         }
      }

      if (arg2_m5e218aa1e82663e7.size() == 1) {
         arg0_m5e218aa1e82663e7.sendSuccess(
            () -> Component.translatable(
               "commands.give.success.single",
               arg3_m5e218aa1e82663e7,
               local4_1_m5e218aa1e82663e7.getDisplayName(),
               arg2_m5e218aa1e82663e7.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m5e218aa1e82663e7.sendSuccess(
            () -> Component.translatable(
               "commands.give.success.single", arg3_m5e218aa1e82663e7, local4_1_m5e218aa1e82663e7.getDisplayName(), arg2_m5e218aa1e82663e7.size()
            ),
            true
         );
      }

      return arg2_m5e218aa1e82663e7.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m9b75df4a14bb3d6f, CommandBuildContext arg1_m9b75df4a14bb3d6f) {
      arg0_m9b75df4a14bb3d6f.register(
         Commands.literal("give")
            .requires(arg0_ma05a5e632855db42 -> arg0_ma05a5e632855db42.hasPermission(2))
            .then(
               Commands.argument("targets", EntityArgument.players())
                  .then(
                     Commands.argument("item", ItemArgument.item(arg1_m9b75df4a14bb3d6f))
                        .executes(
                           arg0_mcb927d71b07eeeeb -> giveItem(
                              arg0_mcb927d71b07eeeeb.getSource(),
                              ItemArgument.getItem(arg0_mcb927d71b07eeeeb, "item"),
                              EntityArgument.getPlayers(arg0_mcb927d71b07eeeeb, "targets"),
                              1
                           )
                        )
                        .then(
                           Commands.argument("count", IntegerArgumentType.integer(1))
                              .executes(
                                 arg0_m41343335cac9b034 -> giveItem(
                                    arg0_m41343335cac9b034.getSource(),
                                    ItemArgument.getItem(arg0_m41343335cac9b034, "item"),
                                    EntityArgument.getPlayers(arg0_m41343335cac9b034, "targets"),
                                    IntegerArgumentType.getInteger(arg0_m41343335cac9b034, "count")
                                 )
                              )
                        )
                  )
            )
      );
   }
}
