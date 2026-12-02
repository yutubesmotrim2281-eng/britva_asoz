package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class EnchantCommand {
   private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(
      arg0_m5cb4ee689b1e992d -> Component.translatableEscape("commands.enchant.failed.entity", arg0_m5cb4ee689b1e992d)
   );
   private static final DynamicCommandExceptionType ERROR_NO_ITEM = new DynamicCommandExceptionType(
      arg0_m8a6760ea7cf32394 -> Component.translatableEscape("commands.enchant.failed.itemless", arg0_m8a6760ea7cf32394)
   );
   private static final DynamicCommandExceptionType ERROR_INCOMPATIBLE = new DynamicCommandExceptionType(
      arg0_m383b0ab25d3c1804 -> Component.translatableEscape("commands.enchant.failed.incompatible", arg0_m383b0ab25d3c1804)
   );
   private static final Dynamic2CommandExceptionType ERROR_LEVEL_TOO_HIGH = new Dynamic2CommandExceptionType(
      (arg0_me8f173c9c2ec1362, arg1_me8f173c9c2ec1362) -> Component.translatableEscape(
         "commands.enchant.failed.level", arg0_me8f173c9c2ec1362, arg1_me8f173c9c2ec1362
      )
   );
   private static final SimpleCommandExceptionType ERROR_NOTHING_HAPPENED = new SimpleCommandExceptionType(Component.translatable("commands.enchant.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mfdb22061152a9091, CommandBuildContext arg1_mfdb22061152a9091) {
      arg0_mfdb22061152a9091.register(
         Commands.literal("enchant")
            .requires(arg0_m7903a9e55f4a1b3f -> arg0_m7903a9e55f4a1b3f.hasPermission(2))
            .then(
               Commands.argument("targets", EntityArgument.entities())
                  .then(
                     Commands.argument("enchantment", ResourceArgument.resource(arg1_mfdb22061152a9091, Registries.ENCHANTMENT))
                        .executes(
                           arg0_m767a41cce2216437 -> enchant(
                              arg0_m767a41cce2216437.getSource(),
                              EntityArgument.getEntities(arg0_m767a41cce2216437, "targets"),
                              ResourceArgument.getEnchantment(arg0_m767a41cce2216437, "enchantment"),
                              1
                           )
                        )
                        .then(
                           Commands.argument("level", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m51e2bfab66492615 -> enchant(
                                    arg0_m51e2bfab66492615.getSource(),
                                    EntityArgument.getEntities(arg0_m51e2bfab66492615, "targets"),
                                    ResourceArgument.getEnchantment(arg0_m51e2bfab66492615, "enchantment"),
                                    IntegerArgumentType.getInteger(arg0_m51e2bfab66492615, "level")
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static int enchant(
      CommandSourceStack arg0_m41b4e8bcff18ec14,
      Collection<? extends Entity> arg1_m41b4e8bcff18ec14,
      Holder<Enchantment> arg2_m41b4e8bcff18ec14,
      int arg3_m41b4e8bcff18ec14
   ) throws CommandSyntaxException {
      Enchantment local4_1_m41b4e8bcff18ec14 = arg2_m41b4e8bcff18ec14.value();
      if (arg3_m41b4e8bcff18ec14 > local4_1_m41b4e8bcff18ec14.getMaxLevel()) {
         throw ERROR_LEVEL_TOO_HIGH.create(arg3_m41b4e8bcff18ec14, local4_1_m41b4e8bcff18ec14.getMaxLevel());
      }

      int local5_3_m41b4e8bcff18ec14 = 0;

      for (Entity local7_5_m41b4e8bcff18ec14 : arg1_m41b4e8bcff18ec14) {
         if (local7_5_m41b4e8bcff18ec14 instanceof LivingEntity local8_6_m41b4e8bcff18ec14) {
            ItemStack local9_7_m41b4e8bcff18ec14 = local8_6_m41b4e8bcff18ec14.getMainHandItem();
            if (!local9_7_m41b4e8bcff18ec14.isEmpty()) {
               if (local4_1_m41b4e8bcff18ec14.canEnchant(local9_7_m41b4e8bcff18ec14)
                  && EnchantmentHelper.isEnchantmentCompatible(
                     EnchantmentHelper.getEnchantmentsForCrafting(local9_7_m41b4e8bcff18ec14).keySet(), arg2_m41b4e8bcff18ec14
                  )) {
                  local9_7_m41b4e8bcff18ec14.enchant(arg2_m41b4e8bcff18ec14, arg3_m41b4e8bcff18ec14);
                  local5_3_m41b4e8bcff18ec14++;
               } else if (arg1_m41b4e8bcff18ec14.size() == 1) {
                  throw ERROR_INCOMPATIBLE.create(local9_7_m41b4e8bcff18ec14.getHoverName().getString());
               }
            } else if (arg1_m41b4e8bcff18ec14.size() == 1) {
               throw ERROR_NO_ITEM.create(local8_6_m41b4e8bcff18ec14.getName().getString());
            }
         } else if (arg1_m41b4e8bcff18ec14.size() == 1) {
            throw ERROR_NOT_LIVING_ENTITY.create(local7_5_m41b4e8bcff18ec14.getName().getString());
         }
      }

      if (local5_3_m41b4e8bcff18ec14 == 0) {
         throw ERROR_NOTHING_HAPPENED.create();
      }

      if (arg1_m41b4e8bcff18ec14.size() == 1) {
         arg0_m41b4e8bcff18ec14.sendSuccess(
            () -> Component.translatable(
               "commands.enchant.success.single",
               Enchantment.getFullname(arg2_m41b4e8bcff18ec14, arg3_m41b4e8bcff18ec14),
               arg1_m41b4e8bcff18ec14.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m41b4e8bcff18ec14.sendSuccess(
            () -> Component.translatable(
               "commands.enchant.success.multiple", Enchantment.getFullname(arg2_m41b4e8bcff18ec14, arg3_m41b4e8bcff18ec14), arg1_m41b4e8bcff18ec14.size()
            ),
            true
         );
      }

      return local5_3_m41b4e8bcff18ec14;
   }
}
