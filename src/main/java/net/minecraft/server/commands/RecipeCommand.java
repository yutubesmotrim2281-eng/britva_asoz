package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;

public class RecipeCommand {
   private static final SimpleCommandExceptionType ERROR_GIVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.give.failed"));
   private static final SimpleCommandExceptionType ERROR_TAKE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.take.failed"));

   private static int giveRecipes(
      CommandSourceStack arg0_ma7dc483828f482bb, Collection<ServerPlayer> arg1_ma7dc483828f482bb, Collection<RecipeHolder<?>> arg2_ma7dc483828f482bb
   ) throws CommandSyntaxException {
      int local3_1_ma7dc483828f482bb = 0;

      for (ServerPlayer local5_3_ma7dc483828f482bb : arg1_ma7dc483828f482bb) {
         local3_1_ma7dc483828f482bb += local5_3_ma7dc483828f482bb.awardRecipes(arg2_ma7dc483828f482bb);
      }

      if (local3_1_ma7dc483828f482bb == 0) {
         throw ERROR_GIVE_FAILED.create();
      }

      if (arg1_ma7dc483828f482bb.size() == 1) {
         arg0_ma7dc483828f482bb.sendSuccess(
            () -> Component.translatable(
               "commands.recipe.give.success.single", arg2_ma7dc483828f482bb.size(), arg1_ma7dc483828f482bb.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_ma7dc483828f482bb.sendSuccess(
            () -> Component.translatable("commands.recipe.give.success.multiple", arg2_ma7dc483828f482bb.size(), arg1_ma7dc483828f482bb.size()), true
         );
      }

      return local3_1_ma7dc483828f482bb;
   }

   private static int takeRecipes(
      CommandSourceStack arg0_m6a4866b239fa386e, Collection<ServerPlayer> arg1_m6a4866b239fa386e, Collection<RecipeHolder<?>> arg2_m6a4866b239fa386e
   ) throws CommandSyntaxException {
      int local3_1_m6a4866b239fa386e = 0;

      for (ServerPlayer local5_3_m6a4866b239fa386e : arg1_m6a4866b239fa386e) {
         local3_1_m6a4866b239fa386e += local5_3_m6a4866b239fa386e.resetRecipes(arg2_m6a4866b239fa386e);
      }

      if (local3_1_m6a4866b239fa386e == 0) {
         throw ERROR_TAKE_FAILED.create();
      }

      if (arg1_m6a4866b239fa386e.size() == 1) {
         arg0_m6a4866b239fa386e.sendSuccess(
            () -> Component.translatable(
               "commands.recipe.take.success.single", arg2_m6a4866b239fa386e.size(), arg1_m6a4866b239fa386e.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m6a4866b239fa386e.sendSuccess(
            () -> Component.translatable("commands.recipe.take.success.multiple", arg2_m6a4866b239fa386e.size(), arg1_m6a4866b239fa386e.size()), true
         );
      }

      return local3_1_m6a4866b239fa386e;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m5a85c5e53bf5ee12) {
      arg0_m5a85c5e53bf5ee12.register(
         Commands.literal("recipe")
            .requires(arg0_mf6c378d6f9ae6b5a -> arg0_mf6c378d6f9ae6b5a.hasPermission(2))
            .then(
               Commands.literal("give")
                  .then(
                     Commands.argument("targets", EntityArgument.players())
                        .then(
                           Commands.argument("recipe", ResourceKeyArgument.key(Registries.RECIPE))
                              .executes(
                                 arg0_mcabe68a9966c7c30 -> giveRecipes(
                                    arg0_mcabe68a9966c7c30.getSource(),
                                    EntityArgument.getPlayers(arg0_mcabe68a9966c7c30, "targets"),
                                    Collections.singleton(ResourceKeyArgument.getRecipe(arg0_mcabe68a9966c7c30, "recipe"))
                                 )
                              )
                        )
                        .then(
                           Commands.literal("*")
                              .executes(
                                 arg0_m11154bd7fc63e0ca -> giveRecipes(
                                    arg0_m11154bd7fc63e0ca.getSource(),
                                    EntityArgument.getPlayers(arg0_m11154bd7fc63e0ca, "targets"),
                                    arg0_m11154bd7fc63e0ca.getSource().getServer().getRecipeManager().getRecipes()
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("take")
                  .then(
                     Commands.argument("targets", EntityArgument.players())
                        .then(
                           Commands.argument("recipe", ResourceKeyArgument.key(Registries.RECIPE))
                              .executes(
                                 arg0_m9cb4fbd9910e909f -> takeRecipes(
                                    arg0_m9cb4fbd9910e909f.getSource(),
                                    EntityArgument.getPlayers(arg0_m9cb4fbd9910e909f, "targets"),
                                    Collections.singleton(ResourceKeyArgument.getRecipe(arg0_m9cb4fbd9910e909f, "recipe"))
                                 )
                              )
                        )
                        .then(
                           Commands.literal("*")
                              .executes(
                                 arg0_m3b688ddaad4c600a -> takeRecipes(
                                    arg0_m3b688ddaad4c600a.getSource(),
                                    EntityArgument.getPlayers(arg0_m3b688ddaad4c600a, "targets"),
                                    arg0_m3b688ddaad4c600a.getSource().getServer().getRecipeManager().getRecipes()
                                 )
                              )
                        )
                  )
            )
      );
   }
}
